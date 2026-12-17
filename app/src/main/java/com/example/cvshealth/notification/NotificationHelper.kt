package com.example.cvshealth.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.cvshealth.MainActivity
import com.example.cvshealth.data.AppSettings
import com.example.cvshealth.data.IntakeLog
import com.example.cvshealth.data.IntakeStatus
import com.example.cvshealth.data.Medication
import com.example.cvshealth.receiver.IntakeActionReceiver
import com.example.cvshealth.ui.FullScreenAlertActivity

/** Bildirim kanalları, ilaç/ölçüm/stok bildirimleri ve ortak aksiyon intent'leri. */
object NotificationHelper {

    const val MED_CHANNEL = "ilac_hatirlatma"
    const val MEAS_CHANNEL = "olcume_hatirlatma"
    const val STOCK_NOTIF_ID = 9001

    fun intakeNotificationId(logId: Long): Int = (1000 + (logId % 100000)).toInt()
    fun measurementNotificationId(reminderId: Long): Int = (5000 + (reminderId % 100000)).toInt()

    /** Ayarlardaki ses URI'sine göre kanalları (yeniden) kurar. Kanal sesi sonradan değiştirilemediği için silip yeniden yaratır. */
    fun refreshChannels(context: Context, settings: AppSettings?) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val soundUri = settings?.soundUri?.takeIf { it.isNotBlank() }
        val medSound = soundUri?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val measSound = soundUri?.let { Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        listOf(MED_CHANNEL, MEAS_CHANNEL).forEach { manager.deleteNotificationChannel(it) }

        val medChannel = NotificationChannel(
            MED_CHANNEL, "İlaç hatırlatmaları", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "İlaç alma hatırlatıcıları"
            // Ses tek kaynaktan: kanal sessiz, alarm sesini RingtonePlayer çalar (çakışma olmasın)
            setSound(null, null)
            enableVibration(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try { setBypassDnd(true) } catch (_: Exception) { }
            }
        }
        val measChannel = NotificationChannel(
            MEAS_CHANNEL, "Ölçüm hatırlatmaları", NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Şeker, tansiyon, su ve tartım hatırlatıcıları"
            setSound(measSound, notificationAudioAttributes())
            enableVibration(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(medChannel)
        manager.createNotificationChannel(measChannel)
    }

    private fun alarmAudioAttributes() = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private fun notificationAudioAttributes() = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    // ------------------------------------------------------------------
    // Ortak aksiyon intent'leri (bildirim + tam ekran ekranı + widget aynısını kullanır)
    // ------------------------------------------------------------------

    const val ACTION_TAKEN = "com.example.cvshealth.action.TAKEN"
    const val ACTION_SNOOZE = "com.example.cvshealth.action.SNOOZE"
    const val ACTION_SKIP = "com.example.cvshealth.action.SKIP"
    /** Yoksay: Atla ile aynı işlevi görür (SKIPPED işaretler, stok düşmez). */
    const val ACTION_IGNORE = "com.example.cvshealth.action.IGNORE"

    fun actionIntent(context: Context, action: String, log: IntakeLog): Intent =
        Intent(context, IntakeActionReceiver::class.java).apply {
            this.action = action
            putExtra(AlarmExtras.KEY_LOG_ID, log.id)
            putExtra(AlarmExtras.KEY_SCHEDULE_ID, log.scheduleId)
            putExtra(AlarmExtras.KEY_MEDICATION_ID, log.medicationId)
            putExtra(AlarmExtras.KEY_PLANNED_AT, log.plannedAt)
            putExtra(AlarmExtras.KEY_DOSE_AMOUNT, log.amountUsed)
        }

    private fun actionPendingIntent(context: Context, intent: Intent, requestCode: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun fullScreenIntent(
        context: Context, log: IntakeLog, medication: Medication, settings: AppSettings?
    ): PendingIntent {
        val intent = Intent(context, FullScreenAlertActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AlarmExtras.KEY_LOG_ID, log.id)
            putExtra(AlarmExtras.KEY_SCHEDULE_ID, log.scheduleId)
            putExtra(AlarmExtras.KEY_MEDICATION_ID, log.medicationId)
            putExtra(AlarmExtras.KEY_PLANNED_AT, log.plannedAt)
            putExtra(AlarmExtras.KEY_DOSE_AMOUNT, log.amountUsed)
            putExtra(FullScreenAlertActivity.EXTRA_MED_NAME, medication.name)
            putExtra(FullScreenAlertActivity.EXTRA_MED_DOSE, medication.dose)
            putExtra(FullScreenAlertActivity.EXTRA_MED_UNIT, medication.unit)
        }
        return PendingIntent.getActivity(
            context, intakeNotificationId(log.id), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    // ------------------------------------------------------------------
    // Bildirimler
    // ------------------------------------------------------------------

    fun showIntakeNotification(context: Context, log: IntakeLog, medication: Medication, settings: AppSettings?) {
        if (settings?.notificationsEnabled == false) return
        // Seçim zaten yapılmışsa (Alındı/Atlandı) uyarıyı yeniden göstermenin anlamı yok
        if (log.status == IntakeStatus.TAKEN || log.status == IntakeStatus.SKIPPED) {
            cancelIntakeNotification(context, log.id)
            RingtonePlayer.stop()
            return
        }
        val notifId = intakeNotificationId(log.id)

        // Tam ekran uyarı etkinse bildirim çubuğunda ayrı bildirim gösterilmez;
        // AlarmReceiver doğrudan FullScreenAlertActivity'yi başlatır. Sadece
        // normal bildirim istendiğinde çubuğa bildirim düşürülür.
        if (settings?.fullScreenAlert == false) {
            val fullScreenPi = fullScreenIntent(context, log, medication, settings)
            val doseText = buildString {
                append(medication.dose)
                if (medication.unit.isNotBlank()) append(" ").append(medication.unit)
            }
            val title = "İlaç zamanı: ${medication.name}"
            val stockText = if (medication.currentStock >= 0.0) {
                val s = if (medication.currentStock == medication.currentStock.toLong().toDouble()) {
                    medication.currentStock.toLong().toString()
                } else medication.currentStock.toString()
                " • Stok: $s ${medication.unit}"
            } else ""
            val text = if (doseText.isNotBlank()) doseText else "İlacınızı alma vakti geldi" + stockText

            val builder = NotificationCompat.Builder(context, MED_CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(false)
                .setContentIntent(fullScreenPi)
                .addAction(
                    android.R.drawable.ic_input_add, "Alındı",
                    actionPendingIntent(context, actionIntent(context, ACTION_TAKEN, log), notifId * 10 + 1)
                )
                .addAction(
                    android.R.drawable.ic_menu_recent_history, "Ertele",
                    actionPendingIntent(context, actionIntent(context, ACTION_SNOOZE, log), notifId * 10 + 2)
                )
                .addAction(
                    android.R.drawable.ic_menu_close_clear_cancel, "Atla",
                    actionPendingIntent(context, actionIntent(context, ACTION_SKIP, log), notifId * 10 + 3)
                )
                .addAction(
                    android.R.drawable.ic_delete, "Yoksay",
                    actionPendingIntent(context, actionIntent(context, ACTION_IGNORE, log), notifId * 10 + 4)
                )
            try {
                NotificationManagerCompat.from(context).notify(notifId, builder.build())
            } catch (_: SecurityException) {
                // POST_NOTIFICATIONS yoksa sessizce geç
            }
        }

        // Tek ses kaynağı: kanal sessiz; alarm zil sesini burada başlat (önceki her zaman durdurulur)
        RingtonePlayer.start(context.applicationContext, settings?.soundUri ?: "")
    }

    /** Genel hatırlatıcı bildirimi (tek seferlik). */
    fun showGeneralReminder(context: Context, text: String) {
        val builder = NotificationCompat.Builder(context, MEAS_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Hatırlatıcı")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
        try {
            NotificationManagerCompat.from(context).notify(7001, builder.build())
        } catch (_: SecurityException) {
        }
    }

    fun showMeasurementNotification(context: Context, reminderId: Long, metricTypeName: String, label: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_METRIC, metricTypeName)
        }
        val pi = PendingIntent.getActivity(
            context, measurementNotificationId(reminderId), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, MEAS_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Ölçüm zamanı")
            .setContentText("$label ölçümü yapma vakti geldi")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_input_add, "Ölçüm Yap", pi)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(measurementNotificationId(reminderId), notification)
        } catch (_: SecurityException) {
        }
    }

    fun showStockAlert(context: Context, medication: Medication, low: Boolean) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_STOCK, medication.id)
        }
        val pi = PendingIntent.getActivity(
            context, STOCK_NOTIF_ID, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val text = if (low) {
            "${medication.name} stoğu azaldı: ${medication.currentStock} ${medication.unit} kaldı (en az ${medication.minStock} olmalı)."
        } else {
            "${medication.name} stoğu üst sınırın üstünde: ${medication.currentStock} ${medication.unit} (en çok ${medication.maxStock} olmalı)."
        }
        val notification = NotificationCompat.Builder(context, MED_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(if (low) "İlaç bitiyor" else "İlaç stoğu fazla")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(STOCK_NOTIF_ID, notification)
        } catch (_: SecurityException) {
        }
    }

    /** Öğlene kadar su kaydı girilmediyse 12:01'de gösterilen tavsiye bildirimi. */
    fun showWaterRecommendation(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_METRIC, "WATER")
        }
        val pi = PendingIntent.getActivity(
            context, 9101, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, MEAS_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Su içmeyi unutma")
            .setContentText("Öğlene kadar bugün su kaydı girmedin. Bir bardak su içmeyi unutma. (Tavsiye bildirimi — tıbbi değerlendirme değildir.)")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Öğlene kadar bugün su kaydı girmedin. Bir bardak su içmeyi unutma. (Tavsiye bildirimi — tıbbi değerlendirme değildir.)"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_input_add, "Su Ekle", pi)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(9101, notification)
        } catch (_: SecurityException) {
        }
    }

    /** Gün sonu adım hedefi sonucu bildirimi (20:00'de gösterilir). */
    fun showStepGoalResult(context: Context, current: Long, goal: Int, met: Boolean) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_METRIC, "STEP")
        }
        val pi = PendingIntent.getActivity(
            context, 9201, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (met) "Adım hedefini tamamladın!" else "Adım hedefine ulaşılamadı"
        val text = if (met) {
            "Bugün $current / $goal adım attın. Harikasın, devam et!"
        } else {
            "Bugün $current / $goal adım attın. Hedefe ${goal - current} adım kala kaldın."
        }
        val notification = NotificationCompat.Builder(context, MEAS_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(9201, notification)
        } catch (_: SecurityException) {
        }
    }

    /** Pazar tartım tavsiye bildirimi (son 7 günde kilo kaydı yoksa gösterilir). */
    fun showWeightRecommendation(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_METRIC, "WEIGHT")
        }
        val pi = PendingIntent.getActivity(
            context, 9102, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, MEAS_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Tartım zamanı")
            .setContentText("Bu hafta kilo ölçümü kaydetmedin. Tartılıp kilonu eklemeyi unutma. (Tavsiye bildirimi — tıbbi değerlendirme değildir.)")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Bu hafta kilo ölçümü kaydetmedin. Tartılıp kilonu eklemeyi unutma. (Tavsiye bildirimi — tıbbi değerlendirme değildir.)"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_input_add, "Kilo Ekle", pi)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(9102, notification)
        } catch (_: SecurityException) {
        }
    }

    fun cancelIntakeNotification(context: Context, logId: Long) {
        NotificationManagerCompat.from(context).cancel(intakeNotificationId(logId))
    }

    suspend fun checkStockThresholds(context: Context, medication: Medication) {
        if (medication.maxStock > 0.0 && medication.currentStock > medication.maxStock) {
            showStockAlert(context, medication, low = false)
        } else if (medication.currentStock <= medication.minStock) {
            showStockAlert(context, medication, low = true)
        }
    }
}
