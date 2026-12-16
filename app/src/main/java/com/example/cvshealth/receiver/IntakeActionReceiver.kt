package com.example.cvshealth.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.cvshealth.data.CvSHealthDatabase
import com.example.cvshealth.data.IntakeStatus
import com.example.cvshealth.data.StockMove
import com.example.cvshealth.data.StockMoveReason
import com.example.cvshealth.notification.AlarmExtras
import com.example.cvshealth.notification.AlarmScheduler
import com.example.cvshealth.notification.NotificationHelper
import com.example.cvshealth.notification.RingtonePlayer
import com.example.cvshealth.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Bildirim aksiyonları ve widget onay kutusu: Alındı / Ertele / Atla. */
class IntakeActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handle(context.applicationContext, intent)
            } catch (_: Exception) {
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handle(context: Context, intent: Intent) {
        val logId = intent.getLongExtra(AlarmExtras.KEY_LOG_ID, -1L)
        if (logId <= 0L) return
        val db = CvSHealthDatabase.getInstance(context)
        val log = db.intakeLogDao().getById(logId) ?: return
        val now = System.currentTimeMillis()
        RingtonePlayer.stop()

        when (intent.action) {
            NotificationHelper.ACTION_TAKEN -> {
                if (log.status == IntakeStatus.TAKEN) return
                val amount = intent.getDoubleExtra(AlarmExtras.KEY_DOSE_AMOUNT, log.amountUsed)
                db.intakeLogDao().setStatus(logId, IntakeStatus.TAKEN, now, amount)
                if (amount != 0.0) {
                    db.medicationDao().adjustStock(log.medicationId, -amount, now)
                    db.stockMoveDao().insert(
                        StockMove(
                            medicationId = log.medicationId,
                            changeAmount = -amount,
                            reason = StockMoveReason.USE,
                            createdAt = now
                        )
                    )
                    db.medicationDao().getById(log.medicationId)?.let { med ->
                        NotificationHelper.checkStockThresholds(context, med)
                    }
                }
            }
            NotificationHelper.ACTION_SNOOZE -> {
                db.intakeLogDao().setStatus(logId, IntakeStatus.SNOOZED, 0L, log.amountUsed)
                val minutes = db.settingsDao().get()?.snoozeMinutes ?: 15
                AlarmScheduler.scheduleSnooze(context, logId, now + minutes * 60_000L)
            }
            NotificationHelper.ACTION_SKIP, NotificationHelper.ACTION_IGNORE -> {
                if (log.status != IntakeStatus.TAKEN) {
                    db.intakeLogDao().setStatus(logId, IntakeStatus.SKIPPED, 0L, log.amountUsed)
                }
            }
            else -> return
        }
        NotificationHelper.cancelIntakeNotification(context, logId)
        WidgetUpdater.updateAll(context)
    }
}
