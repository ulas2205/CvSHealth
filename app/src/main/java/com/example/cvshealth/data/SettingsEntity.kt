package com.example.cvshealth.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Uygulama ayarları (tek satır, id = 1). */
@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Long = 1L,
    /** Günlük su hedefi (mL). */
    @ColumnInfo(name = "water_goal_ml") val waterGoalMl: Int = 2000,
    @ColumnInfo(name = "notifications_enabled") val notificationsEnabled: Boolean = true,
    /** Erteleme süresi (dakika). */
    @ColumnInfo(name = "snooze_minutes") val snoozeMinutes: Int = 15,
    /** Seçilen bildirim/alarm sesinin URI'si (boş = sistem varsayılanı). */
    @ColumnInfo(name = "sound_uri") val soundUri: String = "",
    /** Seçilen sesin görünen adı. */
    @ColumnInfo(name = "sound_title") val soundTitle: String = "",
    /** Tam ekran uyarı açık mı. */
    @ColumnInfo(name = "full_screen_alert") val fullScreenAlert: Boolean = true,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
