package com.example.cvshealth

import android.app.Application
import com.example.cvshealth.data.CvSHealthDatabase
import com.example.cvshealth.notification.AlarmScheduler
import com.example.cvshealth.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Uygulama açılışında kanalları kurar ve tüm alarmları tazeler. */
class CvSHealthApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            try {
                val settings = CvSHealthDatabase.getInstance(this@CvSHealthApp).settingsDao().get()
                NotificationHelper.refreshChannels(this@CvSHealthApp, settings)
                AlarmScheduler.scheduleAll(this@CvSHealthApp)
            } catch (_: Exception) {
            }
        }
    }
}
