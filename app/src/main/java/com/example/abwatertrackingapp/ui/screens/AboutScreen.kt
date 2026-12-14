package com.example.abwatertrackingapp.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abwatertrackingapp.data.local.model.MascotMood
import com.example.abwatertrackingapp.ui.components.MascotView
import com.example.abwatertrackingapp.ui.theme.getThemeColors
import com.example.abwatertrackingapp.ui.viewmodel.MainViewModel

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel,
    onBack: () -> Unit
) {
    val mainState by mainViewModel.uiState.collectAsState()
    val colors = getThemeColors(mainState.themeMode)

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(12.dp)) }

            // Top Bar with Back Arrow
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "About Luna 💧",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary
                    )
                }
            }

            // Developer Card
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MascotView(mood = MascotMood.HAPPY, colors = colors, modifier = Modifier.size(80.dp))
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Luna Hydration Tracker",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimary
                        )
                        Text(
                            text = "Version 12.0 • Built with Kotlin & Jetpack Compose",
                            fontSize = 12.sp,
                            color = colors.onPrimary.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.waterLight)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = colors.waterDeep,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Developer",
                                        fontSize = 12.sp,
                                        color = colors.onPrimary.copy(alpha = 0.6f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Abel Adhanom Hailu",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.waterDeep
                                )
                            }
                        }
                    }
                }
            }

            // App Description Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "App Overview",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Luna is a native Android application engineered for offline hydration tracking. It offers an expressive user interface with sloshing water physics, custom theme palettes, goal calculation algorithms, and zero network dependency.",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = colors.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Functionalities Breakdown Header
            item {
                Text(
                    text = "Key Functionalities & Features",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                FeatureDetailCard(
                    icon = Icons.Default.Security,
                    title = "100% Strict Offline Privacy",
                    description = "No cloud servers, accounts, analytics, or network permissions required. All data is saved 100% locally on your device via Room SQLite.",
                    colors = colors
                )
            }

            item {
                FeatureDetailCard(
                    icon = Icons.Default.WaterDrop,
                    title = "Liquid Wave Bottle & Mascot Moods",
                    description = "Features an animated sloshing wave filling bottle and Dropito, an expressive water-drop mascot whose mood evolves with your intake progress.",
                    colors = colors
                )
            }

            item {
                FeatureDetailCard(
                    icon = Icons.Default.LocalDrink,
                    title = "Repetitive Cycle Planner & Smart Calculator",
                    description = "Plan hydration in glass cycles (e.g. 250ml × 8 = 2,000ml) or calculate personalized intake targets using your body weight and activity levels.",
                    colors = colors
                )
            }

            item {
                FeatureDetailCard(
                    icon = Icons.Default.Download,
                    title = "Offline Excel Spreadsheet Backup",
                    description = "Export and restore your complete hydration history directly to and from Excel (.csv) spreadsheets via Android Storage Access Framework.",
                    colors = colors
                )
            }

            item {
                FeatureDetailCard(
                    icon = Icons.Default.Notifications,
                    title = "Smart Offline Reminders & Status Tile",
                    description = "Gentle local alerts respecting quiet hours (08:00 to 22:00) with interactive notification quick-log action buttons and status bar tile.",
                    colors = colors
                )
            }

            item {
                FeatureDetailCard(
                    icon = Icons.Default.CalendarMonth,
                    title = "Interactive Monthly Calendar",
                    description = "Review past dates with water fill intensity rings, track consecutive streak records, and edit or review detailed drink logs.",
                    colors = colors
                )
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun FeatureDetailCard(
    icon: ImageVector,
    title: String,
    description: String,
    colors: com.example.abwatertrackingapp.ui.theme.ThemeColors
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.waterLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.waterDeep,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.onPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.onPrimary.copy(alpha = 0.7f)
                )
            }
        }
    }
}
