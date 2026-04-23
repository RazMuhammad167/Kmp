package com.example.kmp.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmp.LightingViewModel
import com.example.kmp.theme.*

// ---- Onboarding page data ----
private data class OnboardingPage(
    val emoji:       String,
    val title:       String,
    val subtitle:    String,
    val accentColor: Color,
    val bgGradient:  List<Color>,
)

private val pages = listOf(
    OnboardingPage(
        emoji       = "🌈",
        title       = "16.8 Million Colors",
        subtitle    = "Pick from the full RGB spectrum and paint every single key exactly the way you imagine.",
        accentColor = NeonCyan,
        bgGradient  = listOf(Color(0xFF081A28), NightBlack),
    ),
    OnboardingPage(
        emoji       = "⚡",
        title       = "8 Dynamic Effects",
        subtitle    = "From calm breathing to explosive waves — choose an effect that matches your vibe.",
        accentColor = NeonPurple,
        bgGradient  = listOf(Color(0xFF130A28), NightBlack),
    ),
    OnboardingPage(
        emoji       = "🎮",
        title       = "Profile Manager",
        subtitle    = "Save unlimited profiles. Switch between Gaming, Work, and Movie modes in one tap.",
        accentColor = NeonPink,
        bgGradient  = listOf(Color(0xFF28081A), NightBlack),
    ),
)

@Composable
fun OnboardingScreen(vm: LightingViewModel) {
    val page = pages[vm.onboardingPage]
    val total = pages.size

    val infiniteTransition = rememberInfiniteTransition()
    val floatY by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue  = 12f,
        animationSpec = infiniteRepeatable(
            animation  = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(colors = page.bgGradient, radius = 1600f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(40.dp))

            // Floating icon
            Box(
                modifier = Modifier
                    .offset(y = floatY.dp)
                    .size(150.dp)
                    .clip(RoundedCornerShape(36.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                page.accentColor.copy(alpha = 0.25f),
                                page.accentColor.copy(alpha = 0.08f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Glow behind emoji
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    page.accentColor.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Text(text = page.emoji, fontSize = 72.sp)
            }

            // Text block
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text       = page.title,
                    fontSize   = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary,
                    textAlign  = TextAlign.Center,
                    lineHeight = 36.sp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text      = page.subtitle,
                    fontSize  = 15.sp,
                    color     = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }

            // Bottom controls
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Page dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(total) { index ->
                        val isActive = index == vm.onboardingPage
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (isActive) 28.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) page.accentColor else TextMuted
                                )
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))

                // Next / Get Started button
                Button(
                    onClick = { vm.nextOnboardingPage(total) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = page.accentColor,
                        contentColor   = NightBlack
                    )
                ) {
                    Text(
                        text       = if (vm.onboardingPage == total - 1) "Get Started" else "Next",
                        fontSize   = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (vm.onboardingPage < total - 1) {
                    Spacer(Modifier.height(16.dp))
                    TextButton(onClick = { vm.nextOnboardingPage(total) }) {
                        Text("Skip", color = TextMuted, fontSize = 14.sp)
                    }
                } else {
                    Spacer(Modifier.height(16.dp))
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
