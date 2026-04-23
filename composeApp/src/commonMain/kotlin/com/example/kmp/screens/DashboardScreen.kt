package com.example.kmp.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
import androidx.compose.ui.window.Dialog
import com.example.kmp.LightingEffect
import com.example.kmp.LightingViewModel
import com.example.kmp.Screen
import com.example.kmp.keyboard.ConnectionState
import com.example.kmp.theme.*
import androidx.compose.ui.draw.blur
import com.example.kmp.ui.GlassCard
import com.example.kmp.ui.LuminaBackground
import com.example.kmp.ui.NeonGlowDot

@Composable
fun DashboardScreen(vm: LightingViewModel) {
    var showConnectionDialog by remember { mutableStateOf(false) }

    LuminaBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // ---- Top Bar ----
            DashboardTopBar(vm, onConnectClick = { 
                showConnectionDialog = true
                if (vm.connectionState == ConnectionState.DISCONNECTED) {
                    vm.startScanning()
                }
            })

            Spacer(Modifier.height(20.dp))

            // ---- Virtual Keyboard Preview ----
            VirtualKeyboardPreview(vm)

            Spacer(Modifier.height(12.dp))
            
            var testText by remember { mutableStateOf("") }
            OutlinedTextField(
                value = testText,
                onValueChange = { 
                    if (it.length > testText.length) {
                        vm.onKeyPressed(it.last().toString())
                    } else if (it.length < testText.length) {
                        vm.onKeyPressed("⌫")
                    }
                    testText = it
                },
                placeholder = { Text("Tap here to use mobile keyboard for reactive effects...", color = TextMuted, fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = BorderColor.copy(alpha = 0.3f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = NeonCyan
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(Modifier.height(20.dp))

            // ---- Effects Selector ----
            SectionLabel("Lighting Effect")
            Spacer(Modifier.height(10.dp))
            EffectsRow(vm)

            Spacer(Modifier.height(20.dp))

            // ---- Color Picker Row ----
            SectionLabel("Color")
            Spacer(Modifier.height(10.dp))
            ColorPaletteRow(vm)

            Spacer(Modifier.height(20.dp))

            // ---- Sliders ----
            SectionLabel("Controls")
            Spacer(Modifier.height(10.dp))
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    LuminaSlider(
                        label    = "Brightness",
                        value    = vm.brightness,
                        onValueChange = vm::updateBrightness,
                        accentColor   = NeonCyan
                    )
                    Spacer(Modifier.height(20.dp))
                    LuminaSlider(
                        label    = "Speed",
                        value    = vm.effectSpeed,
                        onValueChange = vm::updateSpeed,
                        accentColor   = NeonPurple
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // ---- Profiles ----
            SectionLabel("Profiles")
            Spacer(Modifier.height(10.dp))
            ProfilesRow(vm)

            Spacer(Modifier.height(20.dp))

            // ---- Zone Per-Key ----
            ZoneSection(vm)

            Spacer(Modifier.height(32.dp))
        }

        if (showConnectionDialog) {
            ConnectionDialog(
                vm = vm,
                onDismiss = { showConnectionDialog = false }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Top Bar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun DashboardTopBar(vm: LightingViewModel, onConnectClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Column {
            Text("LUMINA", fontSize = 22.sp, fontWeight = FontWeight.Black,
                color = TextPrimary, letterSpacing = 4.sp)
            Text("Keyboard Lighting", fontSize = 12.sp, color = NeonCyan, letterSpacing = 1.5.sp)
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Active indicator
            val indicatorColor = when (vm.connectionState) {
                ConnectionState.CONNECTED -> NeonGreen
                ConnectionState.CONNECTING, ConnectionState.SCANNING -> NeonOrange
                else -> TextMuted
            }
            val indicatorText = when (vm.connectionState) {
                ConnectionState.CONNECTED -> "Connected"
                ConnectionState.CONNECTING -> "Connecting..."
                ConnectionState.SCANNING -> "Scanning..."
                else -> "Disconnected"
            }

            Row(
                modifier = Modifier.clickable { onConnectClick() }.padding(4.dp),
                verticalAlignment = Alignment.CenterVertically, 
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NeonGlowDot(indicatorColor, 8.dp)
                Text(indicatorText, fontSize = 12.sp, color = indicatorColor)
            }
            // Settings button
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(ElevatedSurface)
                    .clickable { vm.navigateTo(Screen.SETTINGS) },
                contentAlignment = Alignment.Center
            ) {
                Text("⚙", fontSize = 20.sp)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Virtual Keyboard Preview
// ─────────────────────────────────────────────────────────────────────────────
private val keyboardRows = listOf(
    listOf("ESC", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12"),
    listOf("`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "⌫"),
    listOf("TAB", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\"),
    listOf("CAPS", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "ENTER"),
    listOf("⇧", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "⇧"),
    listOf("CTRL", "⊞", "ALT", "          SPACE          ", "ALT", "FN", "CTRL"),
)

@Composable
private fun VirtualKeyboardPreview(vm: LightingViewModel) {
    val infiniteTransition = rememberInfiniteTransition()
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = RgbSpectrum.size.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing)
        )
    )

    GlassCard(
        modifier   = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        glowColor  = vm.primaryColor
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("Preview", fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
                Text(vm.selectedEffect.label, fontSize = 13.sp, color = vm.primaryColor, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    keyboardRows.forEachIndexed { rowIdx, row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            row.forEachIndexed { keyIdx, key ->
                                val keyColor = when (vm.selectedEffect) {
                                    LightingEffect.WAVE, LightingEffect.SPECTRUM -> {
                                        val idx = ((rowIdx * 3 + keyIdx) + waveOffset.toInt()) % RgbSpectrum.size
                                        RgbSpectrum[idx]
                                    }
                                    LightingEffect.STATIC, LightingEffect.BREATHING ->
                                        vm.primaryColor
                                    LightingEffect.REACTIVE -> {
                                        val isPressed = key == vm.lastPressedKey || (key.length == 1 && key.equals(vm.lastPressedKey, ignoreCase = true))
                                        if (isPressed) NeonPink else vm.primaryColor.copy(alpha = 0.2f)
                                    }
                                    LightingEffect.STARLIGHT -> {
                                        if ((rowIdx + keyIdx) % 5 == 0) NeonCyan
                                        else vm.primaryColor.copy(alpha = 0.2f)
                                    }
                                    LightingEffect.AURORA -> {
                                        RgbSpectrum[(rowIdx + keyIdx) % RgbSpectrum.size]
                                    }
                                    LightingEffect.RIPPLE -> {
                                        val isPressed = key == vm.lastPressedKey || (key.length == 1 && key.equals(vm.lastPressedKey, ignoreCase = true))
                                        if (isPressed) NeonCyan else RgbSpectrum[keyIdx % RgbSpectrum.size].copy(alpha = 0.4f)
                                    }
                                }

                                KeyCap(
                                    label    = key,
                                    color    = keyColor.copy(alpha = vm.brightness),
                                    isWide   = key.length > 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyCap(label: String, color: Color, isWide: Boolean) {
    val width = if (isWide) if (label.length > 10) 90.dp else 48.dp else 24.dp
    
    Box(contentAlignment = Alignment.Center) {
        // ---- Underglow Effect ----
        Box(
            modifier = Modifier
                .width(width)
                .height(24.dp)
                .offset(y = 2.dp)
                .blur(4.dp)
                .background(color.copy(alpha = 0.8f))
        )
        
        // ---- Main Key Cap ----
        Box(
            modifier = Modifier
                .width(width)
                .height(22.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            color.copy(alpha = 0.75f),
                            color.copy(alpha = 0.35f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text       = label,
                fontSize   = 7.sp,
                color      = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold,
                maxLines   = 1
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Effect cards row
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun EffectsRow(vm: LightingViewModel) {
    LazyRow(
        contentPadding      = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(LightingEffect.values().toList()) { effect ->
            EffectCard(
                effect    = effect,
                isActive  = effect == vm.selectedEffect,
                onClick   = { vm.selectEffect(effect) }
            )
        }
    }
}

@Composable
private fun EffectCard(effect: LightingEffect, isActive: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (isActive) 1.05f else 1f)
    val bg = if (isActive)
        Brush.linearGradient(listOf(NeonCyan.copy(0.3f), NeonPurple.copy(0.2f)))
    else
        Brush.linearGradient(listOf(ElevatedSurface, CardSurface))

    val borderColor = if (isActive) NeonCyan else BorderColor

    Box(
        modifier = Modifier
            .scale(scale)
            .width(110.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column {
            Text(effectEmoji(effect), fontSize = 24.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                text       = effect.label,
                fontSize   = 13.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                color      = if (isActive) NeonCyan else TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text     = effect.description,
                fontSize = 10.sp,
                color    = TextMuted,
                maxLines = 2
            )
        }
    }
}

private fun effectEmoji(e: LightingEffect) = when (e) {
    LightingEffect.STATIC    -> "🔲"
    LightingEffect.BREATHING -> "🫧"
    LightingEffect.WAVE      -> "🌊"
    LightingEffect.REACTIVE  -> "⚡"
    LightingEffect.STARLIGHT -> "✨"
    LightingEffect.SPECTRUM  -> "🌈"
    LightingEffect.RIPPLE    -> "💧"
    LightingEffect.AURORA    -> "🌌"
}

// ─────────────────────────────────────────────────────────────────────────────
// Color palette row
// ─────────────────────────────────────────────────────────────────────────────
private val colorPalette = listOf(
    NeonCyan, NeonPurple, NeonPink, NeonGreen, NeonOrange,
    RgbRed, RgbBlue, RgbViolet, Color.White, Color(0xFFFF6B35)
)

@Composable
private fun ColorPaletteRow(vm: LightingViewModel) {
    LazyRow(
        contentPadding        = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(colorPalette) { color ->
            val isSelected = color == vm.primaryColor
            val scale by animateFloatAsState(if (isSelected) 1.2f else 1f)
            Box(
                modifier = Modifier
                    .scale(scale)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width  = if (isSelected) 2.5.dp else 0.dp,
                        color  = Color.White,
                        shape  = CircleShape
                    )
                    .clickable { vm.updatePrimaryColor(color) }
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Slider
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun LuminaSlider(
    label:        String,
    value:        Float,
    onValueChange: (Float) -> Unit,
    accentColor:  Color
) {
    Column {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 14.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Text("${(value * 100).toInt()}%", fontSize = 14.sp, color = accentColor, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Slider(
            value          = value,
            onValueChange  = onValueChange,
            modifier       = Modifier.fillMaxWidth(),
            colors         = SliderDefaults.colors(
                thumbColor              = accentColor,
                activeTrackColor        = accentColor,
                inactiveTrackColor      = BorderColor
            )
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Profiles
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun ProfilesRow(vm: LightingViewModel) {
    LazyRow(
        contentPadding        = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(vm.profiles) { profile ->
            val isActive = profile == vm.activeProfile
            val bg = if (isActive)
                Brush.linearGradient(listOf(NeonCyan.copy(0.25f), NeonPurple.copy(0.15f)))
            else
                Brush.linearGradient(listOf(ElevatedSurface, CardSurface))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .border(
                        1.dp,
                        if (isActive) NeonCyan else BorderColor,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { vm.selectProfile(profile) }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text       = profile,
                    fontSize   = 14.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    color      = if (isActive) NeonCyan else TextSecondary
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Zone section
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun ZoneSection(vm: LightingViewModel) {
    GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Text("Per-Zone Lighting", fontSize = 15.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("Customize each keyboard zone", fontSize = 12.sp, color = TextMuted)
                }
                Switch(
                    checked         = vm.perZoneEnabled,
                    onCheckedChange = { vm.togglePerZone() },
                    colors          = SwitchDefaults.colors(
                        checkedThumbColor  = NightBlack,
                        checkedTrackColor  = NeonCyan,
                        uncheckedTrackColor = BorderColor
                    )
                )
            }

            if (vm.perZoneEnabled) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(16.dp))
                vm.zones.forEachIndexed { index, zone ->
                    Row(
                        modifier              = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(zone.name, fontSize = 14.sp, color = TextSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(RgbSpectrum) { color ->
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            1.5.dp,
                                            if (color == zone.color) Color.White else Color.Transparent,
                                            CircleShape
                                        )
                                        .clickable { vm.setZoneColor(index, color) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Helper
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun SectionLabel(text: String) {
    Text(
        text       = text,
        fontSize   = 13.sp,
        fontWeight = FontWeight.Bold,
        color      = TextSecondary,
        letterSpacing = 1.sp,
        modifier   = Modifier.padding(horizontal = 20.dp)
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Connection Dialog
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun ConnectionDialog(vm: LightingViewModel, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            glowColor = NeonCyan
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Device Connection",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))

                when (vm.connectionState) {
                    ConnectionState.SCANNING -> {
                        CircularProgressIndicator(color = NeonCyan)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Scanning for Lumina keyboards...", color = TextSecondary, fontSize = 14.sp)
                    }
                    ConnectionState.CONNECTING -> {
                        CircularProgressIndicator(color = NeonOrange)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Connecting...", color = TextSecondary, fontSize = 14.sp)
                    }
                    ConnectionState.CONNECTED -> {
                        Text(
                            text = "Connected to ${vm.connectedDevice?.name}",
                            color = NeonGreen,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { vm.disconnectDevice() },
                            colors = ButtonDefaults.buttonColors(containerColor = NightBlack),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Disconnect", color = NeonPink)
                        }
                    }
                    ConnectionState.DISCONNECTED, ConnectionState.ERROR -> {
                        if (vm.discoveredDevices.isEmpty()) {
                            Text("No devices found.", color = TextMuted, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { vm.startScanning() },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Scan Again", color = NeonCyan)
                            }
                        } else {
                            Text("Select a device to connect:", color = TextSecondary, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                vm.discoveredDevices.forEach { device ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElevatedSurface)
                                            .clickable { vm.connectDevice(device) }
                                            .padding(12.dp)
                                    ) {
                                        Column {
                                            Text(device.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                            Text("${device.connectionType} - ${device.address}", color = TextMuted, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onDismiss) {
                    Text("Close", color = TextSecondary)
                }
            }
        }
    }
}
