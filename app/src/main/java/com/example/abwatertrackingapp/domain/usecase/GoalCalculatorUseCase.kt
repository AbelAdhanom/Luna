package com.example.abwatertrackingapp.domain.usecase

class GoalCalculatorUseCase {

    /**
     * Standard hydration formula:
     * Base: Weight (kg) * 35 ml
     * Workout addition: Activity (minutes) * 12 ml
     */
    fun calculateDailyGoalMl(weightKg: Int, activityMinutes: Int): Int {
        val base = weightKg.coerceAtLeast(30) * 35
        val activityExtra = activityMinutes.coerceAtLeast(0) * 12
        val calculated = base + activityExtra
        // Round to nearest 50ml and clamp between 1000ml and 5000ml
        val rounded = ((calculated + 25) / 50) * 50
        return rounded.coerceIn(1000, 5000)
    }
}
