package com.example.bluetooth

data class BluetoothDeviceItem(
    val name: String,
    val address: String,
    val isSimulated: Boolean = false,
    val isPaired: Boolean = true
)

sealed class ConnectionState {
    object Idle : ConnectionState()
    object Connecting : ConnectionState()
    data class Connected(val name: String, val address: String, val isSimulated: Boolean = false) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}
