package com.example.kmp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.kmp.theme.NeonCyan
import com.example.kmp.theme.RgbSpectrum
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewModelScope
import com.example.kmp.keyboard.ConnectionState
import com.example.kmp.keyboard.ConnectionType
import com.example.kmp.keyboard.KeyboardDevice
import com.example.kmp.keyboard.LightingCommand
import com.example.kmp.keyboard.toRGB
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---- Lighting effect modes ----
enum class LightingEffect(val label: String, val description: String) {
    STATIC     ("Static",       "Solid constant color"),
    BREATHING  ("Breathing",    "Smooth fade in and out"),
    WAVE       ("Wave",         "Rainbow rolls across keys"),
    REACTIVE   ("Reactive",     "Keys light on press"),
    STARLIGHT  ("Starlight",    "Random stars twinkle"),
    SPECTRUM   ("Spectrum",     "Full RGB cycle"),
    RIPPLE     ("Ripple",       "Click sends a ripple"),
    AURORA     ("Aurora",       "Borealis gradient flow"),
}

// ---- Keyboard zones ----
data class KeyZone(
    val name:  String,
    val color: Color,
)

class LightingViewModel : ViewModel() {

    // Navigation state
    var currentScreen by mutableStateOf(Screen.SPLASH)
        private set

    // Onboarding
    var onboardingPage by mutableStateOf(0)
        private set

    // Active effect
    var selectedEffect by mutableStateOf(LightingEffect.WAVE)
        private set

    // Primary color
    var primaryColor by mutableStateOf(NeonCyan)
        private set

    // Brightness 0..1
    var brightness by mutableStateOf(0.85f)
        private set

    // Speed 0..1
    var effectSpeed by mutableStateOf(0.5f)
        private set

    // Zone-per-key coloring enabled
    var perZoneEnabled by mutableStateOf(false)
        private set

    // Zone colors
    var zones by mutableStateOf(
        listOf(
            KeyZone("Function Row",  RgbSpectrum[4]),
            KeyZone("WASD / Arrows", RgbSpectrum[0]),
            KeyZone("Number Row",    RgbSpectrum[7]),
            KeyZone("Home Cluster",  RgbSpectrum[2]),
        )
    )
        private set

    // Profile names
    var profiles by mutableStateOf(listOf("Gaming", "Work", "Movie", "Custom"))
        private set

    var activeProfile by mutableStateOf("Gaming")
        private set

    // ---- Keyboard Connection State ----
    var connectionState by mutableStateOf(ConnectionState.DISCONNECTED)
        private set

    var connectedDevice by mutableStateOf<KeyboardDevice?>(null)
        private set

    var discoveredDevices by mutableStateOf<List<KeyboardDevice>>(emptyList())
        private set

    // Reactive input state
    var lastPressedKey by mutableStateOf<String?>(null)
        private set

    // Settings toggles
    var startupEnabled  by mutableStateOf(true)
    var notifyEnabled   by mutableStateOf(false)
    var syncEnabled     by mutableStateOf(true)

    // ---- Actions ---- (prefixed with "update" to avoid JVM clash with property setters)

    fun navigateTo(screen: Screen) { currentScreen = screen }

    fun nextOnboardingPage(total: Int) {
        if (onboardingPage < total - 1) onboardingPage++
        else navigateTo(Screen.DASHBOARD)
    }

    fun selectEffect(effect: LightingEffect) { 
        selectedEffect = effect 
        sendLightingCommand()
    }
    fun updatePrimaryColor(color: Color) { 
        primaryColor = color 
        sendLightingCommand()
    }
    fun updateBrightness(value: Float) { 
        brightness = value 
        sendLightingCommand()
    }
    fun updateSpeed(value: Float) { 
        effectSpeed = value 
        sendLightingCommand()
    }
    fun togglePerZone() { 
        perZoneEnabled = !perZoneEnabled 
        sendLightingCommand()
    }
    fun selectProfile(name: String) { 
        activeProfile = name 
        sendLightingCommand()
    }

    fun onKeyPressed(key: String) {
        lastPressedKey = key.uppercase()
        // Clear the key after a short delay to simulate key release
        viewModelScope.launch {
            delay(300)
            if (lastPressedKey == key.uppercase()) {
                lastPressedKey = null
            }
        }
        
        // Also simulate sending a lighting command for reactive mode
        if (selectedEffect == LightingEffect.REACTIVE || selectedEffect == LightingEffect.RIPPLE) {
            sendLightingCommand()
        }
    }

    fun setZoneColor(index: Int, color: Color) {
        zones = zones.toMutableList().also { it[index] = it[index].copy(color = color) }
        sendLightingCommand()
    }

    // ---- Keyboard Connection Actions ----
    fun startScanning() {
        if (connectionState == ConnectionState.CONNECTED) return
        
        connectionState = ConnectionState.SCANNING
        discoveredDevices = emptyList()
        
        // Simulate scanning for devices
        viewModelScope.launch {
            delay(1500)
            discoveredDevices = listOf(
                KeyboardDevice(
                    id = "kb_bt_1",
                    name = "Lumina Pro Wireless",
                    manufacturer = "NeuroApp",
                    connectionType = ConnectionType.BLUETOOTH,
                    address = "00:11:22:33:44:55"
                ),
                KeyboardDevice(
                    id = "kb_usb_1",
                    name = "Lumina Mech V2",
                    manufacturer = "NeuroApp",
                    connectionType = ConnectionType.USB,
                    address = "/dev/usb/hid1"
                )
            )
        }
    }

    fun stopScanning() {
        if (connectionState == ConnectionState.SCANNING) {
            connectionState = ConnectionState.DISCONNECTED
        }
    }

    fun connectDevice(device: KeyboardDevice) {
        connectionState = ConnectionState.CONNECTING
        viewModelScope.launch {
            delay(1000) // Simulate connection delay
            connectedDevice = device
            connectionState = ConnectionState.CONNECTED
            sendLightingCommand() // Send current config immediately upon connection
        }
    }

    fun disconnectDevice() {
        connectedDevice = null
        connectionState = ConnectionState.DISCONNECTED
        discoveredDevices = emptyList()
    }

    fun resetSettings() {
        selectedEffect = LightingEffect.WAVE
        primaryColor = NeonCyan
        brightness = 0.85f
        effectSpeed = 0.5f
        perZoneEnabled = false
        activeProfile = "Gaming"
        startupEnabled = true
        notifyEnabled = false
        syncEnabled = true
        sendLightingCommand()
    }

    private fun sendLightingCommand() {
        if (connectionState != ConnectionState.CONNECTED) return

        val rgb = primaryColor.toRGB()
        val command = LightingCommand(
            mode = selectedEffect.name.lowercase(),
            r = rgb.first,
            g = rgb.second,
            b = rgb.third,
            brightness = brightness,
            speed = effectSpeed
        )
        // Here you would typically pass the command to the KeyboardManager
        println("Sending command to keyboard: $command")
    }
}
