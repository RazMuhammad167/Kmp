package com.example.kmp.keyboard

import androidx.compose.ui.graphics.Color

// ---- Device types ----
enum class ConnectionType { USB, BLUETOOTH }

enum class ConnectionState {
    DISCONNECTED,
    SCANNING,
    CONNECTING,
    CONNECTED,
    ERROR
}

// ---- A discovered keyboard device ----
data class KeyboardDevice(
    val id:             String,
    val name:           String,
    val manufacturer:   String   = "Unknown",
    val connectionType: ConnectionType,
    val vendorId:       Int      = 0,
    val productId:      Int      = 0,
    val address:        String   = "",  // BT address or USB path
)

// ---- Connection result ----
sealed class ConnectResult {
    object Success : ConnectResult()
    data class Failure(val reason: String) : ConnectResult()
}

// ---- Lighting command sent to keyboard ----
data class LightingCommand(
    val mode:       String,   // "static", "wave", "breathing" etc.
    val r:          Int,
    val g:          Int,
    val b:          Int,
    val brightness: Float,    // 0..1
    val speed:      Float,    // 0..1
)

fun Color.toRGB(): Triple<Int, Int, Int> {
    return Triple(
        (red   * 255).toInt(),
        (green * 255).toInt(),
        (blue  * 255).toInt()
    )
}
