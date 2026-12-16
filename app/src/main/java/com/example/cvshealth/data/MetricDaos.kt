package com.example.cvshealth.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MetricEntryDao {

    @Query(
        "SELECT * FROM metric_entries WHERE type = :type AND measured_at BETWEEN :from AND :to " +
            "ORDER BY measured_at ASC"
    )
    fun observeByTypeInRange(type: MetricType, from: Long, to: Long): Flow<List<MetricEntry>>

    @Query("SELECT * FROM metric_entries WHERE type = :type ORDER BY measured_at DESC LIMIT 1")
    suspend fun latestByType(type: MetricType): MetricEntry?

    @Query("SELECT * FROM metric_entries ORDER BY measured_at DESC LIMIT :limit")
    suspend fun latest(limit: Int): List<MetricEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MetricEntry): Long

    @Update
    suspend fun update(entry: MetricEntry)

    @Delete
    suspend fun delete(entry: MetricEntry)
}

@Dao
interface ReferenceValueDao {

    @Query("SELECT * FROM reference_values WHERE metric_type = :type ORDER BY age_group ASC, gender ASC")
    suspend fun getByMetric(type: MetricType): List<ReferenceValue>

    @Query(
        "SELECT * FROM reference_values WHERE metric_type = :type " +
            "AND (:ageGroup IS NULL OR age_group = :ageGroup) " +
            "AND (:gender IS NULL OR gender = :gender) LIMIT 1"
    )
    suspend fun find(type: MetricType, ageGroup: String?, gender: String?): ReferenceValue?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(value: ReferenceValue): Long

    @Update
    suspend fun update(value: ReferenceValue)

    @Delete
    suspend fun delete(value: ReferenceValue)
}

@Dao
interface TargetDao {

    @Query("SELECT * FROM targets WHERE metric_type = :type AND active = 1 ORDER BY created_at DESC")
    fun observeActiveForMetric(type: MetricType): Flow<List<Target>>

    @Query("SELECT * FROM targets WHERE metric_type = :type AND active = 1 LIMIT 1")
    suspend fun activeForMetric(type: MetricType): Target?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(target: Target): Long

    @Update
    suspend fun update(target: Target)

    @Delete
    suspend fun delete(target: Target)
}

@Dao
interface MeasurementReminderDao {

    @Query("SELECT * FROM measurement_reminders ORDER BY time_hhmm ASC")
    fun observeAll(): Flow<List<MeasurementReminder>>

    @Query("SELECT * FROM measurement_reminders WHERE enabled = 1 ORDER BY time_hhmm ASC")
    suspend fun getEnabled(): List<MeasurementReminder>

    @Query("SELECT * FROM measurement_reminders WHERE metric_type = :type")
    suspend fun getByType(type: MeasurementReminderType): List<MeasurementReminder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: MeasurementReminder): Long

    @Update
    suspend fun update(reminder: MeasurementReminder)

    @Delete
    suspend fun delete(reminder: MeasurementReminder)
}

@Dao
interface SettingsDao {

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun get(): AppSettings?

    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observe(): Flow<AppSettings?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(settings: AppSettings)
}
