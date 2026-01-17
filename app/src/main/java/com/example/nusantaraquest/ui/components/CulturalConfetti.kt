package com.example.nusantaraquest.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun CulturalConfetti() {
    val config = LocalConfiguration.current
    val screenWidth = config.screenWidthDp
    val screenHeight = config.screenHeightDp

    val particles = remember { List(20) { Random.nextInt(0, screenWidth) } }

    Box(modifier = Modifier.fillMaxSize()) {
        particles.forEach { xPos ->
            Particle(xPos = xPos, screenHeight = screenHeight)
        }
    }
}

@Composable
fun Particle(xPos: Int, screenHeight: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "falling")
    val duration = Random.nextInt(2000, 4000)
    val delay = Random.nextInt(0, 1000)

    val yOffset by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = screenHeight.toFloat() + 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, delayMillis = delay, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "y"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "rotation"
    )

    val item = remember { if (Random.nextBoolean()) "🌸" else "🟡" }

    Text(
        text = item,
        fontSize = 20.sp,
        modifier = Modifier
            .offset(x = xPos.dp, y = yOffset.dp)
            .alpha(if (yOffset > screenHeight - 100) 0f else 1f)
    )
}