package com.example.cvshealth.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        Medication::class,
        Schedule::class,
        IntakeLog::class,
        StockMove::class,
        MetricEntry::class,
        ReferenceValue::class,
        Target::class,
        MeasurementReminder::class,
        AppSettings::class
    ],
    version = 1,
    // Not: Proje yolu bosluk icerdigi icin sema disa aktarimi kapatildi; bosluksuz yolda acilabilir.
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CvSHealthDatabase : RoomDatabase() {

    abstract fun medicationDao(): MedicationDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun intakeLogDao(): IntakeLogDao
    abstract fun stockMoveDao(): StockMoveDao
    abstract fun metricEntryDao(): MetricEntryDao
    abstract fun referenceValueDao(): ReferenceValueDao
    abstract fun targetDao(): TargetDao
    abstract fun measurementReminderDao(): MeasurementReminderDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: CvSHealthDatabase? = null

        fun getInstance(context: Context): CvSHealthDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CvSHealthDatabase::class.java,
                    "cvshealth.db"
                ).build().also { INSTANCE = it }
            }
    }
}
