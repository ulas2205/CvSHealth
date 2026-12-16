package com.example.cvshealth.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Ölçüm tipi. */
enum class MetricType { GLUCOSE, SYSTOLIC, DIASTOLIC, WATER, WEIGHT }

/** Ölçüm hatırlatıcısı tipi (tansiyon tek başlık altında). */
enum class MeasurementReminderType { GLUCOSE, BLOOD_PRESSURE, WATER, WEIGHT }

/** Hatırlatıcı tekrar tipi (ilaç programlarıyla aynı sözlük). */
enum class ReminderRepeatType { DAILY, WEEKLY, INTERVAL }

@Entity(
    tableName = "metric_entries",
    indices = [Index("type"), Index("measured_at")]
)
data class MetricEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "type") val type: MetricType,
    @ColumnInfo(name = "value") val value: Double,
    @ColumnInfo(name = "unit") val unit: String,
    /** Ölçüm zamanı (epoch ms). */
    @ColumnInfo(name = "measured_at") val measuredAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "context_note") val contextNote: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reference_values",
    indices = [Index("metric_type")]
)
data class ReferenceValue(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "metric_type") val metricType: MetricType,
    @ColumnInfo(name = "age_group") val ageGroup: String = "",
    @ColumnInfo(name = "gender") val gender: String = "",
    @ColumnInfo(name = "low_value") val lowValue: Double,
    @ColumnInfo(name = "high_value") val highValue: Double,
    @ColumnInfo(name = "unit") val unit: String,
    @ColumnInfo(name = "source_name") val sourceName: String = "",
    @ColumnInfo(name = "source_url") val sourceUrl: String = "",
    /** Kaynağın geçerlilik/güncelleme tarihi (epoch ms); 0 = bilinmiyor. */
    @ColumnInfo(name = "effective_date") val effectiveDate: Long = 0L,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "targets",
    indices = [Index("metric_type")]
)
data class Target(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "metric_type") val metricType: MetricType,
    @ColumnInfo(name = "low_target") val lowTarget: Double,
    @ColumnInfo(name = "high_target") val highTarget: Double,
    @ColumnInfo(name = "unit") val unit: String,
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "active") val active: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "measurement_reminders",
    indices = [Index("metric_type")]
)
data class MeasurementReminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "metric_type") val metricType: MeasurementReminderType,
    /** "HH:mm" biçimi. */
    @ColumnInfo(name = "time_hhmm") val timeHhmm: String,
    @ColumnInfo(name = "repeat_type") val repeatType: ReminderRepeatType = ReminderRepeatType.DAILY,
    /** WEEKLY için virgülle ayrılmış ISO günleri: 1=Pzt .. 7=Paz. */
    @ColumnInfo(name = "days_of_week") val daysOfWeek: String = "",
    @ColumnInfo(name = "enabled") val enabled: Boolean = true,
    @ColumnInfo(name = "start_date") val startDate: Long = 0L,
    @ColumnInfo(name = "end_date") val endDate: Long = 0L,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
