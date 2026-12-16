package com.example.cvshealth.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.example.cvshealth.MainActivity
import com.example.cvshealth.R
import com.example.cvshealth.notification.NotificationHelper
import com.example.cvshealth.receiver.IntakeActionReceiver
import com.example.cvshealth.notification.AlarmExtras

/** "Gelecek Alımlar" ana ekran widget'ı. */
class UpcomingIntakesWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_upcoming_intakes)

            val serviceIntent = Intent(context, WidgetRemoteViewsService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            views.setRemoteAdapter(R.id.widget_list, serviceIntent)
            views.setEmptyView(R.id.widget_list, R.id.widget_title)

            // Satır onay kutusu şablonu: IntakeActionReceiver ACTION_TAKEN
            val templateIntent = Intent(context, IntakeActionReceiver::class.java).apply {
                action = NotificationHelper.ACTION_TAKEN
            }
            val templatePi = PendingIntent.getBroadcast(
                context, 0, templateIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            views.setPendingIntentTemplate(R.id.widget_list, templatePi)

            // Başlığa dokununca uygulamayı aç
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPi = PendingIntent.getActivity(
                context, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_title, openPi)
            views.setOnClickPendingIntent(R.id.widget_root, openPi)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
