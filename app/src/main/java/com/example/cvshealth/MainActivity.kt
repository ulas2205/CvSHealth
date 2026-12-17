package com.example.cvshealth

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.RingtoneManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.telephony.SmsManager
import androidx.activity.result.ActivityResultLauncher
import android.text.Editable
import android.text.InputType
import android.text.method.DigitsKeyListener
import android.view.inputmethod.InputMethodManager
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.view.ContextThemeWrapper
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.inputmethod.EditorInfo
import android.content.res.ColorStateList
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.FrameLayout
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.CheckBox
import android.widget.Spinner
import android.widget.Switch
import android.widget.TimePicker
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.example.cvshealth.data.AppSettings
import com.example.cvshealth.data.CvSHealthDatabase
import com.example.cvshealth.data.IntakeLog
import com.example.cvshealth.data.IntakeStatus
import com.example.cvshealth.data.MeasurementReminder
import com.example.cvshealth.data.MeasurementReminderType
import com.example.cvshealth.data.Medication
import com.example.cvshealth.data.MetricEntry
import com.example.cvshealth.data.MetricType
import com.example.cvshealth.data.ReferenceValue
import com.example.cvshealth.data.ReminderRepeatType
import com.example.cvshealth.data.RepeatType
import com.example.cvshealth.data.Schedule
import com.example.cvshealth.data.StockMove
import com.example.cvshealth.data.StockMoveReason
import com.example.cvshealth.data.Target
import com.example.cvshealth.notification.AlarmScheduler
import com.example.cvshealth.notification.NotificationHelper
import com.example.cvshealth.report.ReportGenerator
import com.example.cvshealth.service.HomeWatchService
import com.example.cvshealth.widget.EmergencyWidgetProvider
import com.example.cvshealth.widget.StepCounterWidgetProvider
import com.example.cvshealth.widget.WidgetUpdater
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_OPEN_METRIC = "open_metric"
        const val EXTRA_OPEN_STOCK = "open_stock"
        const val EXTRA_OPEN_EMERGENCY = "open_emergency"

        // Talep kodları
        private const val REQ_CONTACTS = 2001
        private const val REQ_LOCATION = 2002
        private const val REQ_SMS = 2003
        private const val REQ_CALL = 2004
        private const val REQ_AUDIO = 2005
    }

    private val db by lazy { CvSHealthDatabase.getInstance(this) }
    private lateinit var root: LinearLayout
    private lateinit var contentHost: SwipeFrameLayout
    private var medListRoot: LinearLayout? = null
    private var tabLayoutRef: TabLayout? = null
    private var currentTab = 0
    private var built = false

    private var settings: AppSettings? = null
    /** Büyük yazı modu açık mı (yaşlı kullanıcılar için). */
    private var largeText: Boolean = false

    // ------------------------------------------------------------------
    // Adım sayacı (yerel sensör, Google Fit API'si olmadan)
    // ------------------------------------------------------------------
    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private var stepListener: SensorEventListener? = null
    /** Bugünkü ilk okuma değeri (cihaz yeniden başlatıldığında sensör sıfırlanabilir). */
    private var stepBase: Long? = null
    /** Zaten bildirim verilen yüzde aşamaları (25, 50, 75, 100). */
    private val stepNotificationsSent = mutableSetOf<Int>()
    /** Bugünkü toplam adım sayısı (sensörden; onPause'da kalıcı tutulur, gün sonu bildirimi için). */
    private var stepCountToday: Long = 0

    private lateinit var stepCountView: TextView
    private lateinit var stepGoalView: TextView
    private lateinit var stepPercentView: TextView
    private var medications: List<Medication> = emptyList()
    private var schedulesByMed: Map<Long, List<Schedule>> = emptyMap()
    private var todayLogs: List<IntakeLog> = emptyList()
    private var metricEntries: List<MetricEntry> = emptyList()
    private var references: Map<MetricType, ReferenceValue?> = emptyMap()
    private var targets: Map<MetricType, Target?> = emptyMap()
    private var reminders: List<MeasurementReminder> = emptyList()

    // ------------------------------------------------------------------
    // Acil durum
    // ------------------------------------------------------------------
    /** 3 acil kişi: isim + telefon (SharedPreferences'te saklanır). */
    private data class EmergencyContact(val name: String, val phone: String)
    private val PREFS_EMERGENCY = "cvshealth_emergency"
    private val KEY_EMERGENCY_CONTACTS = "emergency_contacts"

    /** Seçili rehber kişisinin hangi slota geleceği (0, 1 veya 2). */
    private var pendingContactSlot = -1

    /** Konum alıcı dinleyici. */
    private var locationListener: LocationListener? = null
    /** Acil durum konum SMS'i zaten gönderilmiş mi (tekrar engellemek için). */
    private var locationSmsSent = false
    private var locationManager: LocationManager? = null
    /** Ses yöneticisi (hoparlör/mikrofon). */
    private var audioManager: AudioManager? = null

    private var selectedMetric: MetricType = MetricType.GLUCOSE
    private var metricsListBox: LinearLayout? = null
    private lateinit var valueInputRef: EditText

    /** Bir su bardağı = 200 mL (standart su bardağı / NHS 200 ml tumbler ölçüsü). */
    private val glassMl = 200.0

    /** Ölçüm ekranındaki giriş türleri (Tansiyon tek başlık, içinde B+K). */
    private enum class UiType { GLUCOSE, BP, WATER, WEIGHT }

    private var selectedUi: UiType = UiType.GLUCOSE
    private var bpRowRef: LinearLayout? = null

    /** Şeker ölçümü için öğün durumu ("Aç"/"Tok"); seçilmeden değer girilemez. */
    private var glucoseMealState: String? = null

    private val ringtonePicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            val title = result.data?.getStringExtra(RingtoneManager.EXTRA_RINGTONE_TITLE) ?: "Seçili ses"
            val current = settings ?: AppSettings()
            val updated = current.copy(
                soundUri = uri?.toString() ?: "", soundTitle = title,
                updatedAt = System.currentTimeMillis()
            )
            lifecycleScope.launch(Dispatchers.IO) {
                db.settingsDao().save(updated)
                NotificationHelper.refreshChannels(this@MainActivity, updated)
                withContext(Dispatchers.Main) {
                    settings = updated
                    toast("Ses kaydedildi: $title")
                    refresh()
                }
            }
        }
    }

    private val backupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument()
    ) { uri ->
        uri?.let { backupDatabaseTo(it) }
    }

    // Rehber seçici sonucu (acil kişi seçimi)
    private val contactPickerLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && pendingContactSlot >= 0) {
            val data = result.data ?: run {
                toast("Kişi seçilemedi")
                return@registerForActivityResult
            }
            val contactUri = data.data
            if (contactUri == null) {
                toast("Kişi seçilemedi")
                return@registerForActivityResult
            }
            val name = readContactName(contactUri)
            val phone = readContactPhone(contactUri)
            if (phone.isBlank()) {
                toast("Bu kişinin telefon numarası yok")
                return@registerForActivityResult
            }
            saveEmergencyContact(pendingContactSlot, EmergencyContact(name, phone))
            pendingContactSlot = -1
            // "Diğer" sekmesini yeniden açarak acil durum bölümünü yenile
            showTab(3)
            toast("$name acil kişi olarak kaydedildi")
        }
    }

    private val restoreLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { restoreDatabaseFrom(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedMetric = metricFromExtra(intent.getStringExtra(EXTRA_OPEN_METRIC)) ?: MetricType.GLUCOSE
        selectedUi = when (selectedMetric) {
            MetricType.WATER -> UiType.WATER
            MetricType.WEIGHT -> UiType.WEIGHT
            MetricType.SYSTOLIC, MetricType.DIASTOLIC -> UiType.BP
            MetricType.GLUCOSE -> UiType.GLUCOSE
        }
        currentTab = if (intent.hasExtra(EXTRA_OPEN_STOCK)) 1 else 0

        // Uygulama simgesine uzun basımdan gelen widget shortcut'ı
        val widgetExtra = intent.getStringExtra("open_widget")
        when (widgetExtra) {
            "step" -> currentTab = 3   // Diğer sekmesi (Adım Sayacı burada)
            "meds" -> currentTab = 1   // İlaçlarım sekmesi
            "intakes" -> currentTab = 2 // Raporlar sekmesi (Gelecek Alımlar burada)
            else -> Unit
        }
        // Acil Durum widget'ı: Diğer sekmesini aç (acil durum bölümü zaten orada)
        if ("true".equals(intent.getStringExtra(EXTRA_OPEN_EMERGENCY))) {
            currentTab = 3
        }

        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val tabContext = ContextThemeWrapper(this, R.style.ThemeOverlay_CvSHealth_Tabs)
        val tabLayout = TabLayout(tabContext).apply {
            tabMode = TabLayout.MODE_FIXED
            tabGravity = TabLayout.GRAVITY_FILL
            elevation = dp(2).toFloat()
            addTab(newTab().setText("Ölçümler").setIcon(R.drawable.ic_tab_measure))
            addTab(newTab().setText("İlaçlarım").setIcon(R.drawable.ic_tab_meds))
            addTab(newTab().setText("Raporlar").setIcon(R.drawable.ic_tab_reports))
            addTab(newTab().setText("Diğer").setIcon(R.drawable.ic_tab_more))
            if (currentTab in 0..3) selectTab(getTabAt(currentTab))
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    if (::contentHost.isInitialized) showTab(tab.position)
                }
                override fun onTabUnselected(tab: TabLayout.Tab?) = Unit
                override fun onTabReselected(tab: TabLayout.Tab?) = Unit
            })
        }
        tabLayoutRef = tabLayout
        contentHost = SwipeFrameLayout(this)
        outer.addView(tabLayout)
        outer.addView(
            contentHost,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )
        setContentView(outer)

        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        ensureHomeWatch()
        refresh()
    }

    override fun onPause() {
        super.onPause()
        stepListener?.let { sensorManager.unregisterListener(it) }
        saveStepCount()
    }

    override fun onResume() {
        super.onResume()
        if (built) refresh()
        // Yeni gün başlangıcıysa sayacı ve aşama bildirimlerini sıfırla
        val prefs = getSharedPreferences("cvshealth_steps", Context.MODE_PRIVATE)
        val savedDate = prefs.getLong("steps_date", 0L)
        if (savedDate < startOfDay(System.currentTimeMillis())) {
            stepBase = null
            stepCountToday = 0
            stepNotificationsSent.clear()
        }
        setupStepSensor()
    }

    /** Yerel adım sayacı sensörünü başlatır (izin yoksa ister). */
    private fun setupStepSensor() {
        try {
            sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            if (stepSensor == null) {
                return
            }
            // Android 10+ için aktivite tanıma izni
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.ACTIVITY_RECOGNITION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.ACTIVITY_RECOGNITION),
                    1001
                )
                return
            }
            stepListener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val raw = event.values[0].toLong()
                    if (stepBase == null) {
                        stepBase = raw
                    }
                    val current = raw - stepBase!!
                    stepCountToday = current
                    val goal = settings?.stepGoal ?: 8000
                    val pct = if (goal > 0) (current * 100 / goal).coerceAtMost(100) else 0
                    runOnUiThread {
                        if (::stepCountView.isInitialized) {
                            stepCountView.text = "$current adım"
                            stepGoalView.text = "Günlük hedef: $goal"
                            stepPercentView.text = "İlerleme: %$pct"
                        }
                        if (settings?.stepNotificationsEnabled == true) {
                            for (threshold in listOf(25, 50, 75, 100)) {
                                if (pct >= threshold && threshold !in stepNotificationsSent) {
                                    stepNotificationsSent.add(threshold)
                                    NotificationHelper.showGeneralReminder(
                                        this@MainActivity,
                                        "Adım hedefi: %$threshold ($current / $goal adım)"
                                    )
                                    break
                                }
                            }
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(stepListener!!, stepSensor!!, SensorManager.SENSOR_DELAY_FASTEST)
        } catch (_: Exception) {
            // Sensör desteklemiyorsa sessizce geç
        }
    }

    // ------------------------------------------------------------------
    // Veri yükleme + ekran kurulumu
    // ------------------------------------------------------------------

    private fun refresh() {
        lifecycleScope.launch(Dispatchers.IO) {
            settings = db.settingsDao().get() ?: AppSettings().also { db.settingsDao().save(it) }
            largeText = settings?.fontSizeLarge == true
            medications = db.medicationDao().observeAll().first()
            schedulesByMed = medications.associate { med ->
                med.id to db.scheduleDao().observeByMedication(med.id).first()
            }
            val dayStart = startOfDay(System.currentTimeMillis())
            todayLogs = db.intakeLogDao().observeInRange(dayStart, dayStart + 86_400_000L).first()
            metricEntries = MetricType.values().flatMap { type ->
                db.metricEntryDao().observeByTypeInRange(type, 0L, Long.MAX_VALUE).first()
            }.sortedByDescending { it.measuredAt }.take(200)
            references = MetricType.values().associateWith { type ->
                db.referenceValueDao().getByMetric(type).firstOrNull { it.ageGroup.isBlank() }
                    ?: db.referenceValueDao().getByMetric(type).firstOrNull()
            }
            targets = MetricType.values().associateWith { type -> db.targetDao().activeForMetric(type) }
            reminders = db.measurementReminderDao().observeAll().first()
            withContext(Dispatchers.Main) {
                applyDarkTheme(settings?.darkTheme == true)
                buildUi()
                built = true
            }
        }
    }

    private fun buildUi() {
        showTab(currentTab)
    }

    /**
     * Sekmeler: 0=Ölçümler (ana giriş, yalnızca ölçüm ekranı) · 1=İlaçlarım (liste + altta ekle butonu)
     * 2=Raporlar · 3=Diğer (bugünkü alımlar, hatırlatıcılar, ayarlar)
     */
    private fun showTab(index: Int) {
        currentTab = index
        if (!::contentHost.isInitialized) return
        contentHost.removeAllViews()
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        root = page
        when (index) {
            0 -> {
                root.addView(text("CvSHealth", 26f, bold = true))
                root.addView(text(
                    "Bu uygulama tıbbi değerlendirme değildir. Değerler bilgilendirme amaçlıdır; doktorunuza danışın.",
                    12f, color = Color.GRAY
                ))
                metricsSection()
            }
            1 -> medicationsSection()
            2 -> {
                todaySection()
                reportsSection()
            }
            else -> generalReminderSection()
        }
        root.addView(text(
            "Not: Bu uygulama tıbbi tanı veya tedavi önermez; yalnızca kayıt ve hatırlatma yapar.",
            12f, color = Color.GRAY
        ))
        contentHost.addView(ScrollView(this).apply { addView(page) })
    }
    private var medSearchText = ""

    private fun medicationsSection() {
        root.addView(sectionTitle("Kayıtlı İlaçlarım"))
        val search = editText("İlaç ara...").apply {
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: android.text.Editable?) {
                    medSearchText = (s ?: "").toString()
                    renderMedicationList()
                }
            })
        }
        root.addView(search)

        medListRoot = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(medListRoot!!)

        renderMedicationList()

        val addButton = button("+ İlaç Ekle") { showMedicationEditor(null) }.apply {
            textSize = 13f
            setPadding(dp(10), dp(2), dp(10), dp(2))
            (layoutParams as LinearLayout.LayoutParams).gravity = Gravity.END
        }
        root.addView(addButton)
    }

    private fun renderMedicationList() {
        val box = medListRoot ?: return
        box.removeAllViews()
        val filtered = medications.filter {
            medSearchText.isBlank() || it.name.lowercase().contains(medSearchText.lowercase())
        }
        if (filtered.isEmpty()) {
            box.addView(text("Henüz ilaç yok (aramada eşleşme yok).", 14f))
            return
        }
        filtered.forEach { med ->
            val schedText = schedulesByMed[med.id].orEmpty().joinToString(", ") { it.timeHhmm }
            fun fmtStock(v: Double): String =
                if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
            val stockLabel: Pair<String, Int>? = when {
                med.currentStock < 0.0 ->
                    "Stok: ${fmtStock(med.currentStock)}" to Color.RED
                med.currentStock < med.minStock ->
                    "Stok: ${fmtStock(med.currentStock)}" to Color.rgb(0xEF, 0x6C, 0x00)
                else -> null
            }
            val lastLog = todayLogs.filter { it.medicationId == med.id }.maxByOrNull { it.plannedAt }
            val statusPair: Pair<String, Int>? = lastLog?.let { statusLabelColor(it) }
            val line = SpannableStringBuilder().apply {
                append(med.name)
                if (med.unit.isNotBlank()) append(" (${med.unit})")
                if (schedText.isNotBlank()) append(" — ").append(schedText)
                if (statusPair != null) {
                    val start = length
                    append("  •  ").append(statusPair.first)
                    setSpan(
                        ForegroundColorSpan(statusPair.second), start, length,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
                if (stockLabel != null) {
                    val start = length
                    append("  •  ").append(stockLabel.first)
                    setSpan(
                        ForegroundColorSpan(stockLabel.second), start, length,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
                append("  ›")
            }
            val titleView = text(line.toString(), 19f, bold = true).apply {
                text = line
                setOnClickListener { showMedicationEditor(med) }
            }
            box.addView(titleView)
        }
    }

    private fun todaySection() {
        root.addView(sectionTitle("Bugünkü Alımlar"))
        if (todayLogs.isEmpty()) {
            root.addView(text("Bugün için kayıt yok.", 14f))
            return
        }
        val medNames = medications.associate { it.id to it.name }
        todayLogs.sortedBy { it.plannedAt }.forEach { log ->
            val (label, color) = statusLabelColor(log)
            val line = "${formatTime(log.plannedAt)}  ${medNames[log.medicationId] ?: "İlaç"}  —  $label"
            root.addView(text(line, 14f, color = color))
        }
    }

    private fun metricsSection() {
        root.addView(sectionTitle("Ölçümler"))
        val labels = listOf("Şeker", "Tansiyon", "Su", "Kilo")
        val uiTypes = UiType.values().toList()
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, labels)
            setSelection(uiTypes.indexOf(selectedUi).coerceAtLeast(0))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    selectedUi = uiTypes[position]
                    selectedMetric = when (selectedUi) {
                        UiType.GLUCOSE -> MetricType.GLUCOSE
                        UiType.BP -> MetricType.SYSTOLIC
                        UiType.WATER -> MetricType.WATER
                        UiType.WEIGHT -> MetricType.WEIGHT
                    }
                    if (::valueInputRef.isInitialized && ::valueInputRef.isInitialized) {
                        valueInputRef.visibility = if (selectedUi == UiType.BP) View.GONE else View.VISIBLE
                        valueInputRef.visibility = if (selectedUi == UiType.BP) View.GONE else View.VISIBLE
                        applyMetricValueState()
                    }
                    bpRowRef?.visibility = if (selectedUi == UiType.BP) View.VISIBLE else View.GONE
                    updateMetricsList()
                }
                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
        }
        root.addView(spinner)

        // Tansiyon tek başlık: B.Tansiyon ve K.Tansiyon yan yana girilir
        val bpBInput = editText(
            "B.Tansiyon (Sistolik)",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        bpBInput.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        val bpKInput = editText(
            "K.Tansiyon (Diastolik)",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        bpKInput.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            .apply { marginStart = dp(8) }
        val bpRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            visibility = if (selectedUi == UiType.BP) View.VISIBLE else View.GONE
            addView(bpBInput)
            addView(bpKInput)
        }
        bpRowRef = bpRow
        root.addView(bpRow)

        val valueInput = editText(
            if (selectedMetric == MetricType.WATER) "Bardak sayısı (örn. 2)" else "Değer",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        valueInputRef = valueInput
        valueInput.visibility = if (selectedUi == UiType.BP) View.GONE else View.VISIBLE

        applyMetricValueState()

        val noteInput = editText("Not (isteğe bağlı)")
        root.addView(valueInput)
        root.addView(noteInput)
        root.addView(button("Ölçümü Kaydet", primary = true) {
            if (selectedUi == UiType.BP) {
                val bValue = bpBInput.text.toString().replace(",", ".").toDoubleOrNull()
                val kValue = bpKInput.text.toString().replace(",", ".").toDoubleOrNull()
                if (bValue == null || kValue == null) {
                    toast("B.Tansiyon ve K.Tansiyon değerlerini gir")
                    return@button
                }
                val nowMs = System.currentTimeMillis()
                val note = noteInput.text.toString().trim()
                lifecycleScope.launch(Dispatchers.IO) {
                    db.metricEntryDao().insert(
                        MetricEntry(
                            type = MetricType.SYSTOLIC, value = bValue, unit = "mmHg",
                            measuredAt = nowMs, contextNote = note
                        )
                    )
                    db.metricEntryDao().insert(
                        MetricEntry(
                            type = MetricType.DIASTOLIC, value = kValue, unit = "mmHg",
                            measuredAt = nowMs, contextNote = note
                        )
                    )
                    withContext(Dispatchers.Main) {
                        toast("Tansiyon kaydedildi")
                        refresh()
                    }
                }
                return@button
            }
            if (selectedMetric == MetricType.GLUCOSE && glucoseMealState == null) {
                toast("Lütfen önce öğün durumunu seçin (Aç / Tok)")
                return@button
            }
            val value = valueInput.text.toString().replace(",", ".").toDoubleOrNull()
            if (value == null) {
                toast("Geçerli bir sayı gir")
                return@button
            }
            val type = selectedMetric
            val unit = unitOf(type)
            // Su girişinde sayı bardak demektir: mL'ye çevirerek sakla (1 bardak = 200 mL)
            val storedValue = if (type == MetricType.WATER) value * glassMl else value
            var note = noteInput.text.toString().trim()
            if (type == MetricType.GLUCOSE && glucoseMealState != null) {
                note = if (note.isBlank()) glucoseMealState!! else "[$glucoseMealState] $note"
            }
            lifecycleScope.launch(Dispatchers.IO) {
                db.metricEntryDao().insert(
                    MetricEntry(type = type, value = storedValue, unit = unit, contextNote = note)
                )
                withContext(Dispatchers.Main) {
                    toast("Kaydedildi")
                    refresh()
                }
            }
        })

        metricsListBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(metricsListBox!!)
        updateMetricsList()
    }

    /**
     * Ölçüm türüne göre değer alanının durumunu ayarlar. Şeker seçiliyken değer alanı
     * kilitlidir: dokununca aç/tok diyalogu açılır, seçim yapılmadan yazı girilemez.
     */
    private fun applyMetricValueState() {
        if (!::valueInputRef.isInitialized || !::valueInputRef.isInitialized) return
        if (selectedMetric == MetricType.GLUCOSE) {
            glucoseMealState = null
            valueInputRef.setText("")
            valueInputRef.hint = "Değer (önce Aç/Tok seçin)"
            valueInputRef.keyListener = null
            // Dokunuş doğrudan diyalogu açar; alan odaklanıp klavye açmaz (çift dokunuş gerekmez).
            valueInputRef.setOnTouchListener { _, ev ->
                if (glucoseMealState == null && ev.actionMasked == MotionEvent.ACTION_UP) {
                    showMealStateDialog()
                    true
                } else false
            }
        } else {
            glucoseMealState = null
            valueInputRef.setOnTouchListener(null)
            valueInputRef.keyListener = DigitsKeyListener.getInstance(true, true)
            valueInputRef.hint = if (selectedMetric == MetricType.WATER) "Bardak sayısı (örn. 2)" else "Değer"
        }
    }

    /** Aç/Tok seçimi; "Tamam" onaylamadan seçim işlenmez, "Vazgeç" iptal eder. */
    private fun showMealStateDialog() {
        val items = arrayOf("Aç", "Tok")
        var secim: String? = glucoseMealState
        val index = when (glucoseMealState) { "Aç" -> 0; "Tok" -> 1; else -> -1 }
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Öğün durumu seçin")
            .setSingleChoiceItems(items, index) { _, which -> secim = items[which] }
            .setPositiveButton("Tamam") { _, _ ->
                val s = secim
                if (s == null) {
                    toast("Aç veya Tok seçin")
                    return@setPositiveButton
                }
                glucoseMealState = s
                valueInputRef.hint = "Değer ($s)"
                valueInputRef.setOnTouchListener(null)
                valueInputRef.keyListener = DigitsKeyListener.getInstance(true, true)
                valueInputRef.requestFocus()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(valueInputRef, InputMethodManager.SHOW_IMPLICIT)
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun updateMetricsList() {
        val box = metricsListBox ?: return
        box.removeAllViews()
        val mine = metricEntries.filter { it.type == selectedMetric }.sortedByDescending { it.measuredAt }
        if (selectedUi == UiType.BP) {
            val diasList = metricEntries.filter { it.type == MetricType.DIASTOLIC }.sortedBy { it.measuredAt }
            fun diaFor(sys: MetricEntry): MetricEntry? =
                diasList.firstOrNull { kotlin.math.abs(it.measuredAt - sys.measuredAt) < 5000 }
            if (mine.isEmpty()) {
                box.addView(text("Tansiyon kaydı yok.", 13f))
            }
            mine.take(10).forEach { s ->
                val d = diaFor(s)
                val out = isOutOfRange(s) || (d != null && isOutOfRange(d))
                val line = "${formatDateTime(s.measuredAt)} — B.Tansiyon ${s.value.toInt()} / " +
                    "K.Tansiyon ${d?.value?.toInt()?.toString() ?: "-"} mmHg" +
                    if (out) "  (hedef/ref dışı)" else ""
                val tv = text(line, 14f, color = if (out) Color.RED else Color.BLACK)
                tv.setOnClickListener { showMetricEditDialog(s) }
                box.addView(tv)
            }
            return
        }
        if (selectedMetric == MetricType.WATER) {
            val dayStart = startOfDay(System.currentTimeMillis())
            val todayMl = mine.filter { it.measuredAt >= dayStart }.sumOf { it.value }
            val glasses = todayMl / glassMl
            val goal = settings?.waterGoalMl ?: 2000
            val glassesText = if (glasses == glasses.toLong().toDouble()) {
                glasses.toLong().toString()
            } else {
                String.format(Locale.getDefault(), "%.1f", glasses)
            }
            val goalGlasses = goal / glassMl
            val goalGlassesText = if (goalGlasses == goalGlasses.toLong().toDouble()) {
                goalGlasses.toLong().toString()
            } else {
                String.format(Locale.getDefault(), "%.1f", goalGlasses)
            }
            box.addView(text(
                "Bugün toplam: ${todayMl.toInt()} mL ($glassesText bardak) • Hedef: $goal mL ($goalGlassesText bardak)",
                14f, bold = true
            ))
        }
        if (mine.isEmpty()) {
            box.addView(text("Bu türde kayıt yok.", 13f))
        }
        mine.take(10).forEach { e ->
            val out = isOutOfRange(e)
            val line = "${formatDateTime(e.measuredAt)} — ${e.value} ${e.unit}" +
                if (out) "  (hedef/ref dışı)" else ""
            val tv = text(line, 14f, color = if (out) Color.RED else Color.BLACK)
            tv.setOnClickListener { showMetricEditDialog(e) }
            box.addView(tv)
        }
    }

    /** Ölçüm kaydını düzenler veya siler. */
    private fun showMetricEditDialog(entry: MetricEntry) {
        val valueInput = editText(entry.value.toString(),
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        val noteInput = editText("Not (isteğe bağlı)").apply { setText(entry.contextNote) }
        val container = formLayout(
            labeledField("Değer (${unitOf(entry.type)})", valueInput),
            labeledField("Not", noteInput)
        )
        AlertDialog.Builder(this)
            .setTitle("Ölçümü Düzenle")
            .setView(container)
            .setPositiveButton("Kaydet") { _, _ ->
                val v = valueInput.text.toString().replace(",", ".").toDoubleOrNull()
                if (v == null) { toast("Geçerli bir sayı gir"); return@setPositiveButton }
                val updated = entry.copy(value = v, contextNote = noteInput.text.toString().trim())
                lifecycleScope.launch(Dispatchers.IO) {
                    db.metricEntryDao().update(updated)
                    withContext(Dispatchers.Main) { toast("Güncellendi"); refresh() }
                }
            }
            .setNegativeButton("Sil") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    db.metricEntryDao().delete(entry)
                    withContext(Dispatchers.Main) { toast("Silindi"); refresh() }
                }
            }
            .setNeutralButton("Vazgeç", null)
            .show()
    }

    private fun remindersSection() {
        root.addView(sectionTitle("Ölçüm Hatırlatıcıları"))
        MeasurementReminderType.values().forEach { type ->
            val existing = reminders.firstOrNull { it.metricType == type }
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val switch = Switch(this).apply {
                text = when (type) {
                    MeasurementReminderType.GLUCOSE -> "Şeker"
                    MeasurementReminderType.BLOOD_PRESSURE -> "Tansiyon"
                    MeasurementReminderType.WATER -> "Su"
                    MeasurementReminderType.WEIGHT -> "Tartım"
                }
                isChecked = existing?.enabled == true
                setOnCheckedChangeListener { _, checked ->
                    saveReminder(type, checked, existing?.timeHhmm ?: "08:00", existing)
                }
            }
            row.addView(switch)
            val timeButton = button(existing?.timeHhmm ?: "08:00") {
                showTimeDialog(existing?.timeHhmm ?: "08:00") { picked ->
                    saveReminder(type, switch.isChecked, picked, existing)
                }
            }
            row.addView(timeButton)
            root.addView(row)
        }
    }

    private fun saveReminder(type: MeasurementReminderType, enabled: Boolean, timeHhmm: String, existing: MeasurementReminder?) {
        lifecycleScope.launch(Dispatchers.IO) {
            if (existing != null) {
                db.measurementReminderDao().update(
                    existing.copy(enabled = enabled, timeHhmm = timeHhmm, updatedAt = System.currentTimeMillis())
                )
            } else {
                db.measurementReminderDao().insert(
                    MeasurementReminder(metricType = type, timeHhmm = timeHhmm, enabled = enabled)
                )
            }
            AlarmScheduler.scheduleAll(this@MainActivity)
            withContext(Dispatchers.Main) { refresh() }
        }
    }

    private fun settingsSection() {
        root.addView(sectionTitle("Bildirim Ayarları"))
        val current = settings ?: AppSettings()

        val notifSwitch = Switch(this).apply {
            text = "Bildirimler açık"
            isChecked = current.notificationsEnabled
            setOnCheckedChangeListener { _, checked ->
                saveSettings(current.copy(notificationsEnabled = checked))
            }
        }
        root.addView(notifSwitch)

        val fsSwitch = Switch(this).apply {
            text = "Tam ekran bildirim"
            isChecked = current.fullScreenAlert
            setOnCheckedChangeListener { _, checked ->
                saveSettings(current.copy(fullScreenAlert = checked))
            }
        }
        root.addView(fsSwitch)

        val darkSwitch = Switch(this).apply {
            text = "Karanlık tema"
            isChecked = current.darkTheme
            setOnCheckedChangeListener { _, checked ->
                saveSettings(current.copy(darkTheme = checked))
                applyDarkTheme(checked)
            }
        }
        root.addView(darkSwitch)

        val largeTextSwitch = Switch(this).apply {
            text = "Büyük yazı (okunabilirlik)"
            isChecked = current.fontSizeLarge
            setOnCheckedChangeListener { _, checked ->
                saveSettings(current.copy(fontSizeLarge = checked))
                largeText = checked
                refresh()
            }
        }
        root.addView(largeTextSwitch)

        val snoozeInput = editText("Erteleme (dk)", InputType.TYPE_CLASS_NUMBER)
        snoozeInput.setText(current.snoozeMinutes.toString())
        root.addView(snoozeInput)
        root.addView(button("Erteleme süresini kaydet") {
            val v = snoozeInput.text.toString().toIntOrNull()
            if (v == null || v !in 1..240) toast("1-240 arası dakika gir") else saveSettings(current.copy(snoozeMinutes = v))
        })

        val waterInput = editText(
            "Günlük su hedefi (bardak)",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        val glasses = current.waterGoalMl / glassMl
        waterInput.setText(
            if (glasses == glasses.toLong().toDouble()) glasses.toLong().toString()
            else glasses.toString()
        )
        root.addView(waterInput)
        val waterPreview = text("", 13f, color = Color.GRAY)
        root.addView(waterPreview)
        waterInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val g = s?.toString()?.replace(",", ".")?.toDoubleOrNull()
                waterPreview.text = if (g != null && g > 0.0) {
                    val glassesText = if (g == g.toLong().toDouble()) {
                        g.toLong().toString()
                    } else {
                        String.format(Locale.getDefault(), "%.1f", g)
                    }
                    "$glassesText bardak = ${(g * glassMl).toInt()} mL"
                } else {
                    ""
                }
            }
        })
        val initGlasses = current.waterGoalMl / glassMl
        waterPreview.text = "${
            if (initGlasses == initGlasses.toLong().toDouble()) initGlasses.toLong().toString()
            else String.format(Locale.getDefault(), "%.1f", initGlasses)
        } bardak = ${current.waterGoalMl} mL"
        root.addView(button("Su hedefini kaydet") {
            val glasses = waterInput.text.toString().replace(",", ".").toDoubleOrNull()
            if (glasses == null || glasses <= 0.0) {
                toast("Geçerli bardak sayısı gir")
            } else {
                saveSettings(current.copy(waterGoalMl = (glasses * glassMl).toInt()))
            }
        })

        root.addView(text("Bildirim ses türü", 13f, color = Color.GRAY))
        val soundModeSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Sistem alarm sesi", "Özel ses seç")
            )
            setSelection(if (current.soundUri.isBlank()) 0 else 1)
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (position == 0) {
                        // Sistem alarm sesi: özel sesi temizle (sadece bir şey varsa)
                        if (current.soundUri.isNotBlank()) {
                            saveSettings(current.copy(soundUri = "", soundTitle = ""))
                        }
                    } else {
                        // Özel ses seç: kayıtlı ses yoksa seçiciyi aç
                        if (current.soundUri.isBlank()) {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                            }
                            ringtonePicker.launch(intent)
                        }
                    }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
        }
        root.addView(soundModeSpinner)

        val soundText = current.soundTitle.ifBlank { "Sistem alarm sesi" }
        root.addView(text("Bildirim/alarm sesi: $soundText", 14f))
        root.addView(button("Ses Seç") {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                if (current.soundUri.isNotBlank()) {
                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(current.soundUri))
                }
            }
            ringtonePicker.launch(intent)
        })
        root.addView(button("Sistem varsayılanına dön") {
            saveSettings(current.copy(soundUri = "", soundTitle = ""))
        })

        root.addView(text("Adım Sayacı Ayarları", 13f, color = Color.GRAY))
        val stepGoalInput = editText("Günlük adım hedefi", InputType.TYPE_CLASS_NUMBER)
        stepGoalInput.setText(current.stepGoal.toString())
        root.addView(stepGoalInput)
        root.addView(button("Adım hedefini kaydet") {
            val v = stepGoalInput.text.toString().toIntOrNull()
            if (v == null || v <= 0) { toast("Geçerli bir sayı gir") }
            else {
                saveSettings(current.copy(stepGoal = v))
                // Widget için adım hedefini SharedPreferences'e de senkronize et
                val prefs = getSharedPreferences("cvshealth_steps", Context.MODE_PRIVATE)
                prefs.edit().putInt("step_goal", v).apply()
                WidgetUpdater.updateAll(this@MainActivity)
                toast("Adım hedefi $v olarak ayarlandı")
            }
        })

        val stepNotifSwitch = Switch(this).apply {
            text = "Adım aşama bildirimi (%25 / %50 / %75 / %100)"
            isChecked = current.stepNotificationsEnabled
            setOnCheckedChangeListener { _, checked ->
                saveSettings(current.copy(stepNotificationsEnabled = checked))
            }
        }
        root.addView(stepNotifSwitch)
    }

    private fun currentWifiGateway(): String? {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val net = cm.activeNetwork ?: return null
        val caps = cm.getNetworkCapabilities(net) ?: return null
        if (!caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)) return null
        val lp = cm.getLinkProperties(net) ?: return null
        return lp.routes.firstOrNull { it.isDefaultRoute }?.gateway?.hostAddress
    }

    private fun startHomeWatch() {
        try {
            val intent = Intent(this, HomeWatchService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        } catch (_: Exception) {
        }
    }

    private fun ensureHomeWatch() {
        val p = getSharedPreferences("general_reminder", Context.MODE_PRIVATE)
        val hasHomeLeave = try {
            val arr = org.json.JSONArray(p.getString("list", "[]") ?: "[]")
            (0 until arr.length()).any { arr.optJSONObject(it)?.optString("trigger") == "HOME_LEAVE" }
        } catch (_: Exception) { false }
        if (hasHomeLeave && !(p.getString("home_gateway", null) ?: "").isBlank()) {
            startHomeWatch()
        }
    }

    /** Genel Hatırlatıcı: çoklu kayıt; ekleme formu + altta kayıtlı liste. */
    private fun generalReminderSection() {
        // ==================== ACIL DURUM BÖLÜMÜ ====================
        root.addView(sectionTitle(getString(R.string.emergency_title)))
        root.addView(text(getString(R.string.emergency_subtitle), 13f, color = Color.GRAY))

        // Acil kontaklar
        root.addView(text(getString(R.string.emergency_contacts_title), 15f, bold = true))
        val contactsBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(contactsBox)

        val contacts = loadEmergencyContacts()
        for (slot in 0 until 3) {
            val c = contacts.getOrNull(slot)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val label = text(
                if (c != null) "${c.name}" else getString(R.string.emergency_contact_empty),
                14f, bold = c != null
            ).apply {
                setTextColor(if (c != null) Color.BLACK else Color.GRAY)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            row.addView(label)
            val phoneText = if (c != null) c.phone else ""
            val phoneView = text(phoneText, 12f, color = Color.GRAY).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setPadding(dp(8), 0, dp(8), 0)
                setBackgroundColor(ContextCompat.getColor(this@MainActivity, android.R.color.darker_gray))
            }
            row.addView(phoneView)
            val pickButton = button(if (c == null) getString(R.string.emergency_contact_pick) else getString(R.string.emergency_contact_change)) {
                pendingContactSlot = slot
                if (ContextCompat.checkSelfPermission(this@MainActivity, android.Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(
                        this@MainActivity,
                        arrayOf(android.Manifest.permission.READ_CONTACTS),
                        REQ_CONTACTS
                    )
                } else {
                    openContactPicker()
                }
            }
            row.addView(pickButton)
            contactsBox.addView(row)
        }

        root.addView(text("", 8f)) // boşluk

        // Kırmızı acil durum butonu
        val emergencyButton = MaterialButton(this).apply {
            text = getString(R.string.emergency_button)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.RED)
            textSize = 18f
            setPadding(dp(24), dp(18), dp(24), dp(18))
            cornerRadius = dp(14)
            isAllCaps = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(16); bottomMargin = dp(8) }
            setOnClickListener { showEmergencyOptionsDialog() }
        }
        root.addView(emergencyButton)

        root.addView(text("", 8f)) // boşluk
        // ===========================================================

        root.addView(text("Metni yaz, zamanı seç (ya da evden ayrılma) ve kaydet. Kayıtlılar altta listelenir.", 13f, color = Color.GRAY))
        val prefs = getSharedPreferences("general_reminder", Context.MODE_PRIVATE)
        val textInput = editText("Hatırlatıcı metni")

        val triggerTypes = listOf("TIME", "HOME_LEAVE")
        val triggerSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Tarih ve saat", "Evden ayrıldığımda")
            )
        }
        val repeatTypes = listOf("ONE", "DAILY", "WEEKLY", "MONTHLY", "YEARLY")
        val repeatSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Tek seferlik", "Günlük", "Haftalık", "Aylık", "Yıllık")
            )
        }
        val dayChecks = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz").map { d ->
            CheckBox(this).apply {
                text = d; textSize = 12f; setPadding(0, 0, dp(6), 0)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        }
        val dayRow = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val r1 = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_HORIZONTAL
            }
            val r2 = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_HORIZONTAL
            }
            dayChecks.forEachIndexed { i, cb -> (if (i < 4) r1 else r2).addView(cb) }
            addView(r1); addView(r2)
            visibility = View.GONE
        }
        val timeField = editText("Tarih ve saat", InputType.TYPE_CLASS_DATETIME)
        var pickedMillis = 0L
        val fmt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        fun showPicked() {
            timeField.setText(if (pickedMillis > 0L) fmt.format(java.util.Date(pickedMillis)) else "")
        }
        timeField.keyListener = null
        timeField.isFocusable = false
        timeField.isFocusableInTouchMode = false
        timeField.isCursorVisible = false
        timeField.setOnClickListener {
            pickDateTime(if (pickedMillis > 0L) pickedMillis else System.currentTimeMillis()) {
                pickedMillis = it; showPicked()
            }
        }
        val timeHolder = labeledField("Tarih ve saat", timeField)
        fun updateVisibility() {
            val home = triggerTypes[triggerSpinner.selectedItemPosition] == "HOME_LEAVE"
            timeHolder.visibility = if (home) View.GONE else View.VISIBLE
            repeatSpinner.visibility = if (home) View.GONE else View.VISIBLE
            dayRow.visibility = if (!home && repeatSpinner.selectedItemPosition == 2) View.VISIBLE else View.GONE
        }
        triggerSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = updateVisibility()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        repeatSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = updateVisibility()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        updateVisibility()

        root.addView(labeledField("Hatırlatıcı metni", textInput))
        root.addView(text("Tetikleyici", 13f, color = Color.GRAY))
        root.addView(triggerSpinner)
        root.addView(timeHolder)
        root.addView(text("Tekrar", 13f, color = Color.GRAY))
        root.addView(repeatSpinner)
        root.addView(dayRow)

        root.addView(button("Hatırlatıcıyı Kaydet", primary = true) {
            val msg = textInput.text.toString().trim()
            if (msg.isBlank()) { toast("Hatırlatıcı metni gir"); return@button }
            val trigger = triggerTypes[triggerSpinner.selectedItemPosition]
            val repeat = repeatTypes[repeatSpinner.selectedItemPosition]
            val days = dayChecks.mapIndexedNotNull { i, cb -> if (cb.isChecked) (i + 1).toString() else null }.joinToString(",")
            if (trigger == "TIME") {
                if (repeat == "WEEKLY" && days.isEmpty()) { toast("Haftalık için en az bir gün seç"); return@button }
                if (pickedMillis <= System.currentTimeMillis()) { toast("Geçmiş bir zaman seçildi"); return@button }
            }
            var firstAt = pickedMillis
            if (trigger == "HOME_LEAVE") {
                val gw = currentWifiGateway()
                val saved = prefs.getString("home_gateway", null)
                if (gw != null) prefs.edit().putString("home_gateway", gw).apply()
                else if (saved.isNullOrBlank()) { toast("İlk kurulum için Ev WiFi'sine bağlıyken kaydet"); return@button }
                firstAt = 0L
            } else if (repeat != "ONE") {
                firstAt = AlarmScheduler.nextGeneralOccurrence(
                    System.currentTimeMillis(), repeat, days, pickedMillis
                ) ?: pickedMillis
            }
            val id = prefs.getInt("nextId", 1)
            val arr = readReminderList(prefs)
            arr.put(org.json.JSONObject().apply {
                put("id", id)
                put("text", msg)
                put("trigger", trigger)
                put("repeat", repeat)
                put("days", days)
                put("at", firstAt)
            })
            prefs.edit().putInt("nextId", id + 1).putString("list", arr.toString()).apply()
            if (trigger == "TIME") {
                AlarmScheduler.scheduleGeneralReminder(this, firstAt, msg, id)
                toast("Hatırlatıcı kaydedildi: ${fmt.format(java.util.Date(firstAt))}")
            } else {
                startHomeWatch()
                toast("Evden ayrılınca hatırlatılacak")
            }
            showTab(3)
        })

        root.addView(sectionTitle("Kayıtlı Hatırlatıcılar"))
        val arr = readReminderList(prefs)
        if (arr.length() == 0) {
            root.addView(text("Henüz hatırlatıcı yok.", 13f))
        }
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optInt("id")
            val msg = o.optString("text")
            val trigger = o.optString("trigger", "TIME")
            val repeat = o.optString("repeat", "ONE")
            val at = o.optLong("at")
            val info = if (trigger == "HOME_LEAVE") "Evden ayrılınca" else {
                val rep = when (repeat) {
                    "DAILY" -> " • her gün"; "WEEKLY" -> " • haftalık"; "MONTHLY" -> " • aylık"
                    "YEARLY" -> " • yıllık"; else -> ""
                }
                (if (at > 0) fmt.format(java.util.Date(at)) else "") + rep
            }
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            row.addView(text("$msg\n$info", 14f).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { editReminder(i) }
            })
            row.addView(textButton("Sil") {
                val copy = org.json.JSONArray()
                for (j in 0 until arr.length()) if (j != i) copy.put(arr.get(j))
                prefs.edit().putString("list", copy.toString()).apply()
                AlarmScheduler.cancelGeneralReminder(this, id)
                toast("Hatırlatıcı silindi")
                showTab(3)
            })
            root.addView(row)
        }
        root.addView(sectionTitle("Yedekleme"))
        root.addView(text("Veritabanınızı yedekleyebilir veya eski bir yedekten geri yükleyebilirsiniz.", 13f, color = Color.GRAY))
        val brRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        brRow.addView(button("Yedekle") { backupLauncher.launch("application/octet-stream") })
        brRow.addView(button("Geri Yükle") { restoreLauncher.launch(arrayOf("*/*")) })
        root.addView(brRow)

        root.addView(sectionTitle("Adım Sayacı"))
        root.addView(text("Yerel adım sayacı sensörü ile günlük adımınızı takip eder. Google Fit hesabına ihtiyaç yok.", 13f, color = Color.GRAY))
        val stepRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        stepRow.addView(text("0", 32f, bold = true).apply { stepCountView = this })
        stepRow.addView(text(" / 8000", 18f).apply { stepGoalView = this })
        root.addView(stepRow)
        root.addView(text("İlerleme: %0", 16f).apply { stepPercentView = this })

        // Adım hedefi hızlı ayarı (Bildirim Ayarları'ndakiyle aynı, burada hızlı erişim için)
        val stepGoalInput = editText("Günlük adım hedefi", InputType.TYPE_CLASS_NUMBER)
        stepGoalInput.setText((settings?.stepGoal ?: 8000).toString())
        root.addView(stepGoalInput)
        root.addView(button("Adım Hedefini Kaydet") {
            val v = stepGoalInput.text.toString().toIntOrNull()
            if (v == null || v <= 0) { toast("Geçerli bir sayı gir") }
            else {
                saveSettings(settings?.copy(stepGoal = v) ?: AppSettings().copy(stepGoal = v))
                stepGoalView.text = "Günlük hedef: $v"
                toast("Adım hedefi $v olarak ayarlandı")
            }
        })
    }

    /** Kayıtlı genel hatırlatıcıyı düzenler: satıra tıklanıldığında açılır. */
    private fun editReminder(index: Int) {
        val prefs = getSharedPreferences("general_reminder", Context.MODE_PRIVATE)
        val arr = readReminderList(prefs)
        val o = arr.optJSONObject(index) ?: return
        val id = o.optInt("id")
        val existingText = o.optString("text")
        val existingTrigger = o.optString("trigger", "TIME")
        val existingRepeat = o.optString("repeat", "ONE")
        val existingDays = o.optString("days", "")
        var pickedMillis = o.optLong("at")

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }

        val textInput = editText("Hatırlatıcı metni").apply { setText(existingText) }
        container.addView(labeledField("Hatırlatıcı metni", textInput))

        container.addView(text("Tetikleyici", 13f, color = Color.GRAY))

        val triggerTypes = listOf("TIME", "HOME_LEAVE")
        val triggerSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Tarih ve saat", "Evden ayrıldığımda")
            )
            setSelection(if (existingTrigger == "HOME_LEAVE") 1 else 0)
        }
        container.addView(triggerSpinner)

        val timeField = editText("Tarih ve saat", InputType.TYPE_CLASS_DATETIME)
        val fmt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        fun showPicked() {
            timeField.setText(if (pickedMillis > 0L) fmt.format(java.util.Date(pickedMillis)) else "")
        }
        timeField.keyListener = null
        timeField.isFocusable = false
        timeField.isFocusableInTouchMode = false
        timeField.isCursorVisible = false
        timeField.setOnClickListener {
            pickDateTime(if (pickedMillis > 0L) pickedMillis else System.currentTimeMillis()) {
                pickedMillis = it; showPicked()
            }
        }
        showPicked()
        val timeHolder = labeledField("Tarih ve saat", timeField)
        container.addView(timeHolder)

        container.addView(text("Tekrar", 13f, color = Color.GRAY))

        val repeatTypes = listOf("ONE", "DAILY", "WEEKLY", "MONTHLY", "YEARLY")
        val repeatSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Tek seferlik", "Günlük", "Haftalık", "Aylık", "Yıllık")
            )
            setSelection(repeatTypes.indexOf(existingRepeat).coerceAtLeast(0))
        }
        container.addView(repeatSpinner)

        val dayChecks = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz").mapIndexed { i, d ->
            CheckBox(this).apply {
                text = d; textSize = 12f; setPadding(0, 0, dp(6), 0)
                isChecked = existingDays.split(",").contains((i + 1).toString())
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        }
        val dayRow = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val r1 = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_HORIZONTAL }
            val r2 = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_HORIZONTAL }
            dayChecks.forEachIndexed { i, cb -> (if (i < 4) r1 else r2).addView(cb) }
            addView(r1); addView(r2)
        }
        container.addView(dayRow)

        fun updateVisibility() {
            val home = triggerTypes[triggerSpinner.selectedItemPosition] == "HOME_LEAVE"
            timeHolder.visibility = if (home) View.GONE else View.VISIBLE
            repeatSpinner.visibility = if (home) View.GONE else View.VISIBLE
            dayRow.visibility = if (!home && repeatSpinner.selectedItemPosition == 2) View.VISIBLE else View.GONE
        }
        triggerSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = updateVisibility()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        repeatSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = updateVisibility()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        updateVisibility()

        val scroll = ScrollView(this).apply { addView(container) }
        AlertDialog.Builder(this)
            .setTitle("Hatırlatıcıyı Düzenle")
            .setView(scroll)
            .setPositiveButton("Kaydet") { _, _ ->
                val newMsg = textInput.text.toString().trim()
                if (newMsg.isBlank()) { toast("Hatırlatıcı metni gir"); return@setPositiveButton }
                val newTrigger = triggerTypes[triggerSpinner.selectedItemPosition]
                val newRepeat = repeatTypes[repeatSpinner.selectedItemPosition]
                val newDays = dayChecks.mapIndexedNotNull { i, cb -> if (cb.isChecked) (i + 1).toString() else null }.joinToString(",")
                if (newTrigger == "TIME") {
                    if (newRepeat == "WEEKLY" && newDays.isEmpty()) { toast("Haftalık için en az bir gün seç"); return@setPositiveButton }
                    if (pickedMillis <= System.currentTimeMillis()) { toast("Geçmiş bir zaman seçildi"); return@setPositiveButton }
                }
                var newAt = pickedMillis
                if (newTrigger == "HOME_LEAVE") {
                    val gw = currentWifiGateway()
                    val saved = prefs.getString("home_gateway", null)
                    if (gw != null) prefs.edit().putString("home_gateway", gw).apply()
                    else if (saved.isNullOrBlank()) { toast("İlk kurulum için Ev WiFi'sine bağlıyken kaydet"); return@setPositiveButton }
                    newAt = 0L
                } else if (newRepeat != "ONE") {
                    newAt = AlarmScheduler.nextGeneralOccurrence(
                        System.currentTimeMillis(), newRepeat, newDays, pickedMillis
                    ) ?: pickedMillis
                }
                AlarmScheduler.cancelGeneralReminder(this@MainActivity, id)
                val updated = arr.getJSONObject(index)
                updated.put("text", newMsg)
                updated.put("trigger", newTrigger)
                updated.put("repeat", newRepeat)
                updated.put("days", newDays)
                updated.put("at", newAt)
                prefs.edit().putString("list", arr.toString()).apply()
                if (newTrigger == "TIME") {
                    AlarmScheduler.scheduleGeneralReminder(this@MainActivity, newAt, newMsg, id)
                    toast("Hatırlatıcı güncellendi: ${fmt.format(java.util.Date(newAt))}")
                } else {
                    startHomeWatch()
                    toast("Evden ayrılınca hatırlatılacak")
                }
                showTab(3)
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    /** Kayıtlı genel hatırlatıcı listesi (JSON dizi). */
    private fun readReminderList(prefs: android.content.SharedPreferences): org.json.JSONArray {
        // Eski tek-kayıtlı formattan geçiş: "list" yoksa eski alanlardan bir kez oluştur
        if (prefs.getString("list", null) == null && (prefs.getString("text", "") ?: "").isNotBlank()) {
            val legacy = org.json.JSONArray().apply {
                put(org.json.JSONObject().apply {
                    put("id", 1)
                    put("text", prefs.getString("text", ""))
                    put("trigger", prefs.getString("trigger", "TIME"))
                    put("repeat", prefs.getString("repeat", "ONE"))
                    put("days", prefs.getString("days", ""))
                    put("at", prefs.getLong("at", 0L))
                })
            }
            prefs.edit().putString("list", legacy.toString()).putInt("nextId", 2).apply()
        }
        return try {
            org.json.JSONArray(prefs.getString("list", "[]") ?: "[]")
        } catch (_: Exception) {
            org.json.JSONArray()
        }
    }

    /** Ajanda görünümlü takvim (MaterialDatePicker) + saat seçimi; epoch ms döndürür. */
    private fun pickDateTime(initial: Long, onPicked: (Long) -> Unit) {
        val picker = com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
            .setSelection(initial)
            .setTitleText("Tarih seç")
            .build()
        picker.addOnPositiveButtonClickListener { dateMillis ->
            // MaterialDatePicker UTC gün başı döndürür; yerel güne çevir
            val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = dateMillis
            }
            val hhmm = SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(java.util.Date(if (initial > System.currentTimeMillis()) initial else System.currentTimeMillis()))
            pickTime(hhmm) { picked ->
                val parts = picked.split(":")
                val local = Calendar.getInstance().apply {
                    clear()
                    set(
                        utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH),
                        parts[0].toInt(), parts[1].toInt()
                    )
                }
                onPicked(local.timeInMillis)
            }
        }
        picker.show(supportFragmentManager, "genel_hatirlatma_tarih")
    }

    private fun reportsSection() {
        root.addView(sectionTitle("Raporlar"))
        root.addView(text("Raporu seçilen biçimde (PDF/Excel) ve dönemde oluşturup paylaşabilirsiniz.", 13f, color = Color.GRAY))
        root.addView(button("Rapor Oluştur", primary = true) {
            showReportDialog()
        })
    }

    private fun showReportDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }

        container.addView(text("Biçim", 13f, color = Color.GRAY))
        val formatSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("PDF", "Excel")
            )
        }
        container.addView(formatSpinner)

        container.addView(text("Dönem", 13f, color = Color.GRAY))
        val periodSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Haftalık (son 7 gün)", "Aylık (son 30 gün)", "Yıllık (son 365 gün)", "Özel aralık")
            )
        }
        container.addView(periodSpinner)

        val fromField = editText("Başlangıç (gg.aa.yyyy)")
        val toField = editText("Bitiş (gg.aa.yyyy)")
        fromField.keyListener = null; fromField.isFocusable = false; fromField.isFocusableInTouchMode = false
        toField.keyListener = null; toField.isFocusable = false; toField.isFocusableInTouchMode = false
        val df = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        fun pickDate(field: EditText) {
            val picker = com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
                .setTitleText("Tarih seç").build()
            picker.addOnPositiveButtonClickListener { dateMillis ->
                field.setText(df.format(java.util.Date(dateMillis)))
            }
            picker.show(supportFragmentManager, "rapor_tarih")
        }
        fromField.setOnClickListener { pickDate(fromField) }
        toField.setOnClickListener { pickDate(toField) }
        val fromHolder = labeledField("Başlangıç tarihi", fromField)
        val toHolder = labeledField("Bitiş tarihi", toField)
        fromHolder.visibility = View.GONE
        toHolder.visibility = View.GONE
        container.addView(fromHolder)
        container.addView(toHolder)

        periodSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val custom = position == 3
                fromHolder.visibility = if (custom) View.VISIBLE else View.GONE
                toHolder.visibility = if (custom) View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        val scroll = ScrollView(this).apply { addView(container) }
        AlertDialog.Builder(this)
            .setTitle("Rapor Oluştur")
            .setView(scroll)
            .setPositiveButton("Oluştur ve Paylaş") { _, _ ->
                val pdf = formatSpinner.selectedItemPosition == 0
                val period = periodSpinner.selectedItemPosition
                val now = System.currentTimeMillis()
                val todayStart = startOfDay(now)
                val toDay = endOfToday()
                val from = when (period) {
                    0 -> todayStart - 6 * 86_400_000L      // son 7 gün (bugün dahil)
                    1 -> todayStart - 29 * 86_400_000L     // son 30 gün (bugün dahil)
                    2 -> todayStart - 364 * 86_400_000L    // son 365 gün (bugün dahil)
                    else -> {
                        val f = parseDate(fromField.text.toString())
                        val t = parseDate(toField.text.toString())
                        if (f == null || t == null) {
                            toast("İki tarihi de girin")
                            return@setPositiveButton
                        }
                        f
                    }
                }
                val to = if (period == 3) endOfDay(parseDate(toField.text.toString()) ?: toDay) else toDay
                shareReportRange(pdf, from, to)
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun parseDate(s: String): Long? {
        try {
            return dfForReport.parse(s)?.time
        } catch (_: Exception) {
            return null
        }
    }

    private val dfForReport = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    private fun shareReportRange(pdf: Boolean, from: Long, to: Long) {
        lifecycleScope.launch(Dispatchers.IO) {
            val toDay = endOfDay(to)
            val report = ReportGenerator.collect(db, from, toDay)
            val file = if (pdf) ReportGenerator.writePdf(this@MainActivity, report)
            else ReportGenerator.writeExcel(this@MainActivity, report)
            val uri = FileProvider.getUriForFile(
                this@MainActivity, "${packageName}.fileprovider", file
            )
            val mime = if (pdf) "application/pdf" else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            withContext(Dispatchers.Main) {
                startActivity(Intent.createChooser(intent, "Raporu paylaş"))
            }
        }
    }

    private fun endOfDay(millis: Long): Long {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        c.set(Calendar.HOUR_OF_DAY, 23); c.set(Calendar.MINUTE, 59)
        c.set(Calendar.SECOND, 59); c.set(Calendar.MILLISECOND, 999)
        return c.timeInMillis
    }

    /** Veritabanını seçilen konuma kopyalar (yedek). */
    private fun backupDatabaseTo(uri: Uri) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val dbFile = getDatabasePath("cvshealth.db")
                if (!dbFile.exists()) {
                    withContext(Dispatchers.Main) { toast("Veritabanı dosyası bulunamadı") }
                    return@launch
                }
                val out = contentResolver.openOutputStream(uri) ?: return@launch
                out.use { output ->
                    dbFile.inputStream().use { input -> input.copyTo(output) }
                }
                withContext(Dispatchers.Main) { toast("Yedekleme kaydedildi") }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { toast("Yedekleme hatası: ${e.message ?: "bilinmiyor"}") }
            }
        }
    }

    /** Seçilen dosyadan veritabanını geri yükler. */
    private fun restoreDatabaseFrom(uri: Uri) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val dbFile = getDatabasePath("cvshealth.db")
                val tempFile = File(cacheDir, "cvshealth_restore.db")
                val inStream = contentResolver.openInputStream(uri) ?: return@launch
                inStream.use { input ->
                    tempFile.outputStream().use { output -> input.copyTo(output) }
                }
                CvSHealthDatabase.closeAndReset()
                dbFile.delete()
                tempFile.copyTo(dbFile, overwrite = true)
                CvSHealthDatabase.getInstance(this@MainActivity)
                withContext(Dispatchers.Main) { toast("Geri yükleme tamamlandı"); refresh() }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { toast("Geri yükleme hatası: ${e.message ?: "bilinmiyor"}") }
            }
        }
    }

    private fun shareReport(pdf: Boolean, days: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            val to = endOfToday()
            val from = startOfDay(System.currentTimeMillis()) - (days - 1) * 86_400_000L
            val report = ReportGenerator.collect(db, from, to)
            val file = if (pdf) ReportGenerator.writePdf(this@MainActivity, report)
            else ReportGenerator.writeExcel(this@MainActivity, report)
            val uri = FileProvider.getUriForFile(
                this@MainActivity, "${packageName}.fileprovider", file
            )
            val mime = if (pdf) "application/pdf"
            else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            withContext(Dispatchers.Main) {
                startActivity(Intent.createChooser(intent, "Raporu paylaş"))
            }
        }
    }

    // ------------------------------------------------------------------
    // Diyaloglar
    // ------------------------------------------------------------------

    /**
     * İlaç kayıt/düzenleme ekranı. Yeni kayıtta ad, doz, stok bilgileri ve ilk alım saati;
     * mevcut kayıtta aynı alanlar + kayıtlı saatler (silme) + yeni saat ekleme + ilacı silme.
     */
    private fun showMedicationEditor(existing: Medication?) {
        val isNew = existing == null
        var theDialog: AlertDialog? = null
        fun fmtNum(v: Double): String =
            if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
        fun parseNum(s: String): Double = s.replace(",", ".").toDoubleOrNull() ?: 0.0
        val timeRegex = Regex("""^([01]\d|2[0-3]):[0-5]\d$""")

        val name = editText("İlaç adı")
        existing?.let { name.setText(it.name) }
        val dose = editText(
            "Doz (örn. 1)",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        existing?.let { if (it.dose.isNotBlank()) dose.setText(it.dose) }
        val form = editText("Form (örn. tablet, kapsül, şurup)")
        existing?.let { if (it.form.isNotBlank()) form.setText(it.form) }
        val unit = editText("Birim (örn. mg, tablet, mL)")
        existing?.let { if (it.unit.isNotBlank()) unit.setText(it.unit) }
        val minStock = editText(
            "En az stok (isteğe bağlı)",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        existing?.let { minStock.setText(fmtNum(it.minStock)) }
        val stock = editText(
            if (isNew) "Başlangıç stoğu (isteğe bağlı)" else "Güncel stok",
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        )
        existing?.let { stock.setText(fmtNum(it.currentStock)) }
        // Saat alanı: dokununca seçim diyaloğu açılır (elle yazı yerine).
        // Odaklanamaz alan kalıbı: ilk dokunuş doğrudan tıklama olarak işlenir.
        fun bindTimeField(field: EditText, initial: String) {
            field.setText(initial)
            field.keyListener = null
            field.isFocusable = false
            field.isFocusableInTouchMode = false
            field.isCursorVisible = false
            field.setOnClickListener {
                pickTime(field.text.toString()) { field.setText(it) }
            }
        }
        val timeInput = editText("Saat (HH:mm)", InputType.TYPE_CLASS_DATETIME)
        bindTimeField(timeInput, "08:00")
        val timeInput2 = editText("2. doz saati (isteğe bağlı)", InputType.TYPE_CLASS_DATETIME)
        bindTimeField(timeInput2, "")

        // Tekrar türü: her gün / haftalık (gün seçimi) / X günde bir
        val repeatTypes = listOf(RepeatType.DAILY, RepeatType.WEEKLY, RepeatType.INTERVAL)
        val repeatSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Her gün", "Haftalık (gün seç)", "X günde bir")
            )
        }
        val dayChecks = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz").map { d ->
            CheckBox(this).apply { text = d; textSize = 12f; setPadding(0, 0, dp(6), 0) }
        }
        // 7 gün tek satıra sığmıyor (Paz taşıyordu): 4 + 3 olarak iki satır
        val dayRow = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val row1 = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_HORIZONTAL
            }
            val row2 = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_HORIZONTAL
            }
            // Eşit ağırlık: kutular satıra simetrik yayılır (4 + 3, ikinci satır ortalanır)
            dayChecks.forEachIndexed { i, cb ->
                (if (i < 4) row1 else row2).addView(
                    cb,
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                )
            }
            addView(row1)
            addView(row2)
            visibility = View.GONE
        }
        val intervalInput = editText("", InputType.TYPE_CLASS_NUMBER)
        val intervalHolder = labeledField("Kaç günde bir", intervalInput).apply { visibility = View.GONE }
        repeatSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                dayRow.visibility = if (position == 1) View.VISIBLE else View.GONE
                intervalHolder.visibility = if (position == 2) View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        val repeatLabel = text("Tekrar", 13f, color = Color.GRAY)

        // Seçilen tekrar ayarını okur; haftalıkta gün seçilmemişse kayda izin vermez
        fun readRepeat(): Triple<RepeatType, String, Int>? {
            val rt = repeatTypes[repeatSpinner.selectedItemPosition]
            val days = dayChecks.mapIndexedNotNull { i, cb ->
                if (cb.isChecked) (i + 1).toString() else null
            }.joinToString(",")
            if (rt == RepeatType.WEEKLY && days.isEmpty()) {
                toast("Haftalık için en az bir gün seç")
                return null
            }
            val interval = intervalInput.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: 1
            return Triple(rt, days, interval)
        }

        val container = if (isNew) {
            formLayout(
                labeledField("İlaç adı", name),
                labeledField("Doz (örn. 1)", dose),
                labeledField("Form (örn. tablet, kapsül)", form),
                labeledField("Birim (örn. mg, tablet)", unit),
                labeledField("En az stok (isteğe bağlı)", minStock),
                labeledField("Başlangıç stoğu (isteğe bağlı)", stock),
                labeledField("İlk doz saati (HH:mm)", timeInput),
                labeledField("2. doz saati (isteğe bağlı)", timeInput2),
                repeatLabel, repeatSpinner, dayRow, intervalHolder
            )
        } else {
            formLayout(
                labeledField("İlaç adı", name),
                labeledField("Doz (örn. 1)", dose),
                labeledField("Form (örn. tablet, kapsül)", form),
                labeledField("Birim (örn. mg, tablet)", unit),
                labeledField("En az stok (isteğe bağlı)", minStock),
                labeledField("Güncel stok", stock),
                repeatLabel, repeatSpinner, dayRow, intervalHolder
            )
        }
        if (isNew) {
            // Saat alanı zaten formda; ayrıca başlık gerekmiyor
        } else {
            container.addView(text("Kayıtlı dozlar", 16f, bold = true))
            val scheduleBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            container.addView(scheduleBox)
            fun renderSchedules(list: List<Schedule>) {
                scheduleBox.removeAllViews()
                if (list.isEmpty()) scheduleBox.addView(text("Kayıtlı doz yok.", 13f))
                list.forEach { sch ->
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    // Satıra dokununca saat düzenlenir (✎), yanındaki Sil kaldırır
                    row.addView(text("${sch.timeHhmm} — doz ${fmtNum(sch.doseAmount)}  ✎", 14f).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        setOnClickListener {
                            pickTime(sch.timeHhmm) { picked ->
                                lifecycleScope.launch(Dispatchers.IO) {
                                    db.scheduleDao().update(sch.copy(timeHhmm = picked))
                                    AlarmScheduler.scheduleAll(this@MainActivity)
                                    val all = db.scheduleDao().observeByMedication(existing.id).first()
                                    withContext(Dispatchers.Main) {
                                        renderSchedules(all)
                                        toast("Doz saati güncellendi: $picked")
                                    }
                                }
                            }
                        }
                    })
                    row.addView(textButton("Sil") {
                        lifecycleScope.launch(Dispatchers.IO) {
                            db.scheduleDao().delete(sch)
                            AlarmScheduler.scheduleAll(this@MainActivity)
                            val remaining = db.scheduleDao().observeByMedication(existing.id).first()
                            withContext(Dispatchers.Main) {
                                renderSchedules(remaining)
                                toast("Doz silindi")
                            }
                        }
                    })
                    scheduleBox.addView(row)
                }
            }
            renderSchedules(schedulesByMed[existing.id].orEmpty())
            container.addView(text("Yeni doz ekle", 14f, bold = true))
            container.addView(button("Doz Ekle") {
                val repeat = readRepeat() ?: return@button
                // Önce saat seçilir; seçim onaylanmadan hiçbir şey kaydedilmez
                pickTime(timeInput.text.toString()) { picked ->
                    // Her doz: ilacın doz miktarı kadar stoktan düşer
                    val doseForSchedule = parseNum(dose.text.toString()).let { if (it > 0.0) it else 1.0 }
                    lifecycleScope.launch(Dispatchers.IO) {
                        db.scheduleDao().insert(
                            Schedule(
                                medicationId = existing.id,
                                doseAmount = doseForSchedule,
                                timeHhmm = picked,
                                repeatType = repeat.first,
                                daysOfWeek = repeat.second,
                                intervalDays = repeat.third,
                                startDate = startOfDay(System.currentTimeMillis())
                            )
                        )
                        AlarmScheduler.scheduleAll(this@MainActivity)
                        val all = db.scheduleDao().observeByMedication(existing.id).first()
                        withContext(Dispatchers.Main) {
                            renderSchedules(all)
                            toast("Doz eklendi: $picked")
                        }
                    }
                }
            })
        }

        val scroll = android.widget.ScrollView(this).apply { addView(container) }
        val builder = AlertDialog.Builder(this)
            .setTitle(if (isNew) "İlaç Kaydı" else "İlacı Düzenle")
            .setView(scroll)
            .setPositiveButton("Kaydet") { _, _ ->
                val medName = name.text.toString().trim()
                if (medName.isBlank()) { toast("İlaç adı gerekli"); return@setPositiveButton }
                val hhmm = timeInput.text.toString().trim()
                if (isNew && !timeRegex.matches(hhmm)) { toast("Saat HH:mm biçiminde olmalı"); return@setPositiveButton }
                val hhmm2 = timeInput2.text.toString().trim()
                if (hhmm2.isNotEmpty()) {
                    if (!timeRegex.matches(hhmm2)) { toast("2. doz saati HH:mm biçiminde olmalı"); return@setPositiveButton }
                    if (hhmm2 == hhmm) { toast("2. doz 1. dozla aynı saatte olamaz"); return@setPositiveButton }
                }
                val now = System.currentTimeMillis()
                val newMin = parseNum(minStock.text.toString())
                val newStock = parseNum(stock.text.toString())
                val doseText = dose.text.toString().trim()
                val repeat = readRepeat() ?: return@setPositiveButton
                lifecycleScope.launch(Dispatchers.IO) {
                    if (isNew) {
                        val formText = form.text.toString().trim()
                        val unitText = unit.text.toString().trim()
                        val med = Medication(
                            name = medName, dose = doseText, form = formText, unit = unitText,
                            startDate = startOfDay(now),
                            minStock = newMin, currentStock = newStock,
                            createdAt = now, updatedAt = now
                        )
                        val id = db.medicationDao().insert(med)
                        if (newStock != 0.0) {
                            db.stockMoveDao().insert(
                                StockMove(medicationId = id, changeAmount = newStock, reason = StockMoveReason.OPENING, createdAt = now)
                            )
                        }
                        val doseVal = parseNum(doseText).let { if (it > 0.0) it else 1.0 }
                        db.scheduleDao().insert(
                            Schedule(
                                medicationId = id,
                                doseAmount = doseVal,
                                timeHhmm = hhmm,
                                repeatType = repeat.first,
                                daysOfWeek = repeat.second,
                                intervalDays = repeat.third,
                                startDate = startOfDay(now)
                            )
                        )
                        // 2. doz girildiyse aynı tekrar ayarıyla ikinci program
                        if (hhmm2.isNotEmpty()) {
                            db.scheduleDao().insert(
                                Schedule(
                                    medicationId = id,
                                    doseAmount = doseVal,
                                    timeHhmm = hhmm2,
                                    repeatType = repeat.first,
                                    daysOfWeek = repeat.second,
                                    intervalDays = repeat.third,
                                    startDate = startOfDay(now)
                                )
                            )
                        }
                    } else {
                        val delta = newStock - existing.currentStock
                        val formText = form.text.toString().trim()
                        val unitText = unit.text.toString().trim()
                        db.medicationDao().update(
                            existing.copy(
                                name = medName, dose = doseText, form = formText, unit = unitText,
                                minStock = newMin, maxStock = existing.maxStock, currentStock = newStock,
                                updatedAt = now
                            )
                        )
                        if (delta != 0.0) {
                            db.stockMoveDao().insert(
                                StockMove(medicationId = existing.id, changeAmount = delta, reason = StockMoveReason.ADJUSTMENT, createdAt = now)
                            )
                        }
                    }
                    AlarmScheduler.scheduleAll(this@MainActivity)
                    withContext(Dispatchers.Main) { toast("Kaydedildi"); refresh() }
                }
            }
            .setNegativeButton("Vazgeç", null)
        if (!isNew) {
            builder.setNeutralButton("İlacı Sil") { _, _ ->
                AlertDialog.Builder(this)
                    .setTitle(existing.name)
                    .setMessage("Bu ilaç ve saatleri silinsin mi?")
                    .setPositiveButton("Sil") { _, _ ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            db.medicationDao().delete(existing)
                            AlarmScheduler.scheduleAll(this@MainActivity)
                            withContext(Dispatchers.Main) { toast("İlaç silindi"); refresh() }
                        }
                    }
                    .setNegativeButton("Vazgeç", null)
                    .show()
            }
        }
        theDialog = builder.show()
    }

    /** HH:mm için seçim diyaloğu; girilen değeri başlangıç olarak gösterir. */
    private fun pickTime(initial: String, onPicked: (String) -> Unit) {
        val parts = initial.trim().split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        android.app.TimePickerDialog(this, { _, hh, mm ->
            onPicked(String.format(Locale.getDefault(), "%02d:%02d", hh, mm))
        }, h, m, true).show()
    }

    private fun showTimeDialog(current: String, onPick: (String) -> Unit) {
        val input = editText("Saat (HH:mm)", InputType.TYPE_CLASS_DATETIME)
        input.setText(current)
        AlertDialog.Builder(this)
            .setTitle("Hatırlatma saati")
            .setView(formLayout(input))
            .setPositiveButton("Kaydet") { _, _ ->
                val v = input.text.toString().trim()
                if (Regex("""^([01]\d|2[0-3]):[0-5]\d$""").matches(v)) onPick(v) else toast("HH:mm biçimi gerekli")
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    // ------------------------------------------------------------------
    // Yardımcılar
    // ------------------------------------------------------------------

    private fun saveSettings(updated: AppSettings) {
        lifecycleScope.launch(Dispatchers.IO) {
            val toSave = updated.copy(updatedAt = System.currentTimeMillis())
            db.settingsDao().save(toSave)
            NotificationHelper.refreshChannels(this@MainActivity, toSave)
            withContext(Dispatchers.Main) {
                settings = toSave
                toast("Ayar kaydedildi")
                refresh()
            }
        }
    }

    /** Bugünkü adım sayısını gün sonu bildirimi için kalıcı tutar. */
    private fun saveStepCount() {
        try {
            val prefs = getSharedPreferences("cvshealth_steps", Context.MODE_PRIVATE)
            prefs.edit()
                .putLong("steps_date", startOfDay(System.currentTimeMillis()))
                .putInt("steps_current", stepCountToday.toInt())
                .apply()
            // Adım sayacı widget'ını güncelle
            updateStepCounterWidget()
        } catch (_: Exception) {
        }
    }

    /** Adım sayacı widget'ını yeniden tetikler (onUpdate üzerinden veriyi tazeler). */
    private fun updateStepCounterWidget() {
        try {
            val manager = AppWidgetManager.getInstance(this)
            val component = ComponentName(this, StepCounterWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val intent = Intent(this, StepCounterWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                sendBroadcast(intent)
            }
        } catch (_: Exception) {
        }
    }

    private fun applyDarkTheme(enabled: Boolean) {
        val mode = if (enabled) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        if (AppCompatDelegate.getDefaultNightMode() != mode) {
            AppCompatDelegate.setDefaultNightMode(mode)
            recreate()
        }
    }

    private fun isOutOfRange(entry: MetricEntry): Boolean {
        if (entry.type == MetricType.WEIGHT) {
            val t = targets[entry.type] ?: return false
            return entry.value < t.lowTarget || entry.value > t.highTarget
        }
        val ref = references[entry.type]
        val tgt = targets[entry.type]
        val outRef = ref != null && (entry.value < ref.lowValue || entry.value > ref.highValue)
        val outTgt = tgt != null && (entry.value < tgt.lowTarget || entry.value > tgt.highTarget)
        return outRef || outTgt
    }

    private fun statusLabelColor(log: IntakeLog): Pair<String, Int> {
        val now = System.currentTimeMillis()
        return when (log.status) {
            IntakeStatus.TAKEN -> "Alındı" to Color.rgb(0x2E, 0x7D, 0x32)
            IntakeStatus.SNOOZED -> "Ertelendi" to Color.rgb(0xEF, 0x6C, 0x00)
            IntakeStatus.SKIPPED -> "Atlandı" to Color.GRAY
            IntakeStatus.MISSED ->
                // Alarm yeni çaldıysa "Bekliyor"; 30 dk sonra hâlâ işlem yoksa "Kaçırıldı"
                if (log.plannedAt < now - 30 * 60_000L) "Kaçırıldı" to Color.RED
                else "Bekliyor" to Color.BLACK
        }
    }

    private fun metricFromExtra(name: String?): MetricType? {
        if (name.isNullOrBlank()) return null
        if (name == MeasurementReminderType.BLOOD_PRESSURE.name) return MetricType.SYSTOLIC
        return try {
            MetricType.valueOf(name)
        } catch (_: Exception) {
            null
        }
    }

    private fun metricLabel(type: MetricType): String = when (type) {
        MetricType.GLUCOSE -> "Şeker"
        MetricType.SYSTOLIC -> "B.Tansiyon (Sistolik)"
        MetricType.DIASTOLIC -> "K.Tansiyon (Diastolik)"
        MetricType.WATER -> "Su"
        MetricType.WEIGHT -> "Kilo"
    }

    private fun unitOf(type: MetricType): String = when (type) {
        MetricType.GLUCOSE -> "mg/dL"
        MetricType.SYSTOLIC, MetricType.DIASTOLIC -> "mmHg"
        MetricType.WATER -> "mL"
        MetricType.WEIGHT -> "kg"
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun text(value: String, size: Float, bold: Boolean = false, color: Int? = null): TextView =
        TextView(this).apply {
            text = value
            textSize = if (largeText) size * 1.35f else size
            if (color != null) setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(4); bottomMargin = dp(4) }
        }

    private fun sectionTitle(value: String): TextView =
        text(value, 20f, bold = true).apply {
            layoutParams = (layoutParams as LinearLayout.LayoutParams).apply { topMargin = dp(22) }
        }

    private fun button(label: String, primary: Boolean = false, onClick: () -> Unit): MaterialButton =
        MaterialButton(this).apply {
            text = label
            textSize = 13f
            minHeight = 0
            minimumHeight = 0
            setMinHeight(0)
            insetTop = 0
            insetBottom = 0
            cornerRadius = dp(10)
            isAllCaps = false
            setPadding(dp(14), dp(8), dp(14), dp(8))
            if (primary) {
                setIconGravity(android.view.Gravity.START)
                setIcon(ContextCompat.getDrawable(this@MainActivity, R.drawable.ic_tab_meds)?.mutate()?.also {
                    it.setBounds(0, 0, dp(16), dp(16))
                } ?: null)
            }
            isEnabled = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = dp(8); topMargin = dp(4); bottomMargin = dp(4) }
            setOnClickListener { onClick() }
        }

    /** Minimal metin butonu: liste satırlarında "Sil" gibi ikincil işlemler için. */
    private fun textButton(label: String, onClick: () -> Unit): MaterialButton =
        MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = label
            textSize = 13f
            minHeight = 0
            minimumHeight = 0
            setMinHeight(0)
            insetTop = 0
            insetBottom = 0
            cornerRadius = dp(10)
            setPadding(dp(10), dp(4), dp(10), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginStart = dp(8) }
            setOnClickListener { onClick() }
        }

    /**
     * Düz EditText: hint yer tutucu olarak yazılır, yüzen etiket yoktur. Böylece etiketin
     * girilen yazıyla üst üste binmesi yapısal olarak imkansızdır.
     */
    private fun editText(hint: String, inputType: Int = InputType.TYPE_CLASS_TEXT): EditText =
        EditText(this).apply {
            this.hint = hint
            this.inputType = inputType
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_NEXT
            textSize = 16f
            setPadding(dp(12), dp(10), dp(12), dp(10))
            id = View.generateViewId()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6); bottomMargin = dp(6) }
        }

    /**
     * Kalıcı etiket + giriş alanı. Etiket ayrı bir satır kapladığı için yazıyla
     * üst üste binmesi mümkün değildir; alan doluyken de ne olduğu görünür kalır.
     */
    private fun labeledField(label: String, input: EditText): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(this@MainActivity).apply {
                text = label
                textSize = 13f
                setTextColor(Color.GRAY)
                setPadding(dp(4), dp(6), 0, 0)
            })
            input.hint = null
            addView(input)
        }

    private fun collectEditTexts(v: View): List<EditText> = when (v) {
        is EditText -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { collectEditTexts(v.getChildAt(it)) }
        else -> emptyList()
    }

    private fun formLayout(vararg views: View): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
            views.forEach { addView(it) }
            // Enter: sonraki alana geç (son alan "bitti" olur)
            val editTexts = views.flatMap { collectEditTexts(it) }
            editTexts.zipWithNext { a, b -> a.nextFocusDownId = b.id }
            editTexts.lastOrNull()?.imeOptions = EditorInfo.IME_ACTION_DONE
        }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private fun startOfDay(millis: Long): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return c.timeInMillis
    }

    private fun endOfToday(): Long = startOfDay(System.currentTimeMillis()) + 86_400_000L - 1L

    private fun formatTime(millis: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(millis)

    private fun formatDateTime(millis: Long): String =
        SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(millis)

    // ==================== ACIL DURUM YARDIMCI METOTLARI ====================

    private fun openContactPicker() {
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
        contactPickerLauncher.launch(intent)
    }

    private fun readContactName(uri: Uri): String {
        val cursor = contentResolver.query(uri, null, null, null, null) ?: return "Bilinmiyor"
        return cursor.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)
                c.getString(idx)
            } else "Bilinmiyor"
        }
    }

    private fun readContactPhone(uri: Uri): String {
        val contactId = uri.lastPathSegment
        if (contactId == null) return ""
        val cursor = contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null,
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(contactId),
            null
        ) ?: return ""
        return cursor.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                c.getString(idx)
            } else ""
        }
    }

    private fun loadEmergencyContacts(): List<EmergencyContact?> {
        val prefs = getSharedPreferences(PREFS_EMERGENCY, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_EMERGENCY_CONTACTS, "{}")
        return try {
            val obj = org.json.JSONObject(json)
            (0 until 3).map { i ->
                val entry = obj.optJSONObject(i.toString())
                if (entry == null) null else EmergencyContact(entry.optString("name", ""), entry.optString("phone", ""))
            }
        } catch (_: Exception) {
            listOf(null, null, null)
        }
    }

    private fun saveEmergencyContact(slot: Int, contact: EmergencyContact) {
        val prefs = getSharedPreferences(PREFS_EMERGENCY, Context.MODE_PRIVATE)
        val existing = loadEmergencyContacts()
        val obj = org.json.JSONObject()
        for (i in 0 until 3) {
            val c = if (i == slot) contact else existing[i]
            if (c != null) {
                obj.put(i.toString(), org.json.JSONObject().apply {
                    put("name", c.name)
                    put("phone", c.phone)
                })
            }
        }
        prefs.edit().putString(KEY_EMERGENCY_CONTACTS, obj.toString()).apply()
    }

    private fun clearEmergencyContact(slot: Int) {
        val prefs = getSharedPreferences(PREFS_EMERGENCY, Context.MODE_PRIVATE)
        val existing = loadEmergencyContacts()
        val obj = org.json.JSONObject()
        for (i in 0 until 3) {
            if (i != slot) {
                existing[i]?.let {
                    obj.put(i.toString(), org.json.JSONObject().apply {
                        put("name", it.name)
                        put("phone", it.phone)
                    })
                }
            }
        }
        prefs.edit().putString(KEY_EMERGENCY_CONTACTS, obj.toString()).apply()
    }

    private fun showEmergencyOptionsDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.emergency_dialog_title))
            .setItems(
                arrayOf(getString(R.string.emergency_option_112), getString(R.string.emergency_option_contacts))
            ) { _, which ->
                when (which) {
                    0 -> callEmergency112()
                    1 -> showCountdownDialog(true) { sendEmergencyLocationSms() }
                }
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun callEmergency112() {
        val missing = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            missing.add(android.Manifest.permission.CALL_PHONE)
        }
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.MODIFY_AUDIO_SETTINGS) != PackageManager.PERMISSION_GRANTED) {
            missing.add(android.Manifest.permission.MODIFY_AUDIO_SETTINGS)
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQ_CALL)
            return
        }

        // 5 saniye geri sayım, ardından hoparlör/mikrofon maksimum ve 112 araması
        showCountdownDialog(checkContacts = false) {
            // Hoparlör telefonu aç ve sesleri maksimuma çıkar
            audioManager?.isSpeakerphoneOn = true
            audioManager?.setStreamVolume(
                AudioManager.STREAM_VOICE_CALL,
                audioManager?.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL) ?: 0,
                0
            )
            toast(getString(R.string.emergency_112_calling))
            val intent = Intent(Intent.ACTION_CALL).setData(Uri.parse("tel:112"))
            startActivity(intent)
        }
    }

    private fun showCountdownDialog(checkContacts: Boolean, onFinish: () -> Unit) {
        if (checkContacts) {
            val contacts = loadEmergencyContacts().filterNotNull()
            if (contacts.isEmpty()) {
                toast(getString(R.string.emergency_no_contacts))
                return
            }
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        val countdownText = text("5", 48f, bold = true).apply {
            gravity = Gravity.CENTER
        }
        container.addView(countdownText)
        val countdownMsg = text(getString(R.string.emergency_countdown_msg, 5), 13f, color = Color.GRAY).apply {
            gravity = Gravity.CENTER
        }
        container.addView(countdownMsg)

        val dialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.emergency_countdown_title))
            .setView(container)
            .setNegativeButton("Vazgeç") { _, _ -> }
            .show()

        var seconds = 5
        val timer = object : CountDownTimer(5000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                seconds--
                countdownText.text = seconds.toString()
                countdownMsg.text = getString(R.string.emergency_countdown_msg, seconds)
            }
            override fun onFinish() {
                dialog.dismiss()
                onFinish()
            }
        }
        timer.start()
        dialog.setOnDismissListener { timer.cancel() }
    }

    private fun sendEmergencyLocationSms() {
        val contacts = loadEmergencyContacts().filterNotNull()
        if (contacts.isEmpty()) {
            toast(getString(R.string.emergency_no_contacts))
            return
        }

        val missing = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            missing.add(android.Manifest.permission.SEND_SMS)
        }
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            missing.add(android.Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQ_SMS)
            return
        }

        locationSmsSent = false
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val fineOk = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseOk = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fineOk && !coarseOk) {
            toast(getString(R.string.emergency_permission_location))
            return
        }

        // Doğru (tam) konum için LocationListener ile bekle: GPS önce, yoksa network
        locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (locationSmsSent) return
                locationSmsSent = true
                stopLocationUpdates()
                sendSmsWithLocation(location, contacts)
            }
            override fun onStatusChanged(provider: String, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }

        var requested = false
        if (fineOk) {
            try {
                locationManager?.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, locationListener!!, Looper.getMainLooper())
                requested = true
            } catch (_: Exception) { }
        }
        if (!requested && coarseOk) {
            try {
                locationManager?.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000L, 0f, locationListener!!, Looper.getMainLooper())
                requested = true
            } catch (_: Exception) { }
        }

        // 15 saniye içinde konum alınamazsa son bilinen konumu kullan
        Handler(Looper.getMainLooper()).postDelayed({
            if (!locationSmsSent) {
                locationSmsSent = true
                stopLocationUpdates()
                val loc = getLastKnownLocation()
                if (loc != null) {
                    sendSmsWithLocation(loc, contacts)
                } else {
                    toast(getString(R.string.emergency_location_unavailable))
                }
            }
        }, 15000)

        // İlk deneme: son bilinen konum (son 2 dakika içinde ölçülmüşse kabul et)
        val lastLoc = getLastKnownLocation()
        if (lastLoc != null && System.currentTimeMillis() - lastLoc.time < 2 * 60 * 1000) {
            sendSmsWithLocation(lastLoc, contacts)
            stopLocationUpdates()
        }
    }

    private fun stopLocationUpdates() {
        locationListener?.let { loc ->
            locationManager?.removeUpdates(loc)
        }
        locationListener = null
    }

    private fun sendSmsWithLocation(location: Location, contacts: List<EmergencyContact>) {
        if (locationSmsSent) return
        locationSmsSent = true
        stopLocationUpdates()

        val mapsLink = "https://maps.google.com/?q=${location.latitude},${location.longitude}"
        val message = "${getString(R.string.emergency_sms_header)}! ${getString(R.string.emergency_sms_body, mapsLink)}"

        val smsManager = SmsManager.getDefault()
        var sentCount = 0
        for (c in contacts) {
            try {
                smsManager.sendTextMessage(c.phone, null, message, null, null)
                sentCount++
            } catch (_: Exception) {
                // Bireysel gönderim hatası, diğerlerine devam et
            }
        }
        toast(getString(R.string.emergency_sms_sent, sentCount))
    }

    private fun getLastKnownLocation(): Location? {
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var best: Location? = null
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            val fineOk = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarseOk = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (fineOk || coarseOk) {
                val loc = locationManager?.getLastKnownLocation(provider)
                if (loc != null && (best == null || loc.time > best.time)) {
                    best = loc
                }
            }
        }
        return best
    }

    private fun updateEmergencyWidget() {
        try {
            val manager = AppWidgetManager.getInstance(this)
            val component = ComponentName(this, EmergencyWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val intent = Intent(this, EmergencyWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                sendBroadcast(intent)
            }
        } catch (_: Exception) {
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQ_CONTACTS -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openContactPicker()
                } else {
                    toast(getString(R.string.emergency_permission_contacts))
                }
            }
            REQ_CALL -> {
                if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    callEmergency112()
                } else {
                    toast(getString(R.string.emergency_permission_call))
                }
            }
            REQ_SMS -> {
                if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    sendEmergencyLocationSms()
                } else {
                    toast(getString(R.string.emergency_permission_sms))
                }
            }
            REQ_LOCATION -> {
                if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    // Konum izni verildi; kullanıcı tekrar butona basmalı
                    toast(getString(R.string.emergency_permission_location))
                }
            }
            REQ_AUDIO -> {
                if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    callEmergency112()
                } else {
                    toast(getString(R.string.emergency_permission_audio))
                }
            }
        }
    }
    // ===================================================================

    /**
     * Sekmeler arası yatay kaydırma: çocuklar dokunmayı tüketirken bile yatay fırlatmayı
     * yakalar (ScrollView'in dikey kaydırmasına karışmaz).
     */
    private inner class SwipeFrameLayout(context: android.content.Context) : FrameLayout(context) {
        private var downX = 0f
        private var downY = 0f
        private var downTime = 0L

        override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = ev.x
                    downY = ev.y
                    downTime = ev.eventTime
                }
                MotionEvent.ACTION_UP -> {
                    val dx = ev.x - downX
                    val dy = ev.y - downY
                    val dt = (ev.eventTime - downTime).coerceAtLeast(1L)
                    val vx = dx * 1000f / dt
                    if (kotlin.math.abs(dx) > dp(72) &&
                        kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.5f &&
                        kotlin.math.abs(vx) > 300f
                    ) {
                        val layout = tabLayoutRef
                        if (layout != null) {
                            val target = if (dx < 0) currentTab + 1 else currentTab - 1
                            if (target in 0 until layout.tabCount) {
                                layout.getTabAt(target)?.select()
                            }
                        }
                    }
                }
            }
            return super.dispatchTouchEvent(ev)
        }
    }

}
