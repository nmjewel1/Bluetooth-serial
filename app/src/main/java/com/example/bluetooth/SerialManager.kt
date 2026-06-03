package com.example.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.os.Build
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlin.random.Random

class SerialManager(private val context: Context) {

    private val bluetoothManager: BluetoothManager? by lazy {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    }

    val bluetoothAdapter: BluetoothAdapter? by lazy {
        bluetoothManager?.adapter
    }

    private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    // Connection states
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Idle)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    // Flow for raw incoming log messages (String, isRx)
    private val _serialDataFlow = MutableSharedFlow<Pair<String, Boolean>>(extraBufferCapacity = 100)
    val serialDataFlow: SharedFlow<Pair<String, Boolean>> = _serialDataFlow

    private var activeSocket: BluetoothSocket? = null
    private var readJob: Job? = null
    private var simulationJob: Job? = null
    private var simulationTelemetryJob: Job? = null
    private val managerScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // Active connection properties
    private var activeDevice: BluetoothDeviceItem? = null

    // Simulated states for Virtual Arduino
    private var simulationLedState = false
    private var simulationRgbColor = "#000000"
    private var simulationFanSpeed = 0

    /**
     * Fetch list of bonded (paired) devices on the Android phone.
     */
    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<BluetoothDeviceItem> {
        val list = mutableListOf<BluetoothDeviceItem>()
        
        // Add Simulated devices first so they are visible and easy to test
        list.add(BluetoothDeviceItem("🤖 Virtual Arduino Lab (Uno)", "00:11:22:33:44:AA", isSimulated = true, isPaired = true))
        list.add(BluetoothDeviceItem("🌤️ Virtual Weather Node (DHT11)", "00:11:22:33:44:BB", isSimulated = true, isPaired = true))
        list.add(BluetoothDeviceItem("🏎️ Virtual Smart Robotics Kit v2", "00:11:22:33:44:CC", isSimulated = true, isPaired = true))

        try {
            if (hasBluetoothPermissions()) {
                bluetoothAdapter?.bondedDevices?.forEach { device ->
                    list.add(BluetoothDeviceItem(device.name ?: "Unknown Device", device.address, isSimulated = false, isPaired = true))
                }
            }
        } catch (e: Exception) {
            Log.e("SerialManager", "Error accessing bonded devices", e)
        }
        
        return list
    }

    fun hasBluetoothPermissions(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val connectGranted = context.checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val scanGranted = context.checkSelfPermission(android.Manifest.permission.BLUETOOTH_SCAN) == android.content.pm.PackageManager.PERMISSION_GRANTED
            return connectGranted && scanGranted
        }
        return true // Prior versions declared in manifest are granted on install
    }

    /**
     * Connect to target device (real or simulated)
     */
    fun connect(device: BluetoothDeviceItem) {
        disconnect()
        activeDevice = device
        _connectionState.value = ConnectionState.Connecting

        emitSystemLog("কানেক্ট করার চেষ্টা করা হচ্ছেঃ ${device.name}... (Attempting connection...)")

        if (device.isSimulated) {
            startSimulation(device)
        } else {
            startRealConnection(device)
        }
    }

    private fun startSimulation(device: BluetoothDeviceItem) {
        simulationJob = managerScope.launch {
            delay(1500) // Realistic connection delay
            _connectionState.value = ConnectionState.Connected(device.name, device.address, isSimulated = true)
            emitSystemLog("✅ ভার্চুয়াল ডিভাইসের সাথে কানেক্টেড! (Connected to ${device.name}!)")
            emitSystemLog("টাইপ করুন 'HELP' কমান্ডের তালিকা দেখতে। (Type 'HELP' to see list of commands.)")

            // Periodically push simulated telemetry
            startSimulationTelemetry(device.address)
        }
    }

    private fun startSimulationTelemetry(address: String) {
        simulationTelemetryJob?.cancel()
        simulationTelemetryJob = managerScope.launch {
            while (isActive) {
                delay(4000) // Stream logs every 4 seconds
                val text = when (address) {
                    "00:11:22:33:44:AA" -> {
                        // Arduino Smart Home Lab
                        val analogRead = Random.nextInt(200, 800)
                        val pinState = if (simulationLedState) "ON" else "OFF"
                        "🌿 [রিমোট সেন্সর] মাটিঃ ${Random.nextInt(40, 60)}% | ফ্যান গতিঃ $simulationFanSpeed% | বাতিঃ $pinState | ADC0: $analogRead"
                    }
                    "00:11:22:33:44:BB" -> {
                        // Weather station
                        val temp = 25.0 + Random.nextDouble() * 5.0
                        val humid = 60 + Random.nextInt(-10, 10)
                        val heatIndex = temp + (humid * 0.05)
                        "🌤️ [DHT11 আবহাওয়া] তাপমাত্রা: ${String.format("%.1f", temp)}°C | আর্দ্রতা: $humid% | হিট ইনডেক্স: ${String.format("%.1f", heatIndex)}°C"
                    }
                    else -> {
                        // Robotic Car
                        val dist = Random.nextInt(10, 150)
                        val speedLeft = Random.nextInt(50, 90)
                        val speedRight = Random.nextInt(50, 90)
                        "🏎️ [কার সেন্সর] অবস্ট্যাকল দূরত্ব: ${dist}cm | মোটর লুপ: L:$speedLeft R:$speedRight RPM"
                    }
                }
                _serialDataFlow.emit(Pair(text, true))
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startRealConnection(device: BluetoothDeviceItem) {
        managerScope.launch {
            val adapter = bluetoothAdapter
            if (adapter == null) {
                _connectionState.value = ConnectionState.Error("ব্লুটুথ অ্যাডাপ্টার পাওয়া যায়নি। (Bluetooth adapter not available.)")
                emitSystemLog("❌ ব্লুটুথ অ্যাডাপ্টার পাওয়া যায়নি। (Bluetooth hardware missing.)")
                return@launch
            }

            if (!adapter.isEnabled) {
                _connectionState.value = ConnectionState.Error("ব্লুটুথ বন্ধ আছে। অনুগ্রহ করে চালু করুন। (Bluetooth is disabled.)")
                emitSystemLog("❌ ডিভাইসের ব্লুটুথ বন্ধ আছে। (Bluetooth is disabled on device.)")
                return@launch
            }

            try {
                val realDevice = adapter.getRemoteDevice(device.address)
                val socket = realDevice.createRfcommSocketToServiceRecord(SPP_UUID)
                activeSocket = socket
                
                // Block until connected (run in IO context)
                socket.connect()
                
                _connectionState.value = ConnectionState.Connected(device.name, device.address, isSimulated = false)
                emitSystemLog("✅ কানেক্টেডঃ ${device.name}! (Connected to ${device.name})")

                // Start listening for RX data
                startReading(socket.inputStream)

            } catch (e: SecurityException) {
                _connectionState.value = ConnectionState.Error("পর্যাপ্ত পারমিশন দেয়া নেই। (Bluetooth permission denied.)")
                emitSystemLog("❌ ব্লুটুথ ব্যবহারের অনুমতি দেয়া হয়নি। (Permission error.)")
            } catch (e: IOException) {
                _connectionState.value = ConnectionState.Error("কানেকশন ডিনাইড বা ডিভাইস বন্ধ আছে। (Connection refused. Check device.)")
                emitSystemLog("❌ কানেকশন তৈরি করা যায়নি। ডিভাইস কি অন আছে? (Connection failed.)")
                disconnect()
            }
        }
    }

    private fun startReading(inputStream: InputStream) {
        readJob = managerScope.launch {
            val buffer = ByteArray(2048)
            var bytes: Int
            val accumulator = StringBuilder()

            while (isActive) {
                try {
                    bytes = inputStream.read(buffer)
                    if (bytes > 0) {
                        val str = String(buffer, 0, bytes, Charsets.US_ASCII)
                        accumulator.append(str)

                        // Process full lines (delimited by \n or \r)
                        var newlineIndex: Int
                        while (accumulator.indexOf("\n").also { newlineIndex = it } >= 0) {
                            val line = accumulator.substring(0, newlineIndex).trim('\r', '\n')
                            accumulator.delete(0, newlineIndex + 1)
                            if (line.isNotEmpty()) {
                                _serialDataFlow.emit(Pair(line, true))
                            }
                        }
                    }
                } catch (e: IOException) {
                    emitSystemLog("⚠️ সংযোগ বিচ্ছিন্ন হয়েছে! (Connection lost.)")
                    _connectionState.value = ConnectionState.Idle
                    break
                }
            }
        }
    }

    /**
     * Send serial transmission
     */
    fun write(data: String, isHex: Boolean = false) {
        val finalData = processEscapeSequences(data)
        
        managerScope.launch {
            _serialDataFlow.emit(Pair(finalData.trim('\r', '\n'), false)) // Log outgoing local display

            val state = _connectionState.value
            if (state is ConnectionState.Connected) {
                if (state.isSimulated) {
                    // Feed simulated Arduino
                    processSimulatedCommand(finalData)
                } else {
                    // Send to real hardware
                    val socket = activeSocket
                    if (socket != null && socket.isConnected) {
                        try {
                            val bytes = if (isHex) {
                                hexToBytes(finalData)
                            } else {
                                finalData.toByteArray(Charsets.US_ASCII)
                            }
                            socket.outputStream.write(bytes)
                            socket.outputStream.flush()
                        } catch (e: IOException) {
                            emitSystemLog("❌ ডাটা পাঠাতে ব্যর্থ! (Transmission failed.)")
                        }
                    } else {
                        emitSystemLog("❌ ডিভাইস কানেক্টেড নেই! (No device active.)")
                    }
                }
            } else {
                emitSystemLog("❌ ডাটা পাঠাতে ব্যর্থ, কোন একটি ডিভাইস আগে কানেক্ট করুন। (Please connect to a device.)")
            }
        }
    }

    private fun processEscapeSequences(input: String): String {
        return input
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
    }

    private suspend fun processSimulatedCommand(rawCommand: String) {
        delay(300) // Simulate microcontroller parsing time
        val cmd = rawCommand.trim().uppercase()

        if (cmd.startsWith("HELP")) {
            _serialDataFlow.emit(Pair("📖 [সাহায্যকারী ম্যানুয়াল - Virtual Commands]:", true))
            _serialDataFlow.emit(Pair("  - HELP : কমান্ডের তালিকা দেখতে (Show help list)", true))
            _serialDataFlow.emit(Pair("  - STATUS : ডিভাইসের স্টেট দেখতে (System state check)", true))
            _serialDataFlow.emit(Pair("  - LED:ON : এলইডি বাতি অন করতে (Turn on simulation LED)", true))
            _serialDataFlow.emit(Pair("  - LED:OFF : এলইডি বাতি অফ করতে (Turn off simulation LED)", true))
            _serialDataFlow.emit(Pair("  - FAN:[0-100] : মোটরের স্পিড দিতে (Set motor speed e.g. FAN:75)", true))
            _serialDataFlow.emit(Pair("  - RGB:R,G,B : কালার পরিবর্তন (Set RGB values e.g. RGB:255,0,128)", true))
            _serialDataFlow.emit(Pair("  - TEMP? : সেলসিয়াসে তাপমাত্রা জানতে (Read temperature sensor)", true))
            _serialDataFlow.emit(Pair("  - RESET : আরডুইনো রিবুট করতে (Soft restart board)", true))
            return
        }

        if (cmd == "STATUS") {
            val statusMsg = "⚙️ [Virtual status] বাতি: ${if (simulationLedState) "ডিজিটাল পিন ১৩ অন (HIGH)" else "ডিজিটাল পিন ১৩ অফ (LOW)"} | আরজিবি: $simulationRgbColor | ফ্যান স্পিড: $simulationFanSpeed%"
            _serialDataFlow.emit(Pair(statusMsg, true))
            return
        }

        if (cmd == "LED:ON" || cmd == "LED:1") {
            simulationLedState = true
            _serialDataFlow.emit(Pair("💡 [আউটপুট] ডিজিটাল পিন ১৩ হাই (LED ON ✅)", true))
            return
        }

        if (cmd == "LED:OFF" || cmd == "LED:0") {
            simulationLedState = false
            _serialDataFlow.emit(Pair("🔌 [আউটপুট] ডিজিটাল পিন ১৩ লো (LED OFF ❌)", true))
            return
        }

        if (cmd.startsWith("FAN:")) {
            val valStr = cmd.substringAfter("FAN:").trim()
            val speed = valStr.toIntOrNull()
            if (speed != null && speed in 0..100) {
                simulationFanSpeed = speed
                _serialDataFlow.emit(Pair("⚡ [মোটর ড্রাইভার] PWM পালস সেট করা হয়েছে: $speed% স্পিডে চালিত।", true))
            } else {
                _serialDataFlow.emit(Pair("⚠️ ভুল ফরম্যাট! স্পিড অবশ্যই ০ থেকে ১০০ এর মাঝে হতে হবে। (Ex: FAN:80)", true))
            }
            return
        }

        if (cmd.startsWith("RGB:")) {
            val rgbStr = cmd.substringAfter("RGB:").trim()
            val parts = rgbStr.split(",")
            if (parts.size == 3) {
                val r = parts[0].trim().toIntOrNull() ?: 0
                val g = parts[1].trim().toIntOrNull() ?: 0
                val b = parts[2].trim().toIntOrNull() ?: 0
                simulationRgbColor = String.format("#%02X%02X%02X", r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
                _serialDataFlow.emit(Pair("🎨 [RGB মডিউল] নতুন কালার সেট করা হয়েছে: $simulationRgbColor", true))
            } else {
                _serialDataFlow.emit(Pair("⚠️ আরজিবি ফরম্যাট ভুল! (Ex: RGB:255,128,0)", true))
            }
            return
        }

        if (cmd == "TEMP?") {
            val t = 24.0 + Random.nextDouble() * 3.0
            _serialDataFlow.emit(Pair("🌡️ [DHT11 রিডিং] সেন্সর তাপমাত্রা: ${String.format("%.2f", t)} °C", true))
            return
        }

        if (cmd == "RESET") {
            simulationLedState = false
            simulationRgbColor = "#000000"
            simulationFanSpeed = 0
            _serialDataFlow.emit(Pair("🔄 আরডুইনো বুটলোডার রিস্টার্ট হচ্ছে...", true))
            delay(1000)
            _serialDataFlow.emit(Pair("🌟 ভার্চুয়াল মাইক্রোকন্ট্রোলার বুট সম্পন্ন [Ready]", true))
            return
        }

        if (cmd == "PING") {
            _serialDataFlow.emit(Pair("⚡ PONG (আরডুইনো ফিডব্যাক রেসপন্সঃ ২ মিলি-সেকেন্ড)", true))
            return
        }

        // Unknown command
        _serialDataFlow.emit(Pair("❔ [বোর্ড ত্রুটি] কমান্ডটি বুঝা যায়নি: '$rawCommand'. HELP টাইপ করুন।", true))
    }

    /**
     * Convert Hex string to ByteArray
     */
    private fun hexToBytes(hexString: String): ByteArray {
        val cleanHex = hexString.replace(" ", "").replace("\r", "").replace("\n", "")
        val result = ByteArray(cleanHex.length / 2)
        for (i in result.indices) {
            val index = i * 2
            val hexCharValue = cleanHex.substring(index, index + 2)
            result[i] = hexCharValue.toInt(16).toByte()
        }
        return result
    }

    private fun emitSystemLog(msg: String) {
        managerScope.launch {
            _serialDataFlow.emit(Pair(msg, true))
        }
    }

    /**
     * Disconnect and release resources
     */
    fun disconnect() {
        emitSystemLog("⚠️ ডিভাইস সংযোগ বিচ্ছিন্ন করা হয়েছে। (Disconnected.)")
        _connectionState.value = ConnectionState.Idle
        
        simulationTelemetryJob?.cancel()
        simulationTelemetryJob = null
        
        simulationJob?.cancel()
        simulationJob = null
        
        readJob?.cancel()
        readJob = null

        try {
            activeSocket?.close()
        } catch (e: IOException) {
            Log.e("SerialManager", "Error closing socket", e)
        }
        activeSocket = null
        activeDevice = null
    }

    fun onDestroy() {
        disconnect()
        managerScope.cancel()
    }
}
