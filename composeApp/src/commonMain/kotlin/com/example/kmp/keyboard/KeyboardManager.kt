package com.example.kmp.keyboard

/**
 * Platform-agnostic interface for scanning and communicating with keyboards.
 * Each platform (Android / iOS) provides its own implementation.
 */
interface KeyboardManager {
    /** Start scanning for USB and Bluetooth keyboards. */
    fun startScan(onDeviceFound: (KeyboardDevice) -> Unit, onScanComplete: () -> Unit)

    /** Stop an ongoing scan. */
    fun stopScan()

    /** Attempt to connect to a specific device. */
    fun connect(device: KeyboardDevice, onResult: (ConnectResult) -> Unit)

    /** Send a lighting command to the currently connected keyboard. */
    fun sendLighting(command: LightingCommand)

    /** Disconnect from the current device. */
    fun disconnect()

    /** Returns whether a device is currently connected. */
    fun isConnected(): Boolean
}
