package com.example.ui.components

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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

private data class Particle(
    val x: Float,
    val initialY: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val rotationSpeed: Float
)

@Composable
fun ConfettiEffect(
    modifier: Modifier = Modifier,
    particleCount: Int = 45
) {
    val progress = remember { Animatable(0f) }

    val colors = listOf(
        Color(0xFFFFD700), // Gold
        Color(0xFFFF4081), // Pink
        Color(0xFF00E676), // Green
        Color(0xFF00B0FF), // Blue
        Color(0xFFFF9100), // Orange
        Color(0xFF7C4DFF)  // Purple
    )

    val particles = remember {
        List(particleCount) {
            Particle(
                x = Random.nextFloat(),
                initialY = -0.1f - Random.nextFloat() * 0.3f,
                speed = 0.8f + Random.nextFloat() * 0.6f,
                size = 12f + Random.nextFloat() * 16f,
                color = colors[Random.nextInt(colors.size)],
                rotationSpeed = Random.nextFloat() * 360f
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
    }

    if (progress.value < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            particles.forEach { particle ->
                val currentY = (particle.initialY + (progress.value * particle.speed * 1.5f)) * canvasHeight
                val currentX = (particle.x + kotlin.math.sin((progress.value * 6f + particle.x * 10f).toDouble()).toFloat() * 0.05f) * canvasWidth

                if (currentY in 0f..canvasHeight) {
                    drawRect(
                        color = particle.color,
                        topLeft = Offset(currentX, currentY),
                        size = Size(particle.size, particle.size * 0.6f)
                    )
                }
            }
        }
    }
}
