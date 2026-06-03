package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluetooth.BluetoothDeviceItem
import com.example.bluetooth.ConnectionState
import com.example.viewmodel.SerialViewModel
import com.example.viewmodel.AppLanguage
import com.example.ui.Localization
import com.example.ui.components.LanguageSelector

@Composable
fun DeviceListScreen(
    viewModel: SerialViewModel,
    modifier: Modifier = Modifier
) {
    val devices by viewModel.devices.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val autoReconnectEnabled by viewModel.autoReconnectEnabled.collectAsState()
    val context = LocalContext.current
    var isScanning by remember { mutableStateOf(false) }
    
    var hasPermissionState by remember {
        mutableStateOf(viewModel.checkBluetoothPermissions())
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasPermissionState = results.values.all { it }
        viewModel.refreshDevices()
    }

    LaunchedEffect(hasPermissionState) {
        if (hasPermissionState) {
            viewModel.refreshDevices()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Screen Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.1f)) {
                    Text(
                        text = Localization.get("devices_header_title", appLanguage),
                        color = Color(0xFF1D1B20),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = Localization.get("devices_header_subtitle", appLanguage),
                        color = Color(0xFF49454F),
                        fontSize = 12.sp
                    )
                }
                
                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LanguageSelector(
                        currentLanguage = appLanguage,
                        onLanguageChange = { viewModel.setLanguage(it) }
                    )

                    IconButton(
                        onClick = {
                            if (!hasPermissionState && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.BLUETOOTH_SCAN,
                                        Manifest.permission.BLUETOOTH_CONNECT
                                    )
                                )
                            } else {
                                isScanning = true
                                viewModel.refreshDevices()
                                // Simulate scanning process end
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    isScanning = false
                                }, 1500)
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xFFEADDFF), RoundedCornerShape(10.dp))
                            .size(40.dp)
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                color = Color(0xFF6750A4),
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = Localization.get("devices_rescan", appLanguage),
                                tint = Color(0xFF6750A4),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Connection banner
            ConnectionStatusBanner(connectionState, appLanguage, onDisconnect = { viewModel.disconnectDevice() })

            Spacer(modifier = Modifier.height(12.dp))

            // Auto-reconnect Settings Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF3EDF7)
                ),
                border = BorderStroke(1.dp, Color(0xFFCAC4D0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = Color(0xFF6750A4),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Localization.get("devices_auto_reconnect_title", appLanguage),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF1D1B20)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = Localization.get("devices_auto_reconnect_desc", appLanguage),
                            fontSize = 11.sp,
                            color = Color(0xFF49454F)
                        )
                        
                        val lastAddr = viewModel.getLastConnectedAddress()
                        if (lastAddr != null) {
                            val lastName = viewModel.getLastConnectedName() ?: "Device"
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEADDFF))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${Localization.get("devices_auto_reconnect_target", appLanguage)} $lastName ($lastAddr)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF21005D)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Switch(
                        checked = autoReconnectEnabled,
                        onCheckedChange = { viewModel.setAutoReconnectEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF6750A4),
                            uncheckedThumbColor = Color(0xFF49454F),
                            uncheckedTrackColor = Color(0xFFCAC4D0)
                        ),
                        modifier = Modifier.testTag("auto_reconnect_switch")
                    )
                }
            }

            if (!hasPermissionState && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Permission request screen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bluetooth,
                            contentDescription = Localization.get("devices_permission_required", appLanguage),
                            tint = Color(0xFF6750A4),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = Localization.get("devices_permission_required", appLanguage),
                            color = Color(0xFF1D1B20),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = Localization.get("devices_permission_desc", appLanguage),
                            color = Color(0xFF49454F),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.BLUETOOTH_SCAN,
                                        Manifest.permission.BLUETOOTH_CONNECT
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6750A4),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("request_permission_button")
                        ) {
                            Text(
                                Localization.get("devices_grant_permission", appLanguage),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            } else {
                // Show list of devices
                val (simulatedDevices, realDevices) = devices.partition { it.isSimulated }
                
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (simulatedDevices.isNotEmpty()) {
                        item {
                            SectionHeader(title = Localization.get("devices_title_virtual", appLanguage))
                        }
                        items(simulatedDevices) { device ->
                            DeviceRowItem(
                                device = device,
                                appLanguage = appLanguage,
                                isConnected = when (val s = connectionState) {
                                    is ConnectionState.Connected -> s.address == device.address
                                    else -> false
                                },
                                onClick = { viewModel.connectDevice(device) }
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (realDevices.isNotEmpty()) {
                        item {
                            SectionHeader(title = Localization.get("devices_title_paired", appLanguage))
                        }
                        items(realDevices) { device ->
                            DeviceRowItem(
                                device = device,
                                appLanguage = appLanguage,
                                isConnected = when (val s = connectionState) {
                                    is ConnectionState.Connected -> s.address == device.address
                                    else -> false
                                },
                                onClick = { viewModel.connectDevice(device) }
                            )
                        }
                    } else if (devices.filter { !it.isSimulated }.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "No Real Devices",
                                        tint = Color(0xFF49454F),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = Localization.get("devices_no_paired_devices", appLanguage),
                                        color = Color(0xFF49454F),
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        color = Color(0xFF6750A4),
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}
@Composable
fun ConnectionStatusBanner(
    connectionState: ConnectionState,
    appLanguage: AppLanguage,
    onDisconnect: () -> Unit
) {
    AnimatedContent(
        targetState = connectionState,
        transitionSpec = {
            expandVertically() + fadeIn() togetherWith shrinkVertically() + fadeOut()
        },
        label = "connection_banner"
    ) { state ->
        when (state) {
            is ConnectionState.Idle -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF3EDF7))
                        .padding(14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.BluetoothDisabled,
                            contentDescription = "Disconnected",
                            tint = Color(0xFF49454F)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = Localization.get("conn_status_disconnected", appLanguage),
                            color = Color(0xFF49454F),
                            fontSize = 13.sp
                        )
                    }
                }
            }
            is ConnectionState.Connecting -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFD1E1FF))
                        .padding(14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = Color(0xFF0061A4),
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = Localization.get("conn_status_connecting", appLanguage),
                            color = Color(0xFF001D35),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            is ConnectionState.Connected -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFEADDFF))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color(0xFF21005D), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BluetoothConnected,
                                    contentDescription = "Connected",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = Localization.get("conn_status_device", appLanguage),
                                    color = Color(0xFF49454F),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = state.name,
                                    color = Color(0xFF21005D),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = if (state.isSimulated) Localization.get("conn_status_simulator_active", appLanguage) else "${Localization.get("conn_mac_prefix", appLanguage)}${state.address}",
                                    color = Color(0xFF49454F),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        
                        Button(
                            onClick = onDisconnect,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF6750A4)
                            ),
                            border = BorderStroke(1.dp, Color(0xFF6750A4)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(38.dp).testTag("disconnect_button")
                        ) {
                            Text(Localization.get("button_disconnect", appLanguage), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            is ConnectionState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFD8E4))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            tint = Color(0xFF410015)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = state.message,
                            color = Color(0xFF410015),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceRowItem(
    device: BluetoothDeviceItem,
    appLanguage: AppLanguage,
    isConnected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isConnected) Color(0xFFEADDFF) else Color(0xFFF3EDF7))
            .border(
                width = 1.5.dp,
                color = if (isConnected) Color(0xFF6750A4) else Color(0xFFCAC4D0),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
            .testTag("device_row_${device.address}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Device Icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            if (isConnected) Color(0xFF21005D) else Color(0xFFE6E1E5),
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            device.isSimulated -> Icons.Default.Memory
                            else -> Icons.Default.SettingsBluetooth
                        },
                        contentDescription = "DeviceType",
                        tint = if (isConnected) Color.White else Color(0xFF49454F),
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = device.name,
                            color = if (isConnected) Color(0xFF21005D) else Color(0xFF1D1B20),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        if (device.isSimulated) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF21005D))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = Localization.get("devices_simulation_tag", appLanguage),
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        text = if (device.isSimulated) Localization.get("devices_virtual_board", appLanguage) else device.address,
                        color = Color(0xFF49454F),
                        fontSize = 12.sp
                    )
                }
            }

            // Connection Indicator Arrow / Checkmark
            Box(
                modifier = Modifier
                    .size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isConnected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Connected",
                        tint = Color(0xFF21005D),
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Connect",
                        tint = Color(0xFF6750A4),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
