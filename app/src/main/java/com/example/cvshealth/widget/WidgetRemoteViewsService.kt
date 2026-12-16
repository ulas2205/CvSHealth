package com.example.cvshealth.widget

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.example.cvshealth.R
import com.example.cvshealth.data.CvSHealthDatabase
import com.example.cvshealth.data.IntakeLog
import com.example.cvshealth.data.IntakeStatus
import com.example.cvshealth.notification.AlarmExtras
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Widget liste fabrikası: alınmamış bekleyen dozları listeler. */
class WidgetRemoteViewsService : RemoteViewsService() {

    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        WidgetFactory(applicationContext)
}

private class WidgetFactory(private val context: android.content.Context) :
    RemoteViewsService.RemoteViewsFactory {

    private var items: List<IntakeLog> = emptyList()
    private var medNames: Map<Long, String> = emptyMap()
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("d MMM", Locale.getDefault())

    override fun onCreate() = Unit

    override fun onDataSetChanged() {
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val until = startOfToday + 7L * 86_400_000L
        try {
            val db = CvSHealthDatabase.getInstance(context)
            val logs = runBlocking {
                db.intakeLogDao().observeInRange(startOfToday, until).first()
            }
            items = logs.filter { it.status == IntakeStatus.MISSED }
                .sortedBy { it.plannedAt }.take(20)
            medNames = runBlocking { db.medicationDao().observeAll().first() }
                .associate { it.id to it.name }
        } catch (_: Exception) {
            items = emptyList()
            medNames = emptyMap()
        }
    }

    override fun onDestroy() = Unit

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val log = items[position]
        val views = RemoteViews(context.packageName, R.layout.widget_upcoming_item)
        val name = medNames[log.medicationId] ?: "İlaç"
        val whenText = if (isToday(log.plannedAt)) timeFormat.format(log.plannedAt)
            else "${dateFormat.format(log.plannedAt)} ${timeFormat.format(log.plannedAt)}"
        views.setTextViewText(
            R.id.widget_item_text,
            "$whenText  •  $name"
        )
        views.setBoolean(R.id.widget_taken_checkbox, "setChecked", false)

        val fillIn = Intent().apply {
            putExtra(AlarmExtras.KEY_LOG_ID, log.id)
            putExtra(AlarmExtras.KEY_SCHEDULE_ID, log.scheduleId)
            putExtra(AlarmExtras.KEY_MEDICATION_ID, log.medicationId)
            putExtra(AlarmExtras.KEY_PLANNED_AT, log.plannedAt)
            putExtra(AlarmExtras.KEY_DOSE_AMOUNT, log.amountUsed)
        }
        views.setOnClickFillInIntent(R.id.widget_taken_checkbox, fillIn)
        return views
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = items[position].id

    override fun hasStableIds(): Boolean = true

    private fun isToday(millis: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = millis }
        val b = Calendar.getInstance()
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }
}
