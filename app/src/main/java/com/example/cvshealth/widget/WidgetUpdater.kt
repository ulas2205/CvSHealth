package com.example.cvshealth.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.example.cvshealth.R

/** Widget verisini tazeler (liste değişimlerinde çağrılır). */
object WidgetUpdater {

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, UpcomingIntakesWidgetProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            ids.forEach { id ->
                manager.notifyAppWidgetViewDataChanged(id, R.id.widget_list)
            }
            val intent = Intent(context, UpcomingIntakesWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
    }
}
