package com.example.abwatertrackingapp.service.overlay

import android.annotation.SuppressLint
import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import com.example.abwatertrackingapp.WaterTrackingApp
import com.example.abwatertrackingapp.ui.MainActivity
import com.example.abwatertrackingapp.ui.theme.ABWaterTrackingAppTheme
import com.example.abwatertrackingapp.ui.theme.getThemeColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

class FloatingBubbleService : Service() {

    private lateinit var windowManager: WindowManager
    private var bubbleView: ComposeView? = null
    private var expandedView: ComposeView? = null

    private lateinit var bubbleParams: WindowManager.LayoutParams
    private lateinit var expandedParams: WindowManager.LayoutParams

    private var isExpanded = false
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForeground(NOTIFICATION_ID, createForegroundNotification())
        createFloatingBubbleView()
    }

    private fun createForegroundNotification(): Notification {
        val pendingIntent = Intent(this, MainActivity::class.java).let { intent ->
            android.app.PendingIntent.getActivity(
                this, 0, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
        }

        return NotificationCompat.Builder(this, WaterTrackingApp.OVERLAY_CHANNEL_ID)
            .setContentTitle("Floating Water Bubble Active")
            .setContentText("Tap the floating drop anytime to quick-log your water!")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createFloatingBubbleView() {
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        bubbleParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 300
        }

        bubbleView = ComposeView(this).apply {
            setContent {
                val repository = WaterTrackingApp.instance.repository
                val consumed by repository.todayConsumedMlFlow.collectAsState(initial = 0)
                val target by repository.dailyGoalMlFlow.collectAsState(initial = 2000)
                val themeMode by repository.themeModeFlow.collectAsState(initial = com.example.abwatertrackingapp.data.local.model.ThemeMode.OCEAN_PASTEL)
                val colors = getThemeColors(themeMode)

                val percentage = if (target > 0) ((consumed.toFloat() / target.toFloat()) * 100).toInt().coerceAtMost(100) else 0

                ABWaterTrackingAppTheme(themeMode = themeMode) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.LocalDrink,
                                contentDescription = "Water Bubble",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "${percentage}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Draggable & Edge Snap Touch Listener
        bubbleView?.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var isDragging = false

            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = bubbleParams.x
                        initialY = bubbleParams.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        isDragging = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - initialTouchX).toInt()
                        val dy = (event.rawY - initialTouchY).toInt()

                        if (abs(dx) > 10 || abs(dy) > 10) {
                            isDragging = true
                        }

                        if (isDragging) {
                            bubbleParams.x = initialX + dx
                            bubbleParams.y = initialY + dy
                            windowManager.updateViewLayout(bubbleView, bubbleParams)
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!isDragging) {
                            toggleExpandedView()
                        } else {
                            val screenWidth = resources.displayMetrics.widthPixels
                            val targetX = if (bubbleParams.x < screenWidth / 2) 20 else screenWidth - 180
                            bubbleParams.x = targetX
                            windowManager.updateViewLayout(bubbleView, bubbleParams)
                        }
                        return true
                    }
                }
                return false
            }
        })

        windowManager.addView(bubbleView, bubbleParams)
    }

    private fun toggleExpandedView() {
        if (isExpanded) {
            expandedView?.let { windowManager.removeView(it) }
            expandedView = null
            isExpanded = false
        } else {
            showExpandedCard()
            isExpanded = true
        }
    }

    private fun showExpandedCard() {
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        expandedParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        expandedView = ComposeView(this).apply {
            setContent {
                val repository = WaterTrackingApp.instance.repository
                val consumed by repository.todayConsumedMlFlow.collectAsState(initial = 0)
                val target by repository.dailyGoalMlFlow.collectAsState(initial = 2000)
                val themeMode by repository.themeModeFlow.collectAsState(initial = com.example.abwatertrackingapp.data.local.model.ThemeMode.OCEAN_PASTEL)
                val colors = getThemeColors(themeMode)

                val remaining = (target - consumed).coerceAtLeast(0)
                val percentage = if (target > 0) ((consumed.toFloat() / target.toFloat()) * 100).toInt().coerceAtMost(100) else 0

                ABWaterTrackingAppTheme(themeMode = themeMode) {
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "AquaBuddy Quick Log",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = colors.onPrimary
                                )
                                IconButton(onClick = { toggleExpandedView() }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = colors.onPrimary)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "$consumed / $target ml ($percentage%)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.waterDeep
                            )

                            Text(
                                text = "$remaining ml remaining today",
                                fontSize = 13.sp,
                                color = colors.onPrimary.copy(alpha = 0.7f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Quick Log Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Button(
                                    onClick = {
                                        serviceScope.launch {
                                            repository.logWater(250)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                                ) {
                                    Text("+250 ml")
                                }

                                Button(
                                    onClick = {
                                        serviceScope.launch {
                                            repository.logWater(400)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                                ) {
                                    Text("+400 ml")
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Open Main App Button
                            Button(
                                onClick = {
                                    toggleExpandedView()
                                    val intent = Intent(this@FloatingBubbleService, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.tertiary.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = colors.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Full App", color = colors.onPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        windowManager.addView(expandedView, expandedParams)
    }

    override fun onDestroy() {
        super.onDestroy()
        bubbleView?.let { windowManager.removeView(it) }
        expandedView?.let { windowManager.removeView(it) }
    }

    companion object {
        private const val NOTIFICATION_ID = 99
    }
}
