package com.example.cvshealth.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    @Query("SELECT * FROM medications ORDER BY name ASC")
    fun observeAll(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE active = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE id = :id")
    fun observeById(id: Long): Flow<Medication?>

    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun getById(id: Long): Medication?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medication: Medication): Long

    @Update
    suspend fun update(medication: Medication)

    @Delete
    suspend fun delete(medication: Medication)

    @Query("UPDATE medications SET current_stock = current_stock + :delta, updated_at = :now WHERE id = :id")
    suspend fun adjustStock(id: Long, delta: Double, now: Long = System.currentTimeMillis())
}

@Dao
interface ScheduleDao {

    @Query("SELECT * FROM schedules WHERE medication_id = :medicationId ORDER BY time_hhmm ASC")
    fun observeByMedication(medicationId: Long): Flow<List<Schedule>>

    @Query("SELECT * FROM schedules WHERE id = :id")
    suspend fun getById(id: Long): Schedule?

    @Query("SELECT * FROM schedules WHERE active = 1 ORDER BY time_hhmm ASC")
    suspend fun getActiveSchedules(): List<Schedule>

    @Query("SELECT * FROM schedules WHERE active = 1 AND time_hhmm = :timeHhmm")
    suspend fun getActiveAtTime(timeHhmm: String): List<Schedule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: Schedule): Long

    @Update
    suspend fun update(schedule: Schedule)

    @Delete
    suspend fun delete(schedule: Schedule)
}

/** Durum başına kayıt sayısı (uyum yüzdesi hesabı için). */
data class StatusCount(
    val status: IntakeStatus,
    val count: Int
)

@Dao
interface IntakeLogDao {

    @Query("SELECT * FROM intake_logs WHERE schedule_id = :scheduleId ORDER BY planned_at DESC")
    fun observeBySchedule(scheduleId: Long): Flow<List<IntakeLog>>

    @Query("SELECT * FROM intake_logs WHERE planned_at BETWEEN :from AND :to ORDER BY planned_at ASC")
    fun observeInRange(from: Long, to: Long): Flow<List<IntakeLog>>

    @Query("SELECT * FROM intake_logs WHERE id = :id")
    suspend fun getById(id: Long): IntakeLog?

    @Query("SELECT * FROM intake_logs WHERE schedule_id = :scheduleId AND planned_at = :plannedAt LIMIT 1")
    suspend fun getByScheduleAndPlanned(scheduleId: Long, plannedAt: Long): IntakeLog?

    /** Belirli aralıktaki en yakın bekleyen (henüz alınmamış) kayıt. */
    @Query(
        "SELECT * FROM intake_logs WHERE planned_at >= :from AND status = 'MISSED' " +
            "ORDER BY planned_at ASC LIMIT 1"
    )
    suspend fun nextPending(from: Long): IntakeLog?

    @Query(
        "SELECT status AS status, COUNT(*) AS count FROM intake_logs " +
            "WHERE planned_at BETWEEN :from AND :to GROUP BY status"
    )
    suspend fun countByStatusInRange(from: Long, to: Long): List<StatusCount>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: IntakeLog): Long

    @Update
    suspend fun update(log: IntakeLog)

    @Delete
    suspend fun delete(log: IntakeLog)

    @Query("UPDATE intake_logs SET status = :status, taken_at = :takenAt, amount_used = :amountUsed WHERE id = :id")
    suspend fun setStatus(id: Long, status: IntakeStatus, takenAt: Long, amountUsed: Double)
}

@Dao
interface StockMoveDao {

    @Query("SELECT * FROM stock_moves WHERE medication_id = :medicationId ORDER BY created_at DESC")
    fun observeByMedication(medicationId: Long): Flow<List<StockMove>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(move: StockMove): Long
}
