package com.example.abwatertrackingapp.domain.usecase

import com.example.abwatertrackingapp.data.local.model.CycleConfig
import kotlin.math.ceil

data class CycleStatus(
    val completedCycles: Int,
    val totalCycles: Int,
    val remainingCycles: Int,
    val progressPercentage: Int,
    val remainingMl: Int
)

class CycleCalculatorUseCase {

    fun calculateCycleStatus(consumedMl: Int, cycleConfig: CycleConfig): CycleStatus {
        val totalTarget = cycleConfig.totalTargetMl
        val containerMl = cycleConfig.containerMl.coerceAtLeast(50)
        
        val completedCycles = (consumedMl / containerMl).coerceAtMost(cycleConfig.totalCycles)
        val remainingMl = (totalTarget - consumedMl).coerceAtLeast(0)
        val remainingCycles = ceil(remainingMl.toDouble() / containerMl).toInt()
        val percentage = if (totalTarget > 0) ((consumedMl.toFloat() / totalTarget.toFloat()) * 100).toInt().coerceAtMost(100) else 0

        return CycleStatus(
            completedCycles = completedCycles,
            totalCycles = cycleConfig.totalCycles,
            remainingCycles = remainingCycles,
            progressPercentage = percentage,
            remainingMl = remainingMl
        )
    }
}
