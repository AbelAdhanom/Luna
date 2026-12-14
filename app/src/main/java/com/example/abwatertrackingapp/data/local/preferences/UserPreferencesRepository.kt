package com.example.abwatertrackingapp.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.abwatertrackingapp.data.local.model.CycleConfig
import com.example.abwatertrackingapp.data.local.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aquabuddy_user_settings")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DAILY_GOAL_ML = intPreferencesKey("daily_goal_ml")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CYCLE_ML = intPreferencesKey("cycle_ml")
        val CYCLE_COUNT = intPreferencesKey("cycle_count")
        val IS_CYCLE_MODE = booleanPreferencesKey("is_cycle_mode")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_INTERVAL_MINS = intPreferencesKey("reminder_interval_mins")
        val REMINDER_START_TIME = stringPreferencesKey("reminder_start_time")
        val REMINDER_END_TIME = stringPreferencesKey("reminder_end_time")
        val FLOATING_BUBBLE_ENABLED = booleanPreferencesKey("floating_bubble_enabled")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val HIGHEST_STREAK = intPreferencesKey("highest_streak")
        val LAST_GOAL_MET_DATE = stringPreferencesKey("last_goal_met_date")
        val WEIGHT_KG = intPreferencesKey("weight_kg")
        val ACTIVITY_MINS = intPreferencesKey("activity_mins")
    }

    val dailyGoalMlFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.DAILY_GOAL_ML] ?: 2000
    }

    val themeModeFlow: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val name = prefs[Keys.THEME_MODE] ?: ThemeMode.OCEAN_PASTEL.name
        try {
            ThemeMode.valueOf(name)
        } catch (e: Exception) {
            ThemeMode.OCEAN_PASTEL
        }
    }

    val cycleConfigFlow: Flow<CycleConfig> = context.dataStore.data.map { prefs ->
        CycleConfig(
            isEnabled = prefs[Keys.IS_CYCLE_MODE] ?: true,
            containerMl = prefs[Keys.CYCLE_ML] ?: 250,
            totalCycles = prefs[Keys.CYCLE_COUNT] ?: 8
        )
    }

    val remindersEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.REMINDERS_ENABLED] ?: true // Enabled by default!
    }

    val reminderIntervalMinsFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.REMINDER_INTERVAL_MINS] ?: 180 // Default to 3 Hours (180 mins)!
    }

    val reminderStartTimeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.REMINDER_START_TIME] ?: "08:00"
    }

    val reminderEndTimeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.REMINDER_END_TIME] ?: "22:00"
    }

    val floatingBubbleEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.FLOATING_BUBBLE_ENABLED] ?: false
    }

    val currentStreakFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.CURRENT_STREAK] ?: 0
    }

    val highestStreakFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.HIGHEST_STREAK] ?: 0
    }

    val weightKgFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.WEIGHT_KG] ?: 70
    }

    val activityMinsFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVITY_MINS] ?: 30
    }

    suspend fun setDailyGoal(goalMl: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL_ML] = goalMl
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun updateCycleConfig(isEnabled: Boolean, containerMl: Int, totalCycles: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_CYCLE_MODE] = isEnabled
            prefs[Keys.CYCLE_ML] = containerMl
            prefs[Keys.CYCLE_COUNT] = totalCycles
            prefs[Keys.DAILY_GOAL_ML] = containerMl * totalCycles
        }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDERS_ENABLED] = enabled
        }
    }

    suspend fun setReminderSchedule(intervalMins: Int, startTime: String, endTime: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDER_INTERVAL_MINS] = intervalMins
            prefs[Keys.REMINDER_START_TIME] = startTime
            prefs[Keys.REMINDER_END_TIME] = endTime
        }
    }

    suspend fun setFloatingBubbleEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FLOATING_BUBBLE_ENABLED] = enabled
        }
    }

    suspend fun updateStreaks(current: Int, highest: Int, lastGoalMetDate: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENT_STREAK] = current
            prefs[Keys.HIGHEST_STREAK] = highest
            prefs[Keys.LAST_GOAL_MET_DATE] = lastGoalMetDate
        }
    }

    suspend fun updateWeightAndActivity(weightKg: Int, activityMins: Int, calculatedGoal: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WEIGHT_KG] = weightKg
            prefs[Keys.ACTIVITY_MINS] = activityMins
            prefs[Keys.DAILY_GOAL_ML] = calculatedGoal
        }
    }
}
