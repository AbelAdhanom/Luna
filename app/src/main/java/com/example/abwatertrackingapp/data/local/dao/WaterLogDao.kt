package com.example.abwatertrackingapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.abwatertrackingapp.data.local.entity.WaterLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WaterLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<WaterLogEntity>)

    @Update
    suspend fun updateLog(log: WaterLogEntity)

    @Delete
    suspend fun deleteLog(log: WaterLogEntity)

    @Query("DELETE FROM water_logs WHERE id = :logId")
    suspend fun deleteLogById(logId: Long)

    @Query("SELECT * FROM water_logs WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getLogsForDateFlow(dateString: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs WHERE dateString = :dateString ORDER BY timestamp DESC")
    suspend fun getLogsForDate(dateString: String): List<WaterLogEntity>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_logs WHERE dateString = :dateString")
    fun getTodayTotalMlFlow(dateString: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_logs WHERE dateString = :dateString")
    suspend fun getTodayTotalMl(dateString: String): Int

    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastLog(): WaterLogEntity?

    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    fun getAllLogsFlow(): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    suspend fun getAllLogs(): List<WaterLogEntity>

    @Query("DELETE FROM water_logs")
    suspend fun deleteAllLogs()
}
