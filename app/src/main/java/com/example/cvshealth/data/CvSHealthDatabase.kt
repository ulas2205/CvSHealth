package com.example.cvshealth.data

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 3,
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

        /** Sema 1 -> 2: app_settings'e yeni kolonlar (dark_theme, font_size_large). */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    database.execSQL(
                        "ALTER TABLE app_settings ADD COLUMN dark_theme INTEGER NOT NULL DEFAULT 0"
                    )
                } catch (_: Exception) {
                    // Kolon zaten varsa yoksay
                }
                try {
                    database.execSQL(
                        "ALTER TABLE app_settings ADD COLUMN font_size_large INTEGER NOT NULL DEFAULT 0"
                    )
                } catch (_: Exception) {
                }
            }
        }

        /** Sema 2 -> 3: adım sayacı ayarları (step_goal, step_notifications_enabled, updated_at). */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    database.execSQL(
                        "ALTER TABLE app_settings ADD COLUMN step_goal INTEGER NOT NULL DEFAULT 8000"
                    )
                } catch (_: Exception) {
                }
                try {
                    database.execSQL(
                        "ALTER TABLE app_settings ADD COLUMN step_notifications_enabled INTEGER NOT NULL DEFAULT 1"
                    )
                } catch (_: Exception) {
                }
                try {
                    database.execSQL(
                        "ALTER TABLE app_settings ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0"
                    )
                } catch (_: Exception) {
                }
            }
        }

        fun getInstance(context: Context): CvSHealthDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CvSHealthDatabase::class.java,
                    "cvshealth.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        // Sema 1 -> 2: dark_theme kolonu
                        try {
                            db.execSQL(
                                "ALTER TABLE app_settings ADD COLUMN dark_theme INTEGER NOT NULL DEFAULT 0"
                            )
                        } catch (_: Exception) {
                            // Kolon zaten varsa yoksay
                        }
                        // Sema 2 -> 3: adım sayacı ayarları
                        try {
                            db.execSQL(
                                "ALTER TABLE app_settings ADD COLUMN step_goal INTEGER NOT NULL DEFAULT 8000"
                            )
                        } catch (_: Exception) {
                        }
                        try {
                            db.execSQL(
                                "ALTER TABLE app_settings ADD COLUMN step_notifications_enabled INTEGER NOT NULL DEFAULT 1"
                            )
                        } catch (_: Exception) {
                        }
                    }
                })
                .build().also { INSTANCE = it }
            }

        /** Veritabanını kapatır ve örneği sıfırlar (geri yükleme sonrası yeniden açılmak üzere). */
        fun closeAndReset() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }
    }
}
