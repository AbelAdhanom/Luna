package com.example.abwatertrackingapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.abwatertrackingapp.data.local.model.MascotMood
import com.example.abwatertrackingapp.ui.theme.ThemeColors

@Composable
fun MascotView(
    modifier: Modifier = Modifier,
    mood: MascotMood,
    colors: ThemeColors
) {
    val transition = rememberInfiniteTransition(label = "MascotBounce")
    val bounceY by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (mood == MascotMood.CELEBRATING) -14f else -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (mood == MascotMood.CELEBRATING) 400 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BounceY"
    )

    Box(
        modifier = modifier
            .size(100.dp)
            .offset(y = bounceY.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val w = size.width
            val h = size.height

            // Water droplet main body path
            val dropPath = Path().apply {
                moveTo(w * 0.5f, h * 0.08f)
                cubicTo(
                    w * 0.85f, h * 0.45f,
                    w * 0.95f, h * 0.72f,
                    w * 0.5f, h * 0.94f
                )
                cubicTo(
                    w * 0.05f, h * 0.72f,
                    w * 0.15f, h * 0.45f,
                    w * 0.5f, h * 0.08f
                )
                close()
            }

            // Draw droplet body
            drawPath(
                path = dropPath,
                color = colors.primary
            )

            // Shiny highlight
            val highlightPath = Path().apply {
                moveTo(w * 0.38f, h * 0.22f)
                cubicTo(
                    w * 0.25f, h * 0.42f,
                    w * 0.25f, h * 0.55f,
                    w * 0.28f, h * 0.65f
                )
            }
            drawPath(
                path = highlightPath,
                color = Color.White.copy(alpha = 0.6f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw Face Elements based on Mood
            val eyeY = h * 0.58f
            val leftEyeX = w * 0.38f
            val rightEyeX = w * 0.62f
            val eyeRadius = 4.5.dp.toPx()

            when (mood) {
                MascotMood.THIRSTY -> {
                    // Drooping sad eyes
                    drawCircle(color = Color(0xFF2C3E50), radius = eyeRadius, center = Offset(leftEyeX, eyeY))
                    drawCircle(color = Color(0xFF2C3E50), radius = eyeRadius, center = Offset(rightEyeX, eyeY))

                    // Sad mouth arc
                    val mouthPath = Path().apply {
                        moveTo(w * 0.4f, h * 0.75f)
                        quadraticTo(w * 0.5f, h * 0.68f, w * 0.6f, h * 0.75f)
                    }
                    drawPath(
                        path = mouthPath,
                        color = Color(0xFF2C3E50),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Sweat drop on head
                    val sweatPath = Path().apply {
                        moveTo(w * 0.78f, h * 0.28f)
                        cubicTo(w * 0.84f, h * 0.36f, w * 0.84f, h * 0.42f, w * 0.78f, h * 0.45f)
                        cubicTo(w * 0.72f, h * 0.42f, w * 0.72f, h * 0.36f, w * 0.78f, h * 0.28f)
                    }
                    drawPath(path = sweatPath, color = Color(0xFF4FC3F7))
                }

                MascotMood.NEUTRAL -> {
                    // Cute round eyes
                    drawCircle(color = Color(0xFF2C3E50), radius = eyeRadius, center = Offset(leftEyeX, eyeY))
                    drawCircle(color = Color(0xFF2C3E50), radius = eyeRadius, center = Offset(rightEyeX, eyeY))
                    // Eye catchlights
                    drawCircle(color = Color.White, radius = 1.5.dp.toPx(), center = Offset(leftEyeX - 1.5.dp.toPx(), eyeY - 1.5.dp.toPx()))
                    drawCircle(color = Color.White, radius = 1.5.dp.toPx(), center = Offset(rightEyeX - 1.5.dp.toPx(), eyeY - 1.5.dp.toPx()))

                    // Small smile
                    val mouthPath = Path().apply {
                        moveTo(w * 0.42f, h * 0.70f)
                        quadraticTo(w * 0.5f, h * 0.75f, w * 0.58f, h * 0.70f)
                    }
                    drawPath(
                        path = mouthPath,
                        color = Color(0xFF2C3E50),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                MascotMood.HAPPY -> {
                    // Happy eyes (curved arches)
                    val leftEyePath = Path().apply {
                        moveTo(leftEyeX - 5.dp.toPx(), eyeY)
                        quadraticTo(leftEyeX, eyeY - 6.dp.toPx(), leftEyeX + 5.dp.toPx(), eyeY)
                    }
                    val rightEyePath = Path().apply {
                        moveTo(rightEyeX - 5.dp.toPx(), eyeY)
                        quadraticTo(rightEyeX, eyeY - 6.dp.toPx(), rightEyeX + 5.dp.toPx(), eyeY)
                    }
                    drawPath(path = leftEyePath, color = Color(0xFF2C3E50), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                    drawPath(path = rightEyePath, color = Color(0xFF2C3E50), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

                    // Pink blush cheeks
                    drawCircle(color = Color(0xFFFF8A80).copy(alpha = 0.6f), radius = 6.dp.toPx(), center = Offset(leftEyeX - 6.dp.toPx(), eyeY + 6.dp.toPx()))
                    drawCircle(color = Color(0xFFFF8A80).copy(alpha = 0.6f), radius = 6.dp.toPx(), center = Offset(rightEyeX + 6.dp.toPx(), eyeY + 6.dp.toPx()))

                    // Big open happy smile
                    val mouthPath = Path().apply {
                        moveTo(w * 0.38f, h * 0.68f)
                        quadraticTo(w * 0.5f, h * 0.80f, w * 0.62f, h * 0.68f)
                        close()
                    }
                    drawPath(path = mouthPath, color = Color(0xFF2C3E50))
                }

                MascotMood.CELEBRATING -> {
                    // Star / twinkling eyes
                    drawCircle(color = Color(0xFF2C3E50), radius = eyeRadius + 1.dp.toPx(), center = Offset(leftEyeX, eyeY))
                    drawCircle(color = Color(0xFF2C3E50), radius = eyeRadius + 1.dp.toPx(), center = Offset(rightEyeX, eyeY))
                    drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(leftEyeX - 1.5.dp.toPx(), eyeY - 1.5.dp.toPx()))
                    drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(rightEyeX - 1.5.dp.toPx(), eyeY - 1.5.dp.toPx()))

                    // Blushing cheeks
                    drawCircle(color = Color(0xFFFF5252).copy(alpha = 0.7f), radius = 7.dp.toPx(), center = Offset(leftEyeX - 7.dp.toPx(), eyeY + 6.dp.toPx()))
                    drawCircle(color = Color(0xFFFF5252).copy(alpha = 0.7f), radius = 7.dp.toPx(), center = Offset(rightEyeX + 7.dp.toPx(), eyeY + 6.dp.toPx()))

                    // Big joyful smile
                    val mouthPath = Path().apply {
                        moveTo(w * 0.36f, h * 0.66f)
                        quadraticTo(w * 0.5f, h * 0.82f, w * 0.64f, h * 0.66f)
                        close()
                    }
                    drawPath(path = mouthPath, color = Color(0xFF2C3E50))

                    // Party Hat on head!
                    val partyHatPath = Path().apply {
                        moveTo(w * 0.5f, h * 0.02f) // Tip
                        lineTo(w * 0.38f, h * 0.18f)
                        lineTo(w * 0.62f, h * 0.18f)
                        close()
                    }
                    drawPath(path = partyHatPath, color = Color(0xFFFFB300))
                    drawCircle(color = Color(0xFFFF4081), radius = 3.5.dp.toPx(), center = Offset(w * 0.5f, h * 0.02f))
                }
            }
        }
    }
}
