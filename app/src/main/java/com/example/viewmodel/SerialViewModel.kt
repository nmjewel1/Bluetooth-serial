package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetooth.BluetoothDeviceItem
import com.example.bluetooth.ConnectionState
import com.example.bluetooth.SerialManager
import com.example.data.BluetoothDatabase
import com.example.data.MacroEntity
import com.example.data.TerminalLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppLanguage {
    BANGLA, ENGLISH
}

class SerialViewModel(application: Application) : AndroidViewModel(application) {

    private val db = BluetoothDatabase.getInstance(application)
    private val dao = db.dao

    private val prefs = application.getSharedPreferences("app_settings", android.content.Context.MODE_PRIVATE)

    // App Language state flow
    private val _appLanguage = MutableStateFlow(
        AppLanguage.valueOf(prefs.getString("selected_language", AppLanguage.BANGLA.name) ?: AppLanguage.BANGLA.name)
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        _appLanguage.value = language
        prefs.edit().putString("selected_language", language.name).apply()
    }

    // Auto-reconnect enabled state flow
    private val _autoReconnectEnabled = MutableStateFlow(
        prefs.getBoolean("auto_reconnect_enabled", true)
    )
    val autoReconnectEnabled: StateFlow<Boolean> = _autoReconnectEnabled.asStateFlow()

    private var userManuallyDisconnected = false

    fun setAutoReconnectEnabled(enabled: Boolean) {
        _autoReconnectEnabled.value = enabled
        prefs.edit().putBoolean("auto_reconnect_enabled", enabled).apply()
        if (enabled) {
            userManuallyDisconnected = false
            attemptAutoReconnect()
        }
    }

    fun getLastConnectedAddress(): String? = prefs.getString("last_device_address", null)
    fun getLastConnectedName(): String? = prefs.getString("last_device_name", null)
    fun getLastConnectedIsSimulated(): Boolean = prefs.getBoolean("last_device_is_simulated", false)

    val serialManager = SerialManager(application)

    // Device list flow
    private val _devices = MutableStateFlow<List<BluetoothDeviceItem>>(emptyList())
    val devices: StateFlow<List<BluetoothDeviceItem>> = _devices.asStateFlow()

    // Expose macros from Database Flow
    val macros: StateFlow<List<MacroEntity>> = dao.getAllMacrosFlow()
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Expose terminal logs from Database Flow
    val terminalLogs: StateFlow<List<TerminalLogEntity>> = dao.getAllLogsFlow()
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Expose connection state from SerialManager
    val connectionState: StateFlow<ConnectionState> = serialManager.connectionState

    init {
        // Load initial device list
        refreshDevices()

        // Sync incoming serial data with Room database logs
        viewModelScope.launch(Dispatchers.IO) {
            serialManager.serialDataFlow.collect { (message, isRx) ->
                dao.insertLog(
                    TerminalLogEntity(
                        message = message,
                        isRx = isRx,
                        isSystem = false
                    )
                )
            }
        }

        // Observe connectionState to save last connected device and reset manual disconnect
        viewModelScope.launch {
            serialManager.connectionState.collect { state ->
                if (state is ConnectionState.Connected) {
                    userManuallyDisconnected = false
                    prefs.edit()
                        .putString("last_device_address", state.address)
                        .putString("last_device_name", state.name)
                        .putBoolean("last_device_is_simulated", state.isSimulated)
                        .apply()
                }
            }
        }

        // Periodic auto-reconnect when device in range or app opened
        viewModelScope.launch {
            // Give 2 seconds for permissions and startup checks
            kotlinx.coroutines.delay(2000)
            attemptAutoReconnect()

            while (true) {
                kotlinx.coroutines.delay(10000) // check every 10 seconds
                if (autoReconnectEnabled.value && !userManuallyDisconnected) {
                    val currentState = serialManager.connectionState.value
                    if (currentState is ConnectionState.Idle || currentState is ConnectionState.Error) {
                        attemptAutoReconnect()
                    }
                }
            }
        }
    }

    fun attemptAutoReconnect() {
        val enabled = prefs.getBoolean("auto_reconnect_enabled", true)
        if (!enabled || userManuallyDisconnected) return

        val address = prefs.getString("last_device_address", null) ?: return
        val name = prefs.getString("last_device_name", "Device") ?: "Device"
        val isSimulated = prefs.getBoolean("last_device_is_simulated", false)

        val device = BluetoothDeviceItem(name, address, isSimulated, isPaired = true)

        viewModelScope.launch {
            if (isSimulated || serialManager.hasBluetoothPermissions()) {
                val currentState = serialManager.connectionState.value
                if (currentState is ConnectionState.Idle || currentState is ConnectionState.Error) {
                    serialManager.connect(device)
                }
            }
        }
    }

    fun refreshDevices() {
        viewModelScope.launch {
            _devices.value = serialManager.getPairedDevices()
        }
    }

    fun connectDevice(device: BluetoothDeviceItem) {
        userManuallyDisconnected = false
        serialManager.connect(device)
    }

    fun disconnectDevice() {
        userManuallyDisconnected = true
        serialManager.disconnect()
    }

    fun sendCommand(command: String, isHex: Boolean = false) {
        if (command.isNotEmpty()) {
            serialManager.write(command, isHex)
        }
    }

    fun addMacro(label: String, command: String, colorHex: String, isHexMode: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertMacro(
                MacroEntity(
                    label = label,
                    command = command,
                    colorHex = colorHex,
                    isHexMode = isHexMode
                )
            )
        }
    }

    fun deleteMacro(macro: MacroEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteMacro(macro)
        }
    }

    fun clearLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.clearAllLogs()
            dao.insertLog(
                TerminalLogEntity(
                    message = "টার্মিনাল লগ রিসেট করা হয়েছে। Console terminal cleared.",
                    isRx = true,
                    isSystem = true
                )
            )
        }
    }

    fun checkBluetoothPermissions(): Boolean {
        return serialManager.hasBluetoothPermissions()
    }

    override fun onCleared() {
        super.onCleared()
        serialManager.onDestroy()
    }
}
