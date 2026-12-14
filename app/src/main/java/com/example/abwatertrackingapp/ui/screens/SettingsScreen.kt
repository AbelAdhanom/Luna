package com.example.abwatertrackingapp.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abwatertrackingapp.data.local.model.ThemeMode
import com.example.abwatertrackingapp.ui.theme.getThemeColors
import com.example.abwatertrackingapp.ui.viewmodel.MainViewModel
import com.example.abwatertrackingapp.ui.viewmodel.SettingsViewModel
import com.example.abwatertrackingapp.worker.notifications.HydrationReminderWorker
import com.example.abwatertrackingapp.worker.notifications.NotificationHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel,
    mainViewModel: MainViewModel,
    onOpenAbout: () -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val mainState by mainViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()
    val colors = getThemeColors(mainState.themeMode)

    var showGoalCalculatorDialog by remember { mutableStateOf(false) }

    var goalInputText by remember(settingsState.dailyGoalMl) {
        mutableStateOf(settingsState.dailyGoalMl.toString())
    }

    // Backup SAF Excel Export Launcher - Named luna_hydration_backup.csv
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        uri?.let { settingsViewModel.exportBackup(it) }
    }

    // Backup SAF Excel Import Launcher
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { settingsViewModel.importBackup(it) }
    }

    LaunchedEffect(settingsState.backupRestoreMessage) {
        settingsState.backupRestoreMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            settingsViewModel.clearBackupRestoreMessage()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(12.dp)) }

            item {
                Text(
                    text = "App Settings ⚙️",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Item 1: Theme Mode Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = colors.waterDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Cozy Theme Palette", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.onPrimary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        ThemeMode.entries.forEach { mode ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        settingsViewModel.setThemeMode(mode)
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (mode == settingsState.themeMode),
                                    onClick = {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        settingsViewModel.setThemeMode(mode)
                                    }
                                )
                                Text(
                                    text = mode.name.replace("_", " "),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Item 2: Direct Daily Water Goal (ml) Card (Placed directly under Cozy Theme Palette)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocalDrink, contentDescription = null, tint = colors.waterDeep)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Daily Water Goal (ml)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.onPrimary)
                        }
                        Text(
                            text = "Set your custom intake limit in ml. Changes update live.",
                            fontSize = 12.sp,
                            color = colors.onPrimary.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = goalInputText,
                                onValueChange = { newValue ->
                                    val filtered = newValue.filter { char -> char.isDigit() }
                                    goalInputText = filtered
                                    val parsed = filtered.toIntOrNull()
                                    if (parsed != null && parsed >= 500 && parsed <= 10000) {
                                        settingsViewModel.setDailyGoal(parsed)
                                    }
                                },
                                label = { Text("Target (ml)") },
                                placeholder = { Text("e.g. 2500") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    val parsed = goalInputText.toIntOrNull()
                                    if (parsed != null && parsed >= 500) {
                                        settingsViewModel.setDailyGoal(parsed)
                                        Toast.makeText(context, "Daily Goal set to ${parsed} ml!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Text("Set Goal", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // Item 3: Smart Goal Calculator Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Calculate, contentDescription = null, tint = colors.waterDeep)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Smart Intake Calculator", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.onPrimary)
                            }
                            Text(text = "Calculate goal based on weight & activity", fontSize = 12.sp, color = colors.onPrimary.copy(alpha = 0.7f))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                showGoalCalculatorDialog = true
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                        ) {
                            Text("Calculate", maxLines = 1, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Item 4: Smart Offline Notifications & Reminders Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = colors.waterDeep)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Offline Reminders 🔔", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.onPrimary)
                            }

                            Switch(
                                checked = settingsState.remindersEnabled,
                                onCheckedChange = { enabled ->
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    settingsViewModel.setRemindersEnabled(enabled)
                                    if (enabled) {
                                        HydrationReminderWorker.scheduleReminders(context, settingsState.reminderIntervalMins)
                                    } else {
                                        HydrationReminderWorker.cancelReminders(context)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.primary
                                )
                            )
                        }

                        Text(
                            text = "Periodic alerts with shade quick-add actions (+250ml, +400ml). Silent at night (08:00 AM – 10:00 PM active).",
                            fontSize = 12.sp,
                            color = colors.onPrimary.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )

                        if (settingsState.remindersEnabled) {
                            Text(
                                text = "Reminder Interval:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            val intervals = listOf(
                                "1 Hour" to 60,
                                "2 Hours" to 120,
                                "3 Hours" to 180,
                                "6 Hours" to 360,
                                "9 Hours" to 540
                            )

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                intervals.forEach { (label, mins) ->
                                    val isSelected = settingsState.reminderIntervalMins == mins
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            settingsViewModel.setReminderSchedule(mins, settingsState.reminderStartTime, settingsState.reminderEndTime)
                                            HydrationReminderWorker.scheduleReminders(context, mins)
                                            Toast.makeText(context, "Reminder schedule updated: $label", Toast.LENGTH_SHORT).show()
                                        },
                                        label = {
                                            Text(text = label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Professional Instant Reminder Trigger Button
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    NotificationHelper.showHydrationReminder(context, mainState.consumedMl, mainState.targetMl)
                                    Toast.makeText(context, "Hydration reminder sent to status bar shade!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.waterLight),
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = colors.waterDeep, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Send Instant Reminder", color = colors.waterDeep, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Item 5: Local SAF Excel Backup & Restore Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "100% Offline Excel Spreadsheet Backup", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.onPrimary)
                        Text(text = "Export or restore your hydration logs directly to/from an Excel spreadsheet.", fontSize = 12.sp, color = colors.onPrimary.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    exportLauncher.launch("luna_hydration_backup.csv")
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Export Excel File",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    importLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "application/vnd.ms-excel", "*/*"))
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Import Excel File",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Item 6: Dedicated About Luna Screen Launcher Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            onOpenAbout()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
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
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = colors.waterDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "About Luna 💧",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = colors.onPrimary
                                )
                                Text(
                                    text = "Developer & App Features",
                                    fontSize = 12.sp,
                                    color = colors.onPrimary.copy(alpha = 0.6f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open About Screen",
                            tint = colors.onPrimary.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showGoalCalculatorDialog) {
        SmartGoalCalculatorDialog(
            initialWeight = settingsState.weightKg,
            initialActivity = settingsState.activityMins,
            colors = colors,
            onDismiss = { showGoalCalculatorDialog = false },
            onCalculate = { weight, activity ->
                settingsViewModel.calculateAndSaveSmartGoal(weight, activity)
                showGoalCalculatorDialog = false
            }
        )
    }
}

@Composable
fun SmartGoalCalculatorDialog(
    initialWeight: Int,
    initialActivity: Int,
    colors: com.example.abwatertrackingapp.ui.theme.ThemeColors,
    onDismiss: () -> Unit,
    onCalculate: (weightKg: Int, activityMins: Int) -> Unit
) {
    var weightText by remember { mutableStateOf(initialWeight.toString()) }
    var activityText by remember { mutableStateOf(initialActivity.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Smart Water Goal Calculator 🧮", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Enter your details to calculate daily recommended intake:")
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.filter { char -> char.isDigit() } },
                    label = { Text("Weight (kg)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = activityText,
                    onValueChange = { activityText = it.filter { char -> char.isDigit() } },
                    label = { Text("Daily Workout Activity (minutes)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val weight = weightText.toIntOrNull() ?: 70
                    val activity = activityText.toIntOrNull() ?: 30
                    onCalculate(weight, activity)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
            ) {
                Text("Calculate & Set Goal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
