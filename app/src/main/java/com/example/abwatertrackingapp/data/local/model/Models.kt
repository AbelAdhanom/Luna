package com.example.abwatertrackingapp.data.local.model

import java.time.LocalDate

enum class ThemeMode {
    OCEAN_PASTEL,
    MATCHA_MINT,
    STRAWBERRY_MILK,
    COZY_DARK
}

enum class MascotMood {
    THIRSTY,      // < 30%
    NEUTRAL,      // 30% - 60%
    HAPPY,        // 60% - 99%
    CELEBRATING   // 100%+
}

data class CycleConfig(
    val isEnabled: Boolean = true,
    val containerMl: Int = 250,
    val totalCycles: Int = 8
) {
    val totalTargetMl: Int get() = containerMl * totalCycles
}

data class DailyHydrationSummary(
    val dateString: String,
    val date: LocalDate,
    val consumedMl: Int,
    val targetMl: Int,
    val isGoalMet: Boolean,
    val percentage: Int
)

data class BackupData(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val dailyGoalMl: Int = 2000,
    val logs: List<BackupWaterLog> = emptyList()
)

data class BackupWaterLog(
    val amountMl: Int,
    val timestamp: Long,
    val dateString: String,
    val drinkType: String = "Water",
    val note: String? = null
)
