package com.example.abwatertrackingapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_goals")
data class DailyGoalEntity(
    @PrimaryKey
    val dateString: String, // Format: YYYY-MM-DD
    val targetMl: Int,
    val isCycleMode: Boolean = false,
    val cycleMl: Int = 250,
    val totalCycles: Int = 8
)
