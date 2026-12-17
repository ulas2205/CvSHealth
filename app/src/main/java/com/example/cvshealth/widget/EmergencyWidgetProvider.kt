package com.example.cvshealth.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.cvshealth.MainActivity
import com.example.cvshealth.R

/** Ana ekran widget'ı: kırmızı acil durum butonu. Dokunulduğunda uygulamadaki acil durum işlevini tetikler. */
class EmergencyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_emergency)

            // Dokununca uygulamayı aç ve Acil Durum sekmesini göster
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_EMERGENCY, "true")
            }
            val openPi = PendingIntent.getActivity(
                context, 2001, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.emergency_label, openPi)
            views.setOnClickPendingIntent(R.id.emergency_subtitle, openPi)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
