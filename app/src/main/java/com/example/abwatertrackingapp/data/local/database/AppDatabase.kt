package com.example.abwatertrackingapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.abwatertrackingapp.data.local.dao.DailyGoalDao
import com.example.abwatertrackingapp.data.local.dao.WaterLogDao
import com.example.abwatertrackingapp.data.local.entity.DailyGoalEntity
import com.example.abwatertrackingapp.data.local.entity.WaterLogEntity

@Database(
    entities = [WaterLogEntity::class, DailyGoalEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun waterLogDao(): WaterLogDao
    abstract fun dailyGoalDao(): DailyGoalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aquabuddy_water_tracking.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
