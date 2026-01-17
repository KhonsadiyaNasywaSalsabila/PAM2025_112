package com.example.nusantaraquest.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SonarAnimation(
    modifier: Modifier = Modifier,
    distance: Double, // dalam meter
    isNight: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sonar")

    // Warna berubah berdasarkan jarak
    val sonarColor = when {
        distance <= 50 -> Color(0xFF4CAF50) // Hijau (Sampai)
        distance <= 200 -> Color(0xFFFFC107) // Kuning (Dekat)
        else -> if (isNight) Color(0xFFD500F9) else Color(0xFFF44336) // Ungu Malam / Merah Siang
    }

    // Kecepatan denyut lebih cepat jika jarak dekat
    val duration = when {
        distance <= 50 -> 800
        distance <= 200 -> 1500
        else -> 2500
    }

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "progress"
    )

    Canvas(modifier = modifier.size(100.dp)) {
        val radius = size.minDimension / 2

        // Lingkaran Sonar 1
        drawCircle(
            color = sonarColor,
            radius = radius * progress,
            style = Stroke(width = 4f),
            alpha = 1f - progress
        )

        // Lingkaran Sonar 2 (Delay)
        if (progress > 0.5f) {
            drawCircle(
                color = sonarColor,
                radius = radius * (progress - 0.5f) * 2f,
                style = Stroke(width = 2f),
                alpha = 1f - (progress - 0.5f) * 2f
            )
        }
    }
}