package com.example.cvshealth.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.cvshealth.MainActivity
import com.example.cvshealth.R
import java.util.Calendar

/** Ana ekran widget'ı: günlük adım sayacı. */
class StepCounterWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_step_counter)

            // Adım sayısını SharedPreferences'tan oku (MainActivity onPause'da kaydedilir)
            val prefs = context.getSharedPreferences("cvshealth_steps", Context.MODE_PRIVATE)
            val savedDate = prefs.getLong("steps_date", 0L)
            val now = System.currentTimeMillis()
            val todayStart = startOfDay(now)
            val currentSteps = if (savedDate >= todayStart) prefs.getInt("steps_current", 0) else 0
            val goal = prefs.getInt("step_goal", 8000)
            val pct = if (goal > 0) (currentSteps * 100 / goal).coerceAtMost(100) else 0

            views.setTextViewText(R.id.step_counter_steps, "$currentSteps adım")
            views.setTextViewText(R.id.step_counter_goal, "Hedef: $goal")
            views.setTextViewText(R.id.step_counter_progress, "İlerleme: %$pct")

            // Dokununca uygulamayı aç (Ölçümler sekmesi)
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_METRIC, "STEP")
            }
            val openPi = PendingIntent.getActivity(
                context, 1001, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPi)

            manager.updateAppWidget(widgetId, views)
        }
    }

    private fun startOfDay(millis: Long): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return c.timeInMillis
    }
}
