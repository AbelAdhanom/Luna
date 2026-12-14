package com.example.abwatertrackingapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private data class ConfettiParticle(
    val xRatio: Float,
    val speedY: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun ConfettiAnimation(
    modifier: Modifier = Modifier,
    isPlaying: Boolean,
    onFinished: () -> Unit = {}
) {
    if (!isPlaying) return

    val progress = remember { Animatable(0f) }

    val particles = remember {
        val colors = listOf(
            Color(0xFFFF4081), Color(0xFFFFB300), Color(0xFF00E676),
            Color(0xFF29B6F6), Color(0xFFAB47BC), Color(0xFFFF7043)
        )
        List(50) {
            ConfettiParticle(
                xRatio = Random.nextFloat(),
                speedY = Random.nextFloat() * 0.8f + 0.4f,
                radius = Random.nextFloat() * 6f + 4f,
                color = colors[Random.nextInt(colors.size)]
            )
        }
    }

    LaunchedEffect(isPlaying) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2500, easing = LinearEasing)
        )
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        particles.forEach { particle ->
            val x = particle.xRatio * width
            val currentY = (progress.value * particle.speedY * height * 1.2f) - (height * 0.1f)

            if (currentY <= height) {
                drawCircle(
                    color = particle.color.copy(alpha = (1f - progress.value).coerceIn(0f, 1f)),
                    radius = particle.radius,
                    center = Offset(x, currentY)
                )
            }
        }
    }
}
