package com.example.abwatertrackingapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abwatertrackingapp.data.local.entity.WaterLogEntity
import com.example.abwatertrackingapp.ui.components.ConfettiAnimation
import com.example.abwatertrackingapp.ui.components.CycleAdjusterCard
import com.example.abwatertrackingapp.ui.components.LiquidWaveBottle
import com.example.abwatertrackingapp.ui.components.MascotView
import com.example.abwatertrackingapp.ui.components.QuickAddButtons
import com.example.abwatertrackingapp.ui.components.StreakBadge
import com.example.abwatertrackingapp.ui.theme.ThemeColors
import com.example.abwatertrackingapp.ui.theme.getThemeColors
import com.example.abwatertrackingapp.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val colors = getThemeColors(state.themeMode)

    var logToEdit by remember { mutableStateOf<WaterLogEntity?>(null) }
    var logToDelete by remember { mutableStateOf<WaterLogEntity?>(null) }

    // Auto-dismiss Undo Snackbar after exactly 5 seconds
    LaunchedEffect(state.showUndoSnackbar) {
        if (state.showUndoSnackbar) {
            delay(5000L)
            viewModel.dismissUndoSnackbar()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(12.dp)) }

            // Top Header: Mascot & Streak Badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MascotView(mood = state.mascotMood, colors = colors, modifier = Modifier.size(70.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Luna 💧",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimary
                            )
                            val headerStatus = when {
                                state.consumedMl >= state.targetMl -> "Daily Limit Reached! 🚀"
                                state.percentage >= 100 -> "Goal Reached! 🎉"
                                else -> "${state.remainingMl} ml left today"
                            }
                            Text(
                                text = headerStatus,
                                fontSize = 14.sp,
                                fontWeight = if (state.consumedMl >= state.targetMl) FontWeight.Bold else FontWeight.Normal,
                                color = if (state.consumedMl >= state.targetMl) colors.waterDeep else colors.onPrimary.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            item {
                StreakBadge(streakInfo = state.streakInfo, colors = colors)
            }

            // Central Animated Liquid Wave Water Bottle
            item {
                LiquidWaveBottle(
                    percentage = state.percentage,
                    consumedMl = state.consumedMl,
                    targetMl = state.targetMl,
                    colors = colors
                )
            }

            // Quick Add Buttons Row
            item {
                QuickAddButtons(
                    colors = colors,
                    onLogWater = { amount -> viewModel.logWater(amount) }
                )
            }

            // Repetitive Cycle Adjuster Card
            item {
                CycleAdjusterCard(
                    cycleConfig = state.cycleConfig,
                    cycleStatus = state.cycleStatus,
                    colors = colors,
                    onUpdateCycleConfig = { isEnabled, containerMl, totalCycles ->
                        viewModel.updateCycleConfig(isEnabled, containerMl, totalCycles)
                    }
                )
            }

            // Today's Drink Logs Header
            item {
                Text(
                    text = "Today's Drink History",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }

            if (state.todayLogs.isEmpty()) {
                item {
                    Text(
                        text = "No drinks logged yet today. Tap + above to log!",
                        fontSize = 14.sp,
                        color = colors.onPrimary.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(state.todayLogs, key = { it.id }) { log ->
                    WaterLogItemCard(
                        log = log,
                        colors = colors,
                        onEdit = { logToEdit = log },
                        onDelete = { logToDelete = log }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(100.dp)) }
        }

        // Confetti Celebration
        ConfettiAnimation(
            isPlaying = state.showCelebration,
            onFinished = { viewModel.dismissCelebration() }
        )

        // Custom Theme Matched Floating Undo Banner (Auto-dismisses in 5s)
        AnimatedVisibility(
            visible = state.showUndoSnackbar,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp, start = 20.dp, end = 20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.waterLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = colors.waterDeep,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Water logged!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.onPrimary
                        )
                    }

                    TextButton(
                        onClick = { viewModel.undoLastLog() }
                    ) {
                        Text(
                            text = "Undo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.waterDeep
                        )
                    }
                }
            }
        }
    }

    // Limit Reached Dialog
    if (state.showLimitReachedDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissLimitReachedDialog() },
            title = { Text("Daily Limit Reached! 🛑", fontWeight = FontWeight.Bold) },
            text = {
                Text("You have completed 100% of your daily water intake goal (${state.targetMl} / ${state.targetMl} ml). It is impossible to log more water today. Enjoy your day!")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissLimitReachedDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                ) {
                    Text("Got it!")
                }
            }
        )
    }

    // Edit Water Log Dialog
    logToEdit?.let { log ->
        EditWaterLogDialog(
            log = log,
            colors = colors,
            onDismiss = { logToEdit = null },
            onConfirm = { updatedLog ->
                viewModel.updateLog(updatedLog)
                logToEdit = null
            }
        )
    }

    // Delete Confirmation Dialog
    logToDelete?.let { log ->
        DeleteConfirmDialog(
            amountMl = log.amountMl,
            onDismiss = { logToDelete = null },
            onConfirm = {
                viewModel.deleteLog(log)
                logToDelete = null
            }
        )
    }
}

@Composable
fun WaterLogItemCard(
    log: WaterLogEntity,
    colors: ThemeColors,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val formattedTime = timeFormat.format(Date(log.timestamp))

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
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
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "+${log.amountMl} ml",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = colors.onPrimary
                    )
                    Text(
                        text = "${log.drinkType} • $formattedTime",
                        fontSize = 13.sp,
                        color = colors.onPrimary.copy(alpha = 0.6f)
                    )
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Log",
                        tint = colors.waterDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Log",
                        tint = colors.onPrimary.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EditWaterLogDialog(
    log: WaterLogEntity,
    colors: ThemeColors,
    onDismiss: () -> Unit,
    onConfirm: (updatedLog: WaterLogEntity) -> Unit
) {
    var amountText by remember { mutableStateOf(log.amountMl.toString()) }
    var drinkType by remember { mutableStateOf(log.drinkType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Drink Log ✏️", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Modify intake details below:")
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { char -> char.isDigit() } },
                    label = { Text("Amount (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = drinkType,
                    onValueChange = { drinkType = it },
                    label = { Text("Drink Type (e.g. Water, Tea, Coffee)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toIntOrNull() ?: log.amountMl
                    onConfirm(log.copy(amountMl = amount, drinkType = drinkType))
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DeleteConfirmDialog(
    amountMl: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Log? 🗑️", fontWeight = FontWeight.Bold) },
        text = {
            Text("Are you sure you want to delete this drink entry of +${amountMl} ml?")
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFFE53935))
            ) {
                Text("Delete", color = androidx.compose.ui.graphics.Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
