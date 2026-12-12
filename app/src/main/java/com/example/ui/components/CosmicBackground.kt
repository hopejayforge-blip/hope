package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private data class StarParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radius: Float,
    val speedFactor: Float,
    val alpha: Float,
    val twinklePhase: Float,
    val color: Color,
)

@Composable
fun CosmicBackground(
    dataSaver: Boolean,
    modifier: Modifier = Modifier,
) {
    val stars = remember(dataSaver) {
        val count = if (dataSaver) 34 else 88
        val rnd = Random(4207)
        val palette = listOf(
            StarlightText,
            StarlightText,
            StarlightText,
            StarlightText,
            NeonCyan,
            ElectricViolet,
            SolarGold,
        )
        List(count) { idx ->
            val color = palette[idx % palette.size]
            val depth = 0.3f + rnd.nextFloat() * 0.8f
            StarParticle(
                xFraction = rnd.nextFloat(),
                yFraction = rnd.nextFloat(),
                radius = (if (color == StarlightText) 1.4f else 2.2f) * depth,
                speedFactor = 0.03f + rnd.nextFloat() * 0.07f * depth,
                alpha = 0.30f + rnd.nextFloat() * 0.55f,
                twinklePhase = rnd.nextFloat() * (PI.toFloat() * 2f),
                color = color,
            )
        }
    }

    val phase = if (dataSaver) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "cosmic_stars")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 24000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "star_drift",
        )
        animated
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = DeepSpaceBg)

        if (!dataSaver) {
            val maxDim = max(size.width, size.height)
            val nebula1Center = Offset(size.width * 0.16f, size.height * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricViolet.copy(alpha = 0.16f),
                        ElectricViolet.copy(alpha = 0.04f),
                        Color.Transparent,
                    ),
                    center = nebula1Center,
                    radius = maxDim * 0.52f,
                ),
                center = nebula1Center,
                radius = maxDim * 0.52f,
            )

            val nebula2Center = Offset(size.width * 0.84f, size.height * 0.78f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.12f),
                        NeonCyan.copy(alpha = 0.03f),
                        Color.Transparent,
                    ),
                    center = nebula2Center,
                    radius = maxDim * 0.48f,
                ),
                center = nebula2Center,
                radius = maxDim * 0.48f,
            )
        }

        stars.forEach { star ->
            val rawY = (star.yFraction - phase * star.speedFactor * 4f) % 1f
            val yFrac = if (rawY < 0f) rawY + 1f else rawY
            val cx = star.xFraction * size.width
            val cy = yFrac * size.height
            val twinkle = if (dataSaver) {
                0.85f
            } else {
                0.72f + 0.28f * sin(star.twinklePhase + phase * PI.toFloat() * 6f)
            }
            val finalAlpha = (star.alpha * twinkle).coerceIn(0f, 1f)

            if (!dataSaver && star.color != StarlightText) {
                drawCircle(
                    color = star.color.copy(alpha = finalAlpha * 0.18f),
                    radius = star.radius * 3.1f,
                    center = Offset(cx, cy),
                )
            }
            drawCircle(
                color = star.color.copy(alpha = finalAlpha),
                radius = star.radius,
                center = Offset(cx, cy),
            )
        }
    }
}
