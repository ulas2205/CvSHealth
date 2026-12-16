package com.example.cvshealth.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.cvshealth.notification.AlarmScheduler
import com.example.cvshealth.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Açılış/güncelleme sonrası tüm alarmları ve widget'ı yeniden kurar. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appContext = context.applicationContext
                AlarmScheduler.scheduleAll(appContext)
                WidgetUpdater.updateAll(appContext)
            } catch (_: Exception) {
            } finally {
                pendingResult.finish()
            }
        }
        // Evden ayrılma nöbeti açıksa servisi yeniden başlat
        val prefs = context.getSharedPreferences("general_reminder", Context.MODE_PRIVATE)
        if ((prefs.getString("trigger", "TIME") ?: "TIME") == "HOME_LEAVE" &&
            !(prefs.getString("text", "") ?: "").isBlank()
        ) {
            try {
                val svc = android.content.Intent(context, com.example.cvshealth.service.HomeWatchService::class.java)
                if (android.os.Build.VERSION.SDK_INT >= 26) context.startForegroundService(svc) else context.startService(svc)
            } catch (_: Exception) { }
        }
    }
}
