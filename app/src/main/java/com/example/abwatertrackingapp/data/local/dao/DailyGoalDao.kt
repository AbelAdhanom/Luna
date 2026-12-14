package com.example.abwatertrackingapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.abwatertrackingapp.data.local.entity.DailyGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyGoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateGoal(goal: DailyGoalEntity)

    @Query("SELECT * FROM daily_goals WHERE dateString = :dateString")
    fun getGoalForDateFlow(dateString: String): Flow<DailyGoalEntity?>

    @Query("SELECT * FROM daily_goals WHERE dateString = :dateString")
    suspend fun getGoalForDate(dateString: String): DailyGoalEntity?

    @Query("SELECT * FROM daily_goals")
    suspend fun getAllGoals(): List<DailyGoalEntity>

    @Query("DELETE FROM daily_goals")
    suspend fun deleteAllGoals()
}
