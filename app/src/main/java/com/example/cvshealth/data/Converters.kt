package com.example.cvshealth.data

import androidx.room.TypeConverter

/** Enum <-> String dönüşümleri (Room). */
class Converters {

    @TypeConverter
    fun fromIntakeStatus(value: IntakeStatus): String = value.name

    @TypeConverter
    fun toIntakeStatus(value: String): IntakeStatus = IntakeStatus.valueOf(value)

    @TypeConverter
    fun fromRepeatType(value: RepeatType): String = value.name

    @TypeConverter
    fun toRepeatType(value: String): RepeatType = RepeatType.valueOf(value)

    @TypeConverter
    fun fromStockMoveReason(value: StockMoveReason): String = value.name

    @TypeConverter
    fun toStockMoveReason(value: String): StockMoveReason = StockMoveReason.valueOf(value)

    @TypeConverter
    fun fromMetricType(value: MetricType): String = value.name

    @TypeConverter
    fun toMetricType(value: String): MetricType = MetricType.valueOf(value)

    @TypeConverter
    fun fromMeasurementReminderType(value: MeasurementReminderType): String = value.name

    @TypeConverter
    fun toMeasurementReminderType(value: String): MeasurementReminderType =
        MeasurementReminderType.valueOf(value)

    @TypeConverter
    fun fromReminderRepeatType(value: ReminderRepeatType): String = value.name

    @TypeConverter
    fun toReminderRepeatType(value: String): ReminderRepeatType = ReminderRepeatType.valueOf(value)
}
