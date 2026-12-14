package com.example.abwatertrackingapp.domain.usecase

import com.example.abwatertrackingapp.data.local.entity.WaterLogEntity
import java.time.LocalDate

data class StreakInfo(
    val currentStreak: Int,
    val highestStreak: Int
)

class StreakCalculatorUseCase {

    fun calculateStreak(logs: List<WaterLogEntity>, dailyGoalMl: Int): StreakInfo {
        if (logs.isEmpty()) return StreakInfo(0, 0)

        // Group logs by dateString and sum amounts
        val dailySums = logs.groupBy { it.dateString }
            .mapValues { entry -> entry.value.sumOf { it.amountMl } }

        var currentStreak = 0
        var highestStreak = 0
        var tempStreak = 0

        var checkDate = LocalDate.now()
        val todayStr = checkDate.toString()
        val todaySum = dailySums[todayStr] ?: 0

        // If today's goal is met, start counting from today
        if (todaySum >= dailyGoalMl) {
            currentStreak++
            checkDate = checkDate.minusDays(1)
        } else {
            // Otherwise check yesterday
            checkDate = checkDate.minusDays(1)
        }

        // Count backward for current streak
        while (true) {
            val dateStr = checkDate.toString()
            val sum = dailySums[dateStr] ?: 0
            if (sum >= dailyGoalMl) {
                currentStreak++
                checkDate = checkDate.minusDays(1)
            } else {
                break
            }
        }

        // Calculate highest streak across all historical dates
        val sortedDates = dailySums.keys.mapNotNull {
            try { LocalDate.parse(it) } catch (e: Exception) { null }
        }.sorted()

        if (sortedDates.isNotEmpty()) {
            var prevDate: LocalDate? = null
            for (date in sortedDates) {
                val sum = dailySums[date.toString()] ?: 0
                if (sum >= dailyGoalMl) {
                    if (prevDate != null && prevDate.plusDays(1) == date) {
                        tempStreak++
                    } else {
                        tempStreak = 1
                    }
                    highestStreak = maxOf(highestStreak, tempStreak)
                    prevDate = date
                } else {
                    tempStreak = 0
                    prevDate = null
                }
            }
        }

        highestStreak = maxOf(highestStreak, currentStreak)

        return StreakInfo(currentStreak, highestStreak)
    }
}
