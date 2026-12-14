package com.example.abwatertrackingapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abwatertrackingapp.data.local.model.CycleConfig
import com.example.abwatertrackingapp.domain.usecase.CycleStatus
import com.example.abwatertrackingapp.ui.theme.ThemeColors

@Composable
fun CycleAdjusterCard(
    modifier: Modifier = Modifier,
    cycleConfig: CycleConfig,
    cycleStatus: CycleStatus,
    colors: ThemeColors,
    onUpdateCycleConfig: (isEnabled: Boolean, containerMl: Int, totalCycles: Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row with clean M3 Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    BoxContainerIcon(colors = colors)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Repetitive Cycle Mode",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = colors.onPrimary
                        )
                        Text(
                            text = if (cycleConfig.isEnabled) "Plan intake in glass cycles" else "Free logging mode",
                            fontSize = 12.sp,
                            color = colors.onPrimary.copy(alpha = 0.6f)
                        )
                    }
                }
                
                Switch(
                    checked = cycleConfig.isEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateCycleConfig(enabled, cycleConfig.containerMl, cycleConfig.totalCycles)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.primary,
                        checkedBorderColor = Color.Transparent,
                        uncheckedThumbColor = colors.onPrimary.copy(alpha = 0.5f),
                        uncheckedTrackColor = colors.waterLight,
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }

            AnimatedVisibility(
                visible = cycleConfig.isEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress Status Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.waterLight.copy(alpha = 0.6f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Glasses Completed:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onPrimary.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "${cycleStatus.completedCycles} / ${cycleStatus.totalCycles} (${cycleConfig.containerMl}ml each)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.waterDeep
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Glass Capacity Selector Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Glass Size (ml):",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onPrimary
                        )

                        ProfessionalStepperControl(
                            valueText = "${cycleConfig.containerMl}ml",
                            colors = colors,
                            onDecrease = {
                                val newMl = (cycleConfig.containerMl - 50).coerceAtLeast(100)
                                onUpdateCycleConfig(true, newMl, cycleConfig.totalCycles)
                            },
                            onIncrease = {
                                val newMl = (cycleConfig.containerMl + 50).coerceAtMost(1000)
                                onUpdateCycleConfig(true, newMl, cycleConfig.totalCycles)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Glasses Count Selector Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Target Glasses / Day:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onPrimary
                        )

                        ProfessionalStepperControl(
                            valueText = "${cycleConfig.totalCycles}",
                            colors = colors,
                            onDecrease = {
                                val newCycles = (cycleConfig.totalCycles - 1).coerceAtLeast(1)
                                onUpdateCycleConfig(true, cycleConfig.containerMl, newCycles)
                            },
                            onIncrease = {
                                val newCycles = (cycleConfig.totalCycles + 1).coerceAtMost(30)
                                onUpdateCycleConfig(true, newCycles, cycleConfig.totalCycles)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfessionalStepperControl(
    valueText: String,
    colors: ThemeColors,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.waterLight.copy(alpha = 0.5f))
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        IconButton(
            onClick = onDecrease,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(colors.surface)
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease",
                tint = colors.waterDeep,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = valueText,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.onPrimary,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        IconButton(
            onClick = onIncrease,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(colors.surface)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase",
                tint = colors.waterDeep,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun BoxContainerIcon(colors: ThemeColors) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.waterLight),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.LocalDrink,
            contentDescription = null,
            tint = colors.waterDeep,
            modifier = Modifier.size(20.dp)
        )
    }
}
