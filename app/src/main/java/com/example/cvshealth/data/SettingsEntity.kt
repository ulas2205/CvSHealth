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
    /** Karanlık tema açık mı. */
    @ColumnInfo(name = "dark_theme") val darkTheme: Boolean = false,
    /** Yaşlı kullanıcılar için büyük yazı modu. */
    @ColumnInfo(name = "font_size_large") val fontSizeLarge: Boolean = false,
    /** Günlük adım hedefi (varsayılan 8000). */
    @ColumnInfo(name = "step_goal") val stepGoal: Int = 8000,
    /** Adım aşama bildirimi açık mı. */
    @ColumnInfo(name = "step_notifications_enabled") val stepNotificationsEnabled: Boolean = true,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)
