package com.example.kmp.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.kmp.theme.*

/** Frosted glass card with neon edge glow */
@androidx.compose.runtime.Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glowColor: Color = NeonCyan,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ElevatedSurface.copy(alpha = 0.85f),
                        CardSurface.copy(alpha = 0.92f)
                    )
                )
            )
            .then(
                Modifier.background(
                    Brush.linearGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
            )
            .padding(1.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ElevatedSurface.copy(alpha = 0.9f),
                            CardSurface.copy(alpha = 0.95f)
                        )
                    )
                ),
            content = content
        )
    }
}

/** Animated neon glow dot / badge */
@Composable
fun NeonGlowDot(
    color: Color,
    size: Dp = 10.dp,
) {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

/** Simple gradient background */
@Composable
fun LuminaBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors  = listOf(Color(0xFF0D1A2D), NightBlack),
                    radius  = 1400f
                )
            ),
        content = content
    )
}
