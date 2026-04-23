package com.example.kmp.screens

import androidx.compose.foundation.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmp.LightingViewModel
import com.example.kmp.Screen
import com.example.kmp.theme.*
import com.example.kmp.ui.GlassCard
import com.example.kmp.ui.LuminaBackground

@Composable
fun SettingsScreen(vm: LightingViewModel) {
    LuminaBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // ---- Top bar ----
            Row(
                modifier              = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ElevatedSurface)
                        .clickable { vm.navigateTo(Screen.DASHBOARD) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("←", fontSize = 20.sp, color = TextPrimary)
                }

                Text(
                    "Settings",
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary
                )

                Spacer(Modifier.width(40.dp)) // balance
            }

            Spacer(Modifier.height(8.dp))

            // ---- App Section ----
            SettingsSectionHeader("Application")
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(4.dp)) {
                    ToggleRow(
                        icon        = "🚀",
                        title       = "Launch at Startup",
                        subtitle    = "Start Lumina when your device boots",
                        checked     = vm.startupEnabled,
                        onToggle    = { vm.startupEnabled = it }
                    )
                    SettingsDivider()
                    ToggleRow(
                        icon        = "🔔",
                        title       = "Notifications",
                        subtitle    = "Alert on profile switch or device connect",
                        checked     = vm.notifyEnabled,
                        onToggle    = { vm.notifyEnabled = it }
                    )
                    SettingsDivider()
                    ToggleRow(
                        icon        = "🔗",
                        title       = "Cloud Sync",
                        subtitle    = "Sync profiles across devices",
                        checked     = vm.syncEnabled,
                        onToggle    = { vm.syncEnabled = it }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ---- Device ----
            SettingsSectionHeader("Device")
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(4.dp)) {
                    NavRow(
                        icon = "⌨", 
                        title = "Keyboard Model", 
                        value = vm.connectedDevice?.name ?: "None"
                    )
                    SettingsDivider()
                    val connString = if (vm.connectionState == com.example.kmp.keyboard.ConnectionState.CONNECTED) {
                        "${vm.connectedDevice?.connectionType ?: "Unknown"} — Connected"
                    } else {
                        "Disconnected"
                    }
                    NavRow(icon = "📡", title = "Connection", value = connString)
                    SettingsDivider()
                    NavRow(icon = "⚡", title = "Firmware", value = "v3.1.2")
                    SettingsDivider()
                    NavRow(icon = "🔄", title = "Check for Updates", value = "")
                }
            }

            Spacer(Modifier.height(24.dp))

            // ---- Profiles section ----
            SettingsSectionHeader("Profiles")
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(4.dp)) {
                    vm.profiles.forEachIndexed { index, profile ->
                        ProfileRow(
                            name     = profile,
                            isActive = profile == vm.activeProfile,
                            onClick  = { vm.selectProfile(profile) }
                        )
                        if (index < vm.profiles.lastIndex) SettingsDivider()
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ---- Appearance ----
            SettingsSectionHeader("Appearance")
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(4.dp)) {
                    NavRow(icon = "🎨", title = "App Theme", value = "Dark Cyber")
                    SettingsDivider()
                    NavRow(icon = "🔤", title = "Language", value = "English")
                }
            }

            Spacer(Modifier.height(24.dp))

            // ---- About ----
            SettingsSectionHeader("About")
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(4.dp)) {
                    NavRow(icon = "ℹ", title = "Version", value = "1.0.0")
                    SettingsDivider()
                    NavRow(icon = "📜", title = "Privacy Policy", value = "")
                    SettingsDivider()
                    NavRow(icon = "⭐", title = "Rate Lumina", value = "")
                    SettingsDivider()
                    NavRow(icon = "📧", title = "Contact Support", value = "")
                }
            }

            Spacer(Modifier.height(24.dp))

            // ---- Reset button ----
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Button(
                    onClick = { vm.resetSettings() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3D1010),
                        contentColor   = Color(0xFFFF5252)
                    )
                ) {
                    Text("Reset All Settings", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sub-components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text      = title.uppercase(),
        fontSize  = 11.sp,
        fontWeight = FontWeight.Bold,
        color     = NeonCyan,
        letterSpacing = 2.sp,
        modifier  = Modifier.padding(start = 24.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier  = Modifier.padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color     = BorderColor
    )
}

@Composable
private fun ToggleRow(
    icon:     String,
    title:    String,
    subtitle: String,
    checked:  Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElevatedSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 18.sp)
            }
            Column {
                Text(title, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                Text(subtitle, fontSize = 11.sp, color = TextMuted)
            }
        }
        Switch(
            checked         = checked,
            onCheckedChange = onToggle,
            colors          = SwitchDefaults.colors(
                checkedThumbColor   = NightBlack,
                checkedTrackColor   = NeonCyan,
                uncheckedTrackColor = BorderColor
            )
        )
    }
}

@Composable
private fun NavRow(icon: String, title: String, value: String) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElevatedSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 18.sp)
            }
            Text(title, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (value.isNotEmpty()) {
                Text(value, fontSize = 13.sp, color = TextSecondary)
            }
            Text("›", fontSize = 18.sp, color = TextMuted)
        }
    }
}

@Composable
private fun ProfileRow(name: String, isActive: Boolean, onClick: () -> Unit) {
    Row(
        modifier              = Modifier.fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive)
                            Brush.linearGradient(listOf(NeonCyan, NeonPurple))
                        else
                            Brush.linearGradient(listOf(ElevatedSurface, ElevatedSurface))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    name.first().toString(),
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color      = if (isActive) NightBlack else TextSecondary
                )
            }
            Text(
                name,
                fontSize   = 14.sp,
                color      = if (isActive) TextPrimary else TextSecondary,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
            )
        }
        if (isActive) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(NeonCyan.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Active", fontSize = 11.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
            }
        }
    }
}
