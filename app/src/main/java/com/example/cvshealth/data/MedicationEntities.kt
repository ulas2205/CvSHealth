package com.example.cvshealth.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** İlâç alım durumu. */
enum class IntakeStatus { TAKEN, SKIPPED, SNOOZED, MISSED }

/** İlacın tekrar tipisi: her gün / haftanın belirli günleri / X günde bir. */
enum class RepeatType { DAILY, WEEKLY, INTERVAL }

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "dose") val dose: String,
    @ColumnInfo(name = "unit") val unit: String,
    @ColumnInfo(name = "form") val form: String = "",
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "start_date") val startDate: Long = 0L,
    @ColumnInfo(name = "end_date") val endDate: Long = 0L,
    @ColumnInfo(name = "active") val active: Boolean = true,
    @ColumnInfo(name = "min_stock") val minStock: Double = 0.0,
    @ColumnInfo(name = "max_stock") val maxStock: Double = 0.0,
    @ColumnInfo(name = "current_stock") val currentStock: Double = 0.0,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "schedules",
    foreignKeys = [
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medication_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medication_id")]
)
data class Schedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "medication_id") val medicationId: Long,
    @ColumnInfo(name = "dose_amount") val doseAmount: Double = 1.0,
    /** "HH:mm" biçimi. */
    @ColumnInfo(name = "time_hhmm") val timeHhmm: String,
    @ColumnInfo(name = "repeat_type") val repeatType: RepeatType = RepeatType.DAILY,
    /** WEEKLY için virgülle ayrılmış ISO günleri: 1=Pzt .. 7=Paz. */
    @ColumnInfo(name = "days_of_week") val daysOfWeek: String = "",
    /** INTERVAL için kaç günde bir. */
    @ColumnInfo(name = "interval_days") val intervalDays: Int = 1,
    @ColumnInfo(name = "start_date") val startDate: Long = 0L,
    @ColumnInfo(name = "end_date") val endDate: Long = 0L,
    @ColumnInfo(name = "active") val active: Boolean = true
)

@Entity(
    tableName = "intake_logs",
    foreignKeys = [
        ForeignKey(
            entity = Schedule::class,
            parentColumns = ["id"],
            childColumns = ["schedule_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medication_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("schedule_id"), Index("medication_id"), Index("planned_at")]
)
data class IntakeLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "schedule_id") val scheduleId: Long,
    @ColumnInfo(name = "medication_id") val medicationId: Long,
    /** Planlanan alım zamanı (epoch ms). */
    @ColumnInfo(name = "planned_at") val plannedAt: Long,
    /** Gerçek alım zamanı (epoch ms); alınmadıysa 0. */
    @ColumnInfo(name = "taken_at") val takenAt: Long = 0L,
    @ColumnInfo(name = "status") val status: IntakeStatus = IntakeStatus.MISSED,
    /** Stoktan düşülen miktar (yalnız TAKEN'da). */
    @ColumnInfo(name = "amount_used") val amountUsed: Double = 0.0,
    @ColumnInfo(name = "note") val note: String = ""
)

/** Stok hareketi nedeni. */
enum class StockMoveReason { OPENING, REFILL, USE, ADJUSTMENT }

@Entity(
    tableName = "stock_moves",
    foreignKeys = [
        ForeignKey(
            entity = Medication::class,
            parentColumns = ["id"],
            childColumns = ["medication_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medication_id")]
)
data class StockMove(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "medication_id") val medicationId: Long,
    @ColumnInfo(name = "change_amount") val changeAmount: Double,
    @ColumnInfo(name = "reason") val reason: StockMoveReason,
    @ColumnInfo(name = "note") val note: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)
