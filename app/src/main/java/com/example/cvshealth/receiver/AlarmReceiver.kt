package com.example.cvshealth.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.cvshealth.data.CvSHealthDatabase
import com.example.cvshealth.data.IntakeLog
import com.example.cvshealth.data.IntakeStatus
import com.example.cvshealth.data.MeasurementReminderType
import com.example.cvshealth.notification.AlarmExtras
import com.example.cvshealth.notification.AlarmScheduler
import com.example.cvshealth.notification.NotificationHelper
import com.example.cvshealth.notification.ScheduleCalculator
import com.example.cvshealth.ui.FullScreenAlertActivity
import com.example.cvshealth.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Kesin alarmları karşılar: ilaç alımı, erteleme tekrarı ve ölçüm hatırlatıcıları. */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handle(context.applicationContext, intent)
            } catch (_: Exception) {
                // Alarm yolunda sessiz geç; uygulama açılışında scheduleAll tazeler.
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handle(context: Context, intent: Intent) {
        val type = intent.getStringExtra(AlarmExtras.KEY_TYPE) ?: AlarmExtras.TYPE_INTAKE
        val db = CvSHealthDatabase.getInstance(context)
        when (type) {
            AlarmExtras.TYPE_MEASUREMENT -> handleMeasurement(context, db, intent)
            AlarmExtras.TYPE_SNOOZE -> handleSnooze(context, db, intent)
            AlarmExtras.TYPE_WATER_CHECK -> handleWaterCheck(context, db)
            AlarmExtras.TYPE_WEIGHT_CHECK -> handleWeightCheck(context, db)
            AlarmExtras.TYPE_STEP_GOAL_CHECK -> handleStepGoalCheck(context, db)
            AlarmExtras.TYPE_GENERAL_REMINDER -> {
                val id = intent.getIntExtra(AlarmExtras.KEY_GENERAL_ID, 0)
                val text = intent.getStringExtra(AlarmExtras.KEY_REMINDER_TEXT) ?: "Hatırlatıcı"
                NotificationHelper.showGeneralReminder(context, text)
                // Tekrarlıysa listedeki kaydı güncelle ve bir sonraki anı kur
                val prefs = context.getSharedPreferences("general_reminder", Context.MODE_PRIVATE)
                try {
                    val arr = org.json.JSONArray(prefs.getString("list", "[]") ?: "[]")
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        if (o.optInt("id") != id) continue
                        val repeat = o.optString("repeat", "ONE")
                        if (repeat == "ONE") break
                        val next = AlarmScheduler.nextGeneralOccurrence(
                            System.currentTimeMillis(), repeat, o.optString("days", ""), o.optLong("at")
                        ) ?: break
                        o.put("at", next)
                        prefs.edit().putString("list", arr.toString()).apply()
                        AlarmScheduler.scheduleGeneralReminder(context, next, text, id)
                        break
                    }
                } catch (_: Exception) {
                }
            }
            else -> handleIntake(context, db, intent)
        }
    }

    private suspend fun handleIntake(context: Context, db: CvSHealthDatabase, intent: Intent) {
        val scheduleId = intent.getLongExtra(AlarmExtras.KEY_SCHEDULE_ID, -1L)
        val medicationId = intent.getLongExtra(AlarmExtras.KEY_MEDICATION_ID, -1L)
        val plannedAt = intent.getLongExtra(AlarmExtras.KEY_PLANNED_AT, System.currentTimeMillis())
        val doseAmount = intent.getDoubleExtra(AlarmExtras.KEY_DOSE_AMOUNT, 1.0)
        if (scheduleId <= 0L || medicationId <= 0L) return
        val medication = db.medicationDao().getById(medicationId) ?: return
        val settings = db.settingsDao().get()

        val existing = db.intakeLogDao().getByScheduleAndPlanned(scheduleId, plannedAt)
        val savedLog = existing ?: run {
            val log = IntakeLog(
                scheduleId = scheduleId,
                medicationId = medicationId,
                plannedAt = plannedAt,
                takenAt = 0L,
                status = IntakeStatus.MISSED,
                amountUsed = doseAmount
            )
            log.copy(id = db.intakeLogDao().insert(log))
        }

        NotificationHelper.showIntakeNotification(context, savedLog, medication, settings)
        WidgetUpdater.updateAll(context)

        // Tam ekran uyarıyı doğrudan başlat: setFullScreenIntent modern Android
        // sürümlerinde (targetSdk 36) güvenilmez olabiliyor, bu yüzden alarmin
        // anında Activity'yi kendimiz açarak kilit ekranında da görünmesini sağlıyoruz.
        if (settings?.fullScreenAlert != false) {
            val alertIntent = Intent(context, FullScreenAlertActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AlarmExtras.KEY_LOG_ID, savedLog.id)
                putExtra(AlarmExtras.KEY_SCHEDULE_ID, savedLog.scheduleId)
                putExtra(AlarmExtras.KEY_MEDICATION_ID, savedLog.medicationId)
                putExtra(AlarmExtras.KEY_PLANNED_AT, savedLog.plannedAt)
                putExtra(AlarmExtras.KEY_DOSE_AMOUNT, savedLog.amountUsed)
                putExtra(FullScreenAlertActivity.EXTRA_MED_NAME, medication.name)
                putExtra(FullScreenAlertActivity.EXTRA_MED_DOSE, medication.dose)
                putExtra(FullScreenAlertActivity.EXTRA_MED_UNIT, medication.unit)
                putExtra(FullScreenAlertActivity.EXTRA_MED_STOCK, medication.currentStock)
            }
            context.startActivity(alertIntent)
        }

        // Sonraki alımı kur
        val schedule = db.scheduleDao().getById(scheduleId) ?: return
        val next = ScheduleCalculator.nextOccurrence(
            schedule.timeHhmm, schedule.repeatType, schedule.daysOfWeek,
            schedule.intervalDays, schedule.startDate, schedule.endDate,
            System.currentTimeMillis()
        ) ?: return
        AlarmScheduler.scheduleIntake(context, schedule, next)
    }

    private suspend fun handleSnooze(context: Context, db: CvSHealthDatabase, intent: Intent) {
        val logId = intent.getLongExtra(AlarmExtras.KEY_LOG_ID, -1L)
        if (logId <= 0L) return
        val log = db.intakeLogDao().getById(logId) ?: return
        val medication = db.medicationDao().getById(log.medicationId) ?: return
        val settings = db.settingsDao().get()
        NotificationHelper.showIntakeNotification(context, log, medication, settings)
        if (settings?.fullScreenAlert != false) {
            val alertIntent = Intent(context, FullScreenAlertActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AlarmExtras.KEY_LOG_ID, log.id)
                putExtra(AlarmExtras.KEY_SCHEDULE_ID, log.scheduleId)
                putExtra(AlarmExtras.KEY_MEDICATION_ID, log.medicationId)
                putExtra(AlarmExtras.KEY_PLANNED_AT, log.plannedAt)
                putExtra(AlarmExtras.KEY_DOSE_AMOUNT, log.amountUsed)
                putExtra(FullScreenAlertActivity.EXTRA_MED_NAME, medication.name)
                putExtra(FullScreenAlertActivity.EXTRA_MED_DOSE, medication.dose)
                putExtra(FullScreenAlertActivity.EXTRA_MED_UNIT, medication.unit)
                putExtra(FullScreenAlertActivity.EXTRA_MED_STOCK, medication.currentStock)
            }
            context.startActivity(alertIntent)
        }
    }

    /** 12:01 kontrolü: bugün öğlene kadar su kaydı yoksa tavsiye bildirimi göster, ertesi güne kur. */
    private suspend fun handleWaterCheck(context: Context, db: CvSHealthDatabase) {
        try {
            AlarmScheduler.scheduleWaterCheck(context)
            val settings = db.settingsDao().get()
            if (settings?.notificationsEnabled == false) return
            val now = System.currentTimeMillis()
            val startToday = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }.timeInMillis
            val todaysWater = db.metricEntryDao()
                .observeByTypeInRange(com.example.cvshealth.data.MetricType.WATER, startToday, now)
                .first()
            if (todaysWater.isEmpty()) {
                NotificationHelper.showWaterRecommendation(context)
            }
        } catch (_: Exception) {
        }
    }

    /** Pazar 08:00 kontrolü: son 7 günde kilo kaydı yoksa tartım bildirimi, sonra gelecek pazara kur. */
    private suspend fun handleWeightCheck(context: Context, db: CvSHealthDatabase) {
        try {
            AlarmScheduler.scheduleWeightCheck(context)
            val settings = db.settingsDao().get()
            if (settings?.notificationsEnabled == false) return
            val now = System.currentTimeMillis()
            val weekAgo = now - 7L * 86_400_000L
            val recent = db.metricEntryDao()
                .observeByTypeInRange(com.example.cvshealth.data.MetricType.WEIGHT, weekAgo, now)
                .first()
            if (recent.isEmpty()) {
                NotificationHelper.showWeightRecommendation(context)
            }
        } catch (_: Exception) {
        }
    }

    /** 20:00'de çalışır: bugünkü adım sayısını hedefle karşılaştırıp bildirim göster. */
    private suspend fun handleStepGoalCheck(context: Context, db: CvSHealthDatabase) {
        try {
            AlarmScheduler.scheduleStepGoalCheck(context)
            val settings = db.settingsDao().get()
            if (settings?.stepNotificationsEnabled != true) return
            val prefs = context.getSharedPreferences("cvshealth_steps", Context.MODE_PRIVATE)
            val savedDate = prefs.getLong("steps_date", 0L)
            val now = System.currentTimeMillis()
            val todayStart = startOfDay(now)
            val currentSteps = if (savedDate >= todayStart) prefs.getInt("steps_current", 0).toLong() else 0L
            val goal = settings.stepGoal
            val met = currentSteps >= goal
            NotificationHelper.showStepGoalResult(context, currentSteps, goal, met)
        } catch (_: Exception) {
        }
    }

    private fun startOfDay(millis: Long): Long {
        val c = java.util.Calendar.getInstance().apply {
            timeInMillis = millis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return c.timeInMillis
    }

    private suspend fun handleMeasurement(context: Context, db: CvSHealthDatabase, intent: Intent) {
        val reminderId = intent.getLongExtra(AlarmExtras.KEY_REMINDER_ID, -1L)
        val metricTypeName = intent.getStringExtra(AlarmExtras.KEY_METRIC_TYPE) ?: return
        val reminder = db.measurementReminderDao().getEnabled()
            .firstOrNull { it.id == reminderId } ?: return
        val label = when (reminder.metricType) {
            MeasurementReminderType.GLUCOSE -> "Şeker"
            MeasurementReminderType.BLOOD_PRESSURE -> "Tansiyon"
            MeasurementReminderType.WATER -> "Su"
            MeasurementReminderType.WEIGHT -> "Tartım (kilo)"
        }
        NotificationHelper.showMeasurementNotification(context, reminderId, metricTypeName, label)
        val next = ScheduleCalculator.nextOccurrence(
            reminder.timeHhmm,
            com.example.cvshealth.data.RepeatType.valueOf(reminder.repeatType.name),
            reminder.daysOfWeek, 1, reminder.startDate, reminder.endDate,
            System.currentTimeMillis()
        ) ?: return
        AlarmScheduler.scheduleMeasurement(context, reminder.id, reminder.metricType.name, next)
    }
}
