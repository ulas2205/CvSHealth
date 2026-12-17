package com.example.cvshealth.ui

import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cvshealth.data.CvSHealthDatabase
import com.example.cvshealth.data.IntakeLog
import com.example.cvshealth.notification.AlarmExtras
import com.example.cvshealth.notification.NotificationHelper
import com.example.cvshealth.notification.RingtonePlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Tam ekran ilaç uyarısı.
 * Koyu mod: siyah zemin / beyaz metin. Açık mod: beyaz zemin / siyah metin.
 * Alt butonlar: Alındı / Ertele / Atla (bildirim aksiyonlarıyla aynı alıcıyı kullanır).
 */
class FullScreenAlertActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MED_NAME = "med_name"
        const val EXTRA_MED_DOSE = "med_dose"
        const val EXTRA_MED_UNIT = "med_unit"
        const val EXTRA_MED_STOCK = "med_stock"
    }

    private var logId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }

        logId = intent.getLongExtra(AlarmExtras.KEY_LOG_ID, -1L)
        val scheduleId = intent.getLongExtra(AlarmExtras.KEY_SCHEDULE_ID, -1L)
        val medicationId = intent.getLongExtra(AlarmExtras.KEY_MEDICATION_ID, -1L)
        val plannedAt = intent.getLongExtra(AlarmExtras.KEY_PLANNED_AT, 0L)
        val doseAmount = intent.getDoubleExtra(AlarmExtras.KEY_DOSE_AMOUNT, 0.0)
        val medName = intent.getStringExtra(EXTRA_MED_NAME) ?: "İlaç"
        val medDose = intent.getStringExtra(EXTRA_MED_DOSE) ?: ""
        val medUnit = intent.getStringExtra(EXTRA_MED_UNIT) ?: ""
        val medStock = intent.getDoubleExtra(EXTRA_MED_STOCK, -1.0)

        val night = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val bg = if (night) Color.BLACK else Color.WHITE
        val fg = if (night) Color.WHITE else Color.BLACK
        val dim = if (night) Color.LTGRAY else Color.DKGRAY

        val density = resources.displayMetrics.density
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(bg)
            setPadding((24 * density).toInt(), (24 * density).toInt(), (24 * density).toInt(), (24 * density).toInt())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val timeText = if (plannedAt > 0L) {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(plannedAt)
        } else ""
        val doseLine = listOf(medDose, medUnit).filter { it.isNotBlank() }.joinToString(" ")

        val title = TextView(this).apply {
            text = medName
            textSize = 34f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(fg)
            gravity = Gravity.CENTER
        }
        val doseView = TextView(this).apply {
            text = listOf(doseLine, timeText).filter { it.isNotBlank() }.joinToString("  •  ")
            textSize = 22f
            setTextColor(fg)
            gravity = Gravity.CENTER
        }
        val stockView = TextView(this).apply {
            text = if (medStock >= 0.0) {
                val s = if (medStock == medStock.toLong().toDouble()) {
                    medStock.toLong().toString()
                } else medStock.toString()
                "Kalan stok: $s ${medUnit}"
            } else ""
            textSize = 20f
            setTextColor(fg)
            gravity = Gravity.CENTER
            visibility = if (medStock >= 0.0) android.view.View.VISIBLE else android.view.View.GONE
        }
        val disclaimer = TextView(this).apply {
            text = "Tıbbi değerlendirme değildir. İlacı doktorunuzun belirttiği şekilde kullanın."
            textSize = 12f
            setTextColor(dim)
            gravity = Gravity.CENTER
        }

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (40 * density).toInt() }
        }
        fun actionButton(label: String, bgColor: Int, action: String): Button {
            val b = Button(this@FullScreenAlertActivity).apply {
                text = label
                textSize = 14f
                minWidth = 0
                minimumWidth = 0
                isAllCaps = false
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 14 * density
                    setColor(bgColor)
                }
                setPadding((6 * density).toInt(), (14 * density).toInt(), (6 * density).toInt(), (14 * density).toInt())
                // Dört buton ekrana eşit sığsın (Yoksay sağ kenardan taşmasın)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { marginEnd = (6 * density).toInt() }
                setOnClickListener {
                    val log = IntakeLog(
                        id = logId, scheduleId = scheduleId, medicationId = medicationId,
                        plannedAt = plannedAt, amountUsed = doseAmount
                    )
                    sendBroadcast(
                        NotificationHelper.actionIntent(this@FullScreenAlertActivity, action, log)
                    )
                    finish()
                }
            }
            return b
        }
        buttonRow.addView(actionButton("Alındı", Color.parseColor("#2E7D32"), NotificationHelper.ACTION_TAKEN))
        buttonRow.addView(actionButton("Ertele", Color.parseColor("#EF6C00"), NotificationHelper.ACTION_SNOOZE))
        buttonRow.addView(actionButton("Atla", Color.parseColor("#616161"), NotificationHelper.ACTION_SKIP))
        buttonRow.addView(actionButton("Yoksay", Color.parseColor("#37474F"), NotificationHelper.ACTION_IGNORE))

        root.addView(title)
        root.addView(doseView)
        root.addView(stockView)
        root.addView(buttonRow)
        root.addView(disclaimer.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (32 * density).toInt() }
        })
        setContentView(root)

        lifecycleScope.launch {
            val soundUri = withContext(Dispatchers.IO) {
                try {
                    CvSHealthDatabase.getInstance(this@FullScreenAlertActivity)
                        .settingsDao().get()?.soundUri ?: ""
                } catch (_: Exception) {
                    ""
                }
            }
            RingtonePlayer.start(this@FullScreenAlertActivity, soundUri)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        RingtonePlayer.stop()
    }

    /** Geri tuşu ile kapatılmasın: kullanıcı Alındı / Ertele / Atla / Yoksay sebat vermeli. */
    override fun onBackPressed() = Unit
}
