package com.example.cvshealth.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.cvshealth.data.CvSHealthDatabase
import com.example.cvshealth.data.RepeatType
import com.example.cvshealth.data.Schedule
import com.example.cvshealth.receiver.AlarmReceiver
import java.util.Calendar

/** Alarm intent'lerinin ortak anahtarları. */
object AlarmExtras {
    const val KEY_TYPE = "alarm_type" // "intake" | "measurement" | "snooze"
    const val KEY_SCHEDULE_ID = "schedule_id"
    const val KEY_MEDICATION_ID = "medication_id"
    const val KEY_REMINDER_ID = "reminder_id"
    const val KEY_PLANNED_AT = "planned_at"
    const val KEY_LOG_ID = "log_id"
    const val KEY_DOSE_AMOUNT = "dose_amount"
    const val KEY_METRIC_TYPE = "metric_type"
    const val KEY_REMINDER_TEXT = "reminder_text"
    const val KEY_GENERAL_ID = "general_id"

    const val TYPE_INTAKE = "intake"
    const val TYPE_MEASUREMENT = "measurement"
    const val TYPE_SNOOZE = "snooze"
    const val TYPE_WATER_CHECK = "water_check"
    const val TYPE_WEIGHT_CHECK = "weight_check"
    const val TYPE_STEP_GOAL_CHECK = "step_goal_check"
    const val TYPE_GENERAL_REMINDER = "general_reminder"
}

/**
 * Sonraki alım/ölçüm zamanını hesaplar (saf mantık, test edilebilir).
 * Zamanlar [from] sonrasındaki ilk uygun ana denk gelir; bitiş tarihi geçmişse null döner.
 */
object ScheduleCalculator {

    fun nextOccurrence(
        timeHhmm: String,
        repeatType: RepeatType,
        daysOfWeek: String,
        intervalDays: Int,
        startDate: Long,
        endDate: Long,
        from: Long = System.currentTimeMillis()
    ): Long? {
        val (hour, minute) = parseTime(timeHhmm)
        val fromCal = Calendar.getInstance().apply { timeInMillis = from }
        val startDay = if (startDate > 0L) startOfDay(startDate) else startOfDay(from)
        return when (repeatType) {
            RepeatType.DAILY -> {
                var candidate = atTime(fromCal, hour, minute)
                if (candidate <= from) candidate += DAY_MS
                candidate.takeIf { within(candidate, startDay, endDate) }
            }
            RepeatType.WEEKLY -> {
                val days = daysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }
                    .filter { it in 1..7 }.toSet()
                if (days.isEmpty()) return null
                var candidate = atTime(fromCal, hour, minute)
                repeat(8) {
                    if (candidate > from && isoDayOfWeek(candidate) in days) {
                        return candidate.takeIf { within(candidate, startDay, endDate) }
                    }
                    candidate += DAY_MS
                }
                null
            }
            RepeatType.INTERVAL -> {
                val step = intervalDays.coerceAtLeast(1)
                val anchorDay = startOfDay(if (startDate > 0L) startDate else from)
                val first = atTimeFromDay(anchorDay, hour, minute)
                if (first > from) {
                    first.takeIf { within(first, startDay, endDate) }
                } else {
                    val elapsedDays = ((startOfDay(from) - anchorDay) / DAY_MS).coerceAtLeast(0)
                    val k = elapsedDays / step + 1
                    val candidate = first + k * step * DAY_MS
                    candidate.takeIf { within(candidate, startDay, endDate) }
                }
            }
        }
    }

    private const val DAY_MS = 86_400_000L

    private fun parseTime(hhmm: String): Pair<Int, Int> {
        val parts = hhmm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h.coerceIn(0, 23) to m.coerceIn(0, 59)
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

    private fun atTime(cal: Calendar, hour: Int, minute: Int): Long {
        val c = cal.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, hour)
        c.set(Calendar.MINUTE, minute)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun atTimeFromDay(dayStart: Long, hour: Int, minute: Int): Long {
        val c = Calendar.getInstance().apply { timeInMillis = dayStart }
        return atTime(c, hour, minute)
    }

    private fun isoDayOfWeek(millis: Long): Int {
        val dow = Calendar.getInstance().apply { timeInMillis = millis }
            .get(Calendar.DAY_OF_WEEK) // 1=Pazar .. 7=Cumartesi
        return if (dow == Calendar.SUNDAY) 7 else dow - 1
    }

    private fun within(candidate: Long, startDay: Long, endDate: Long): Boolean {
        if (candidate < startOfDay(candidate) || candidate < startDay) return false
        if (endDate <= 0L) return true
        val candDay = startOfDay(candidate)
        val endDay = startOfDay(endDate)
        return candDay in startDay..endDay
    }
}

/** AlarmManager kurulumu: kesin alarmlar (izin yoksa yaklaşık alarma düşer). */
object AlarmScheduler {

    fun scheduleIntake(context: Context, schedule: Schedule, triggerAt: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.INTAKE_ALARM"
            putExtra(AlarmExtras.KEY_TYPE, AlarmExtras.TYPE_INTAKE)
            putExtra(AlarmExtras.KEY_SCHEDULE_ID, schedule.id)
            putExtra(AlarmExtras.KEY_MEDICATION_ID, schedule.medicationId)
            putExtra(AlarmExtras.KEY_PLANNED_AT, triggerAt)
            putExtra(AlarmExtras.KEY_DOSE_AMOUNT, schedule.doseAmount)
        }
        val pi = PendingIntent.getBroadcast(
            context, schedule.id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarm(context, triggerAt, pi)
    }

    fun scheduleSnooze(context: Context, logId: Long, triggerAt: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.SNOOZE_ALARM"
            putExtra(AlarmExtras.KEY_TYPE, AlarmExtras.TYPE_SNOOZE)
            putExtra(AlarmExtras.KEY_LOG_ID, logId)
        }
        val pi = PendingIntent.getBroadcast(
            context, (logId % 900_000 + 100_000).toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarm(context, triggerAt, pi)
    }

    fun scheduleMeasurement(context: Context, reminderId: Long, metricTypeName: String, triggerAt: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.MEASUREMENT_ALARM"
            putExtra(AlarmExtras.KEY_TYPE, AlarmExtras.TYPE_MEASUREMENT)
            putExtra(AlarmExtras.KEY_REMINDER_ID, reminderId)
            putExtra(AlarmExtras.KEY_METRIC_TYPE, metricTypeName)
            putExtra(AlarmExtras.KEY_PLANNED_AT, triggerAt)
        }
        val pi = PendingIntent.getBroadcast(
            context, (reminderId % 900_000 + 500_000).toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarm(context, triggerAt, pi)
    }

    /** Her gün 12:01'de su kontrolü: öğlene kadar su kaydı girilmeyen güne tavsiye bildirimi. */
    fun scheduleWaterCheck(context: Context) {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.WATER_CHECK"
            putExtra(AlarmExtras.KEY_TYPE, AlarmExtras.TYPE_WATER_CHECK)
        }
        val pi = PendingIntent.getBroadcast(
            context, 777001, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarm(context, cal.timeInMillis, pi)
    }

    /** Her gün 20:00'de gün sonu adım hedefi kontrolü: hedefe ulaşıp ulaşmadığını bildirir. */
    fun scheduleStepGoalCheck(context: Context) {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(context, com.example.cvshealth.receiver.AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.STEP_GOAL_CHECK"
            putExtra(AlarmExtras.KEY_TYPE, AlarmExtras.TYPE_STEP_GOAL_CHECK)
        }
        val pi = PendingIntent.getBroadcast(
            context, 777003, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarm(context, cal.timeInMillis, pi)
    }

    /** Her pazar 08:00'de kilo kontrolü: son 7 günde kilo kaydı yoksa tartım bildirimi. */
    fun scheduleWeightCheck(context: Context) {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.WEEK_OF_YEAR, 1)
        }
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.WEIGHT_CHECK"
            putExtra(AlarmExtras.KEY_TYPE, AlarmExtras.TYPE_WEIGHT_CHECK)
        }
        val pi = PendingIntent.getBroadcast(
            context, 777002, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarm(context, cal.timeInMillis, pi)
    }

    /** Genel hatırlatıcı: seçilen anda metni bildirir; id başına ayrı alarm. */
    fun scheduleGeneralReminder(context: Context, triggerAt: Long, text: String, id: Int = 0) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.GENERAL_REMINDER"
            putExtra(AlarmExtras.KEY_TYPE, AlarmExtras.TYPE_GENERAL_REMINDER)
            putExtra(AlarmExtras.KEY_REMINDER_TEXT, text)
            putExtra(AlarmExtras.KEY_GENERAL_ID, id)
        }
        val pi = PendingIntent.getBroadcast(
            context, 800_000 + id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarm(context, triggerAt, pi)
    }

    fun cancelGeneralReminder(context: Context, id: Int) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.GENERAL_REMINDER"
        }
        val pi = PendingIntent.getBroadcast(
            context, 800_000 + id, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        (context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager)?.cancel(pi)
        pi.cancel()
    }

    /**
     * Genel hatırlatıcının bir sonraki çalışma anı. [anchor] saat/dakika (aylık-yıllıkta
     * gün/ay) bilgisini taşır; [now] sonrasındaki ilk uygun an döner.
     */
    fun nextGeneralOccurrence(now: Long, repeat: String, days: String, anchor: Long): Long? {
        val a = Calendar.getInstance().apply { timeInMillis = anchor }
        val h = a.get(Calendar.HOUR_OF_DAY)
        val m = a.get(Calendar.MINUTE)
        fun build(y: Int, mo: Int, d: Int): Long = Calendar.getInstance().apply {
            clear()
            set(y, mo, d, h, m)
        }.timeInMillis
        val n = Calendar.getInstance().apply { timeInMillis = now }
        return when (repeat) {
            "DAILY" -> {
                val today = build(n.get(Calendar.YEAR), n.get(Calendar.MONTH), n.get(Calendar.DAY_OF_MONTH))
                if (today > now) today else {
                    val t = Calendar.getInstance().apply { timeInMillis = today; add(Calendar.DAY_OF_YEAR, 1) }
                    t.timeInMillis
                }
            }
            "WEEKLY" -> {
                val set = days.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
                if (set.isEmpty()) return null
                for (off in 0..7) {
                    val c = Calendar.getInstance().apply {
                        timeInMillis = now
                        add(Calendar.DAY_OF_YEAR, off)
                    }
                    val dow = c.get(Calendar.DAY_OF_WEEK)
                    val iso = if (dow == Calendar.SUNDAY) 7 else dow - 1
                    if (iso !in set) continue
                    val t = build(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
                    if (t > now) return t
                }
                null
            }
            "MONTHLY" -> {
                val day = a.get(Calendar.DAY_OF_MONTH)
                val c = Calendar.getInstance().apply { timeInMillis = now }
                var t = build(c.get(Calendar.YEAR), c.get(Calendar.MONTH), minOf(day, c.getActualMaximum(Calendar.DAY_OF_MONTH)))
                if (t <= now) {
                    c.add(Calendar.MONTH, 1)
                    t = build(c.get(Calendar.YEAR), c.get(Calendar.MONTH), minOf(day, c.getActualMaximum(Calendar.DAY_OF_MONTH)))
                }
                t
            }
            "YEARLY" -> {
                val mo = a.get(Calendar.MONTH)
                val day = a.get(Calendar.DAY_OF_MONTH)
                val c = Calendar.getInstance().apply { timeInMillis = now }
                var t = build(c.get(Calendar.YEAR), mo, minOf(day, c.getActualMaximum(Calendar.DAY_OF_MONTH)))
                if (t <= now) t = build(c.get(Calendar.YEAR) + 1, mo, day)
                t
            }
            else -> null
        }
    }

    fun cancelIntake(context: Context, scheduleId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.cvshealth.action.INTAKE_ALARM"
        }
        val pi = PendingIntent.getBroadcast(
            context, scheduleId.toInt(), intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        (context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager)?.cancel(pi)
        pi.cancel()
    }

    private fun setAlarm(context: Context, triggerAt: Long, pi: PendingIntent) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        try {
            val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
            if (exactAllowed) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    /** Tüm etkin ilaç programlarını ve ölçüm hatırlatıcılarını (yeniden) kurar. */
    suspend fun scheduleAll(context: Context) {
        val db = CvSHealthDatabase.getInstance(context)
        val now = System.currentTimeMillis()
        for (schedule in db.scheduleDao().getActiveSchedules()) {
            val next = ScheduleCalculator.nextOccurrence(
                schedule.timeHhmm, schedule.repeatType, schedule.daysOfWeek,
                schedule.intervalDays, schedule.startDate, schedule.endDate, now
            ) ?: continue
            scheduleIntake(context, schedule, next)
            // Widget'ta görünecek bekleyen kaydı da önceden oluştur (varsa tekrar oluşturma)
            if (db.intakeLogDao().getByScheduleAndPlanned(schedule.id, next) == null) {
                db.intakeLogDao().insert(
                    com.example.cvshealth.data.IntakeLog(
                        scheduleId = schedule.id,
                        medicationId = schedule.medicationId,
                        plannedAt = next,
                        status = com.example.cvshealth.data.IntakeStatus.MISSED,
                        amountUsed = schedule.doseAmount
                    )
                )
            }
        }
        for (reminder in db.measurementReminderDao().getEnabled()) {
            val next = ScheduleCalculator.nextOccurrence(
                reminder.timeHhmm, reminder.repeatType.toRepeatType(), reminder.daysOfWeek,
                1, reminder.startDate, reminder.endDate, now
            ) ?: continue
            scheduleMeasurement(context, reminder.id, reminder.metricType.name, next)
        }
        scheduleWaterCheck(context)
        scheduleWeightCheck(context)
        scheduleStepGoalCheck(context)
        // Genel hatırlatıcı listesini yeniden kur
        val prefs = context.getSharedPreferences("general_reminder", Context.MODE_PRIVATE)
        try {
            val arr = org.json.JSONArray(prefs.getString("list", "[]") ?: "[]")
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (o.optString("trigger", "TIME") != "TIME") continue
                val id = o.optInt("id")
                val msg = o.optString("text")
                if (msg.isBlank()) continue
                var at = o.optLong("at")
                if (at <= now) {
                    val next = nextGeneralOccurrence(
                        now, o.optString("repeat", "ONE"), o.optString("days", ""), at
                    ) ?: continue
                    at = next
                    o.put("at", at)
                    prefs.edit().putString("list", arr.toString()).apply()
                }
                scheduleGeneralReminder(context, at, msg, id)
            }
        } catch (_: Exception) {
        }
    }

    private fun com.example.cvshealth.data.ReminderRepeatType.toRepeatType(): RepeatType =
        RepeatType.valueOf(name)
}
