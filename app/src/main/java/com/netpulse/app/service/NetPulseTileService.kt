package com.netpulse.app.service

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import com.netpulse.app.NetPulseApp
import com.netpulse.app.core.Constants
import com.netpulse.app.core.recoverMonitoringFailure
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NetPulseTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onStartListening() {
        super.onStartListening()
        serviceScope.launch {
            recoverMonitoringFailure(::logFailure) {
                val prefs = NetPulseApp.instance.preferencesRepository.getPreferences()
                updateTileState(prefs.isServiceEnabled)
            }
        }
    }

    override fun onClick() {
        super.onClick()
        serviceScope.launch {
            recoverMonitoringFailure(::logFailure) { toggleMonitoring() }
        }
    }

    private suspend fun toggleMonitoring() {
        val repo = NetPulseApp.instance.preferencesRepository
        val newEnabled = !repo.getPreferences().isServiceEnabled
        repo.setServiceEnabled(newEnabled)
        updateTileState(newEnabled)
        val intent = Intent(this, NetPulseService::class.java).apply {
            action = if (newEnabled) Constants.ACTION_START_SERVICE else Constants.ACTION_STOP_SERVICE
        }
        val started = recoverMonitoringFailure(::logFailure) {
            if (newEnabled) startForegroundService(intent) else startService(intent)
        }
        if (!started) {
            repo.setServiceEnabled(!newEnabled)
            updateTileState(!newEnabled)
        }
    }

    private fun logFailure(error: Throwable) {
        Log.w("NetPulseTile", "Could not update monitoring", error)
    }

    private fun updateTileState(isEnabled: Boolean) {
        val tile = qsTile ?: return
        tile.state = if (isEnabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.subtitle = if (isEnabled) "Active" else "Disabled"
        tile.updateTile()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}