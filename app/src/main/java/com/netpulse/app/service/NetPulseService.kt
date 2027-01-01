package com.netpulse.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import com.netpulse.app.NetPulseApp
import com.netpulse.app.core.Constants
import com.netpulse.app.core.TelemetryManager
import com.netpulse.app.core.recoverMonitoringFailure
import com.netpulse.app.core.retryMonitoringFailures
import com.netpulse.app.data.source.TrafficDataSource
import com.netpulse.app.domain.model.DailyUsage
import com.netpulse.app.domain.model.MeterPreferences
import com.netpulse.app.domain.model.SpeedSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NetPulseService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val pollingLoop = PollingLoop(
        refreshMs = Constants.DEFAULT_REFRESH_INTERVAL_MS,
        onFailure = { error -> Log.w(TAG, "Polling failed; retrying", error) }
    )
    private var started = false
    private var isTethering = false
    private lateinit var trafficDataSource: TrafficDataSource
    private var currentPreferences = MeterPreferences()
    private var todayUsage = DailyUsage(dateKey = "")
    private var lastTetherSyncMs = 0L
    private var lastNotificationVisible: Boolean? = null

    /** Last [MeterPreferences.pauseWhenScreenOff] the loop was reconciled for. */
    private var lastPauseWhenScreenOff: Boolean? = null
    private var lastMonitorWhenTethering: Boolean? = null

    private lateinit var notificationManager: SpeedNotificationManager
    private lateinit var overlayManager: FloatingOverlayManager
    private lateinit var screenReceiver: ScreenStateReceiver

    /**
     * Live display state, read from the platform instead of cached.
     *
     * A cached flag starts at an assumed value that only the next broadcast
     * corrects, and registering [ScreenStateReceiver] delivers future
     * transitions only. Any start that happens while the display is already
     * dark (boot, package replace, sticky restart) would otherwise poll with
     * the screen off until the user cycled the display.
     */
    private val isScreenOn: Boolean
        get() = (getSystemService(Context.POWER_SERVICE) as? PowerManager)
            ?.isInteractive ?: true

    override fun onCreate() {
        super.onCreate()
        val app = NetPulseApp.instance
        notificationManager = SpeedNotificationManager(this)
        overlayManager = FloatingOverlayManager(this)
        trafficDataSource = TrafficDataSource(
            tetheredInterfacesProvider = app.networkMonitor::getActiveTetheredInterfaces
        )

        screenReceiver = ScreenStateReceiver(
            onScreenOff = { onScreenStateChanged(screenOn = false) },
            onScreenOn = { onScreenStateChanged(screenOn = true) }
        )
        screenReceiver.register(this)

        serviceScope.launch {
            app.networkMonitor.observeConnection()
                .collect { connection ->
                    isTethering = connection.isTethering
                    reconcilePolling()
                }
        }
        serviceScope.launch {
            pollingLoop.run(
                onResume = { reset ->
                    withContext(Dispatchers.IO) {
                        if (reset) trafficDataSource.reset() else trafficDataSource.catchUp()
                    }
                },
                tick = { pollOnce(app) }
            )
        }
        observeConfiguration(app)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            Constants.ACTION_STOP_SERVICE -> {
                stopMonitoring()
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                try {
                    startForegroundWithNotification()
                } catch (error: RuntimeException) {
                    Log.w(TAG, "Cannot enter foreground", error)
                    stopMonitoring()
                    stopSelf()
                    return START_NOT_STICKY
                }
                started = true
                lastNotificationVisible = currentPreferences.showNotification
                overlayManager.syncVisibility(
                    currentPreferences.showFloatingOverlay,
                    currentPreferences.overlayAlpha
                )
                reconcilePolling()
            }
        }
        return START_STICKY
    }

    private fun startForegroundWithNotification() {
        val initialNotification = if (currentPreferences.showNotification) {
            notificationManager.buildNotification(
                speed = SpeedSnapshot(),
                usage = todayUsage,
                unitInBits = currentPreferences.unitInBits,
                showUpload = currentPreferences.showUploadSpeed,
                useDynamicIcon = currentPreferences.showStatusBarIcon
            )
        } else {
            notificationManager.buildServiceNotification()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                Constants.NOTIFICATION_ID,
                initialNotification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(Constants.NOTIFICATION_ID, initialNotification)
        }
    }

    private fun observeConfiguration(app: NetPulseApp) {
        serviceScope.launch {
            combine(
                app.preferencesRepository.preferencesFlow,
                app.usageRepository.observeTodayUsage()
            ) { prefs, usage ->
                Pair(prefs, usage)
            }.retryMonitoringFailures(::logRecovery).collect { (prefs, usage) ->
                applyConfiguration(prefs, usage)
            }
        }
    }

    private suspend fun applyConfiguration(prefs: MeterPreferences, usage: DailyUsage) {
        currentPreferences = prefs
        todayUsage = usage
        if (!prefs.isServiceEnabled) {
            stopMonitoring()
            stopSelf()
            return
        }
        if (!started) return

        overlayManager.syncVisibility(prefs.showFloatingOverlay, prefs.overlayAlpha)
        if (lastPauseWhenScreenOff != prefs.pauseWhenScreenOff ||
            lastMonitorWhenTethering != prefs.monitorWhenTethering) {
            lastPauseWhenScreenOff = prefs.pauseWhenScreenOff
            lastMonitorWhenTethering = prefs.monitorWhenTethering
            reconcilePolling()
        }
        if (lastNotificationVisible != prefs.showNotification) {
            recoverMonitoringFailure(::logRecovery) {
                pushNotification(TelemetryManager.currentSpeed.value)
            }
        }
    }

    private fun onScreenStateChanged(screenOn: Boolean) = applyPolling(screenOn)

    /** All lifecycle transitions run on Main; PollingLoop joins a paused session before resuming. */
    private fun reconcilePolling() = applyPolling(isScreenOn)

    private fun applyPolling(screenOn: Boolean) {
        pollingLoop.setActive(started && currentPreferences.isServiceEnabled && shouldPoll(
            pauseWhenScreenOff = currentPreferences.pauseWhenScreenOff,
            screenOn = screenOn,
            isTetheringActive = isTethering,
            monitorWhenTethering = currentPreferences.monitorWhenTethering
        ))
    }

    private suspend fun pollOnce(app: NetPulseApp) {
        val snapshot = withContext(Dispatchers.IO) { trafficDataSource.sample() }
        TelemetryManager.updateSpeed(snapshot)
        recoverMonitoringFailure(::logRecovery) { recordConsumption(app) }
        recoverMonitoringFailure(::logRecovery) { syncTetheringStats(app) }
        recoverMonitoringFailure(::logRecovery) { pushNotification(snapshot) }
        if (currentPreferences.showFloatingOverlay) {
            overlayManager.updateSpeed(
                snapshot,
                unitInBits = currentPreferences.unitInBits,
                showUpload = currentPreferences.showUploadSpeed
            )
        }
    }

    /**
     * Uses exact byte counters rather than the rate so gaps never skew the ledger.
     *
     * The decision is made before the counters are cleared: an unknown transport
     * holds the bytes for the next tick instead of discarding them.
     */
    private suspend fun recordConsumption(app: NetPulseApp) {
        val delta = trafficDataSource.peekDelta()
        if (delta.totalBytes <= 0L && delta.hotspotBytes <= 0L) return

        val conn = withContext(Dispatchers.IO) { app.networkMonitor.getCurrentConnection() }
        when (
            val attribution = attributeUsage(
                type = conn.type,
                deltaBytes = delta.totalBytes,
                hotspotBytes = delta.hotspotBytes,
                isTethering = conn.isTethering,
                isScreenOn = isScreenOn
            )
        ) {
            is UsageAttribution.Record -> {
                commitUsage(
                    write = {
                        app.usageRepository.recordUsage(
                            mobileDelta = attribution.mobileBytes,
                            wifiDelta = attribution.wifiBytes,
                            hotspotDelta = attribution.hotspotBytes
                        )
                    },
                    consume = { trafficDataSource.consumeDelta() }
                )
            }
            UsageAttribution.Hold -> Unit
            UsageAttribution.Drop -> trafficDataSource.consumeDelta()
        }
    }

    private suspend fun syncTetheringStats(app: NetPulseApp) {
        val nowMs = SystemClock.elapsedRealtime()
        if (nowMs - lastTetherSyncMs < 3000L) return
        lastTetherSyncMs = nowMs
        if (isTethering) {
            val tetherBytes = withContext(Dispatchers.IO) {
                app.tetheringStatsProvider.queryTodayTetheringBytes()
            }
            if (tetherBytes > 0L) {
                app.usageRepository.syncHotspotUsage(tetherBytes)
            }
        }
    }

    private fun pushNotification(snapshot: SpeedSnapshot) {
        if (!currentPreferences.showNotification) {
            if (lastNotificationVisible != false) {
                notificationManager.updateNotification(notificationManager.buildServiceNotification())
                lastNotificationVisible = false
            }
            return
        }
        val notification = notificationManager.buildNotification(
            speed = snapshot,
            usage = todayUsage,
            unitInBits = currentPreferences.unitInBits,
            showUpload = currentPreferences.showUploadSpeed,
            useDynamicIcon = currentPreferences.showStatusBarIcon
        )
        notificationManager.updateNotification(notification)
        lastNotificationVisible = true
    }

    private fun stopMonitoring() {
        started = false
        // Reset before the next session, after any in-flight tick has joined.
        pollingLoop.stop()
        TelemetryManager.reset()
        overlayManager.hide()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        stopMonitoring()
        overlayManager.dispose()
        screenReceiver.unregister(this)
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun logRecovery(error: Throwable) {
        Log.w(TAG, "Monitoring operation failed; retrying", error)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private companion object {
        const val TAG = "NetPulseService"
    }
}
