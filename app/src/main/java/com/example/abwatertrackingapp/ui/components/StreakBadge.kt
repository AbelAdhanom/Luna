package com.example.abwatertrackingapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abwatertrackingapp.domain.usecase.StreakInfo
import com.example.abwatertrackingapp.ui.theme.StreakFire
import com.example.abwatertrackingapp.ui.theme.StreakGold
import com.example.abwatertrackingapp.ui.theme.ThemeColors

@Composable
fun StreakBadge(
    modifier: Modifier = Modifier,
    streakInfo: StreakInfo,
    colors: ThemeColors
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        // Current Streak Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(StreakFire.copy(alpha = 0.15f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = "Current Streak",
                tint = StreakFire,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${streakInfo.currentStreak} Day Streak",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = StreakFire
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Best Record Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(StreakGold.copy(alpha = 0.15f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Best Streak Record",
                tint = StreakGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Best: ${streakInfo.highestStreak}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = StreakGold
            )
        }
    }
}
