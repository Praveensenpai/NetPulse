package com.netpulse.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.netpulse.app.NetPulseApp
import com.netpulse.app.core.Constants
import com.netpulse.app.core.recoverMonitoringFailure
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                recoverMonitoringFailure({ Log.w("NetPulseBoot", "Could not start monitoring", it) }) {
                    val prefs = NetPulseApp.instance.preferencesRepository.getPreferences()
                    if (prefs.isServiceEnabled && prefs.startOnBoot) {
                        val serviceIntent = Intent(context, NetPulseService::class.java).apply {
                            this.action = Constants.ACTION_START_SERVICE
                        }
                        context.startForegroundService(serviceIntent)
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }
}