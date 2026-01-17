package com.example.nusantaraquest.ui.gameplay.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.delay

@Composable
fun FloatingXpAnimation(
    amount: Int,
    onAnimationFinished: () -> Unit
) {
    // State untuk mengontrol perpindahan (Y) dan transparansi (Alpha)
    val animatedY = remember { Animatable(0f) }
    val animatedAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Jalankan dua animasi secara bersamaan
        val animationJob = async {
            animatedY.animateTo(
                targetValue = -100f, // Melayang ke atas sejauh 100px
                animationSpec = tween(durationMillis = 1000, easing = LinearOutSlowInEasing)
            )
        }
        val alphaJob = async {
            delay(500) // Mulai menghilang setelah setengah jalan
            animatedAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 500)
            )
        }

        // Tunggu selesai lalu hapus komponen
        delay(1000)
        onAnimationFinished()
    }

    Text(
        text = "-$amount XP",
        color = Color.Red,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .offset(y = animatedY.value.dp)
            .alpha(animatedAlpha.value)
    )
}