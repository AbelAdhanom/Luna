package com.example.abwatertrackingapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abwatertrackingapp.ui.theme.ThemeColors
import kotlin.math.sin

@Composable
fun LiquidWaveBottle(
    modifier: Modifier = Modifier,
    percentage: Int,
    consumedMl: Int,
    targetMl: Int,
    colors: ThemeColors
) {
    val animatedPercentage = remember { Animatable(0f) }

    LaunchedEffect(percentage) {
        animatedPercentage.animateTo(
            targetValue = percentage.coerceIn(0, 100).toFloat() / 100f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val transition = rememberInfiniteTransition(label = "WaveTransition")
    val waveOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WaveOffset"
    )

    val bubbleY1 by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Bubble1"
    )

    Box(
        modifier = modifier.size(220.dp, 300.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val bottleCornerRadius = 36.dp.toPx()
            val strokeWidth = 8.dp.toPx()

            val bottlePath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(
                            left = strokeWidth / 2,
                            top = strokeWidth / 2,
                            right = width - strokeWidth / 2,
                            bottom = height - strokeWidth / 2
                        ),
                        cornerRadius = CornerRadius(bottleCornerRadius, bottleCornerRadius)
                    )
                )
            }

            // Draw Bottle Background
            drawPath(
                path = bottlePath,
                color = colors.waterLight.copy(alpha = 0.5f)
            )

            // Clip wave inside the bottle
            clipPath(bottlePath) {
                val fillHeight = height * animatedPercentage.value
                val waveBaseY = height - fillHeight
                val waveAmplitude = 12.dp.toPx()
                val waveFrequency = 0.02f

                // Front Wave Path
                val wavePath = Path().apply {
                    moveTo(0f, height)
                    lineTo(0f, waveBaseY)
                    var x = 0f
                    while (x <= width) {
                        val y = waveBaseY + sin(waveFrequency * x + waveOffset) * waveAmplitude
                        lineTo(x, y)
                        x += 4f
                    }
                    lineTo(width, height)
                    close()
                }

                // Back Wave Path (offset phase)
                val wavePathBack = Path().apply {
                    moveTo(0f, height)
                    lineTo(0f, waveBaseY)
                    var x = 0f
                    while (x <= width) {
                        val y = waveBaseY + sin(waveFrequency * x + waveOffset + Math.PI.toFloat()) * (waveAmplitude * 0.7f)
                        lineTo(x, y)
                        x += 4f
                    }
                    lineTo(width, height)
                    close()
                }

                // Draw Back Wave
                drawPath(
                    path = wavePathBack,
                    color = colors.waterDeep.copy(alpha = 0.5f)
                )

                // Draw Front Wave
                drawPath(
                    path = wavePath,
                    color = colors.waterDeep
                )

                // Draw Rising Bubbles if partially filled
                if (animatedPercentage.value > 0.05f) {
                    val bubbleX1 = width * 0.3f
                    val currentBubbleY1 = waveBaseY + (height - waveBaseY) * bubbleY1
                    drawCircle(
                        color = Color.White.copy(alpha = 0.6f),
                        radius = 6.dp.toPx(),
                        center = Offset(bubbleX1, currentBubbleY1)
                    )

                    val bubbleX2 = width * 0.7f
                    val currentBubbleY2 = waveBaseY + (height - waveBaseY) * ((bubbleY1 + 0.5f) % 1f)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.4f),
                        radius = 4.dp.toPx(),
                        center = Offset(bubbleX2, currentBubbleY2)
                    )
                }
            }

            // Draw Bottle Outline Border
            drawPath(
                path = bottlePath,
                color = colors.primary,
                style = Stroke(width = strokeWidth)
            )
        }

        // Overlay Text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${percentage}%",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = if (percentage > 55) Color.White else colors.onPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$consumedMl / $targetMl ml",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (percentage > 55) Color.White.copy(alpha = 0.9f) else colors.onPrimary.copy(alpha = 0.8f)
            )
        }
    }
}
