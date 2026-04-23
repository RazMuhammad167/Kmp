package com.example.kmp.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmp.LightingViewModel
import com.example.kmp.Screen
import com.example.kmp.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(vm: LightingViewModel) {
    // Animate logo scale and glow ring
    val infiniteTransition = rememberInfiniteTransition()
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue  = 1.08f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue  = 0.7f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Navigate after 2.4 s
    LaunchedEffect(Unit) {
        delay(2400)
        vm.navigateTo(Screen.ONBOARDING)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF081220), NightBlack),
                    radius = 1600f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Outer glow ring
        Box(
            modifier = Modifier
                .size(220.dp)
                .scale(pulse)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = ringAlpha * 0.5f),
                            NeonPurple.copy(alpha = ringAlpha * 0.3f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Logo container
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Icon circle
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(NeonCyan, NeonPurple)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text      = "⌨",
                    fontSize  = 52.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text       = "LUMINA",
                fontSize   = 38.sp,
                fontWeight = FontWeight.Black,
                color      = TextPrimary,
                letterSpacing = 8.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text      = "Keyboard Lighting",
                fontSize  = 14.sp,
                color     = NeonCyan,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(60.dp))

            // Loading dots
            LoadingDots()
        }
    }
}

@Composable
private fun LoadingDots() {
    val infiniteTransition = rememberInfiniteTransition()
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0, 200, 400).forEach { delayMs ->
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.2f,
                targetValue  = 1f,
                animationSpec = infiniteRepeatable(
                    animation   = tween(600, delayMillis = delayMs, easing = FastOutSlowInEasing),
                    repeatMode  = RepeatMode.Reverse
                )
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(NeonCyan.copy(alpha = alpha))
            )
        }
    }
}
