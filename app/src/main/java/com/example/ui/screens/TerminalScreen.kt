package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluetooth.ConnectionState
import com.example.data.TerminalLogEntity
import com.example.viewmodel.SerialViewModel
import com.example.viewmodel.AppLanguage
import com.example.ui.Localization
import com.example.ui.components.LanguageSelector
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class LogFilter { ALL, RX, TX, SYSTEM }
enum class LineEnding(val suffix: String, val label: String) {
    NONE("", "None"),
    LF("\n", "\\n (LF)"),
    CR_LF("\r\n", "\\r\\n (CR+LF)"),
    CR("\r", "\\r (CR)")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TerminalScreen(
    viewModel: SerialViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.terminalLogs.collectAsState()
    val macros by viewModel.macros.collectAsState()
    val connectionState by viewModel.connectionState.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var inputText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(LogFilter.ALL) }
    var isHexMode by remember { mutableStateOf(false) }
    var selectedLineEnding by remember { mutableStateOf(LineEnding.LF) }
    var autoScrollEnabled by remember { mutableStateOf(true) }

    // Auto-scroll when new items are added
    LaunchedEffect(logs.size) {
        if (autoScrollEnabled && logs.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(logs.size - 1)
            }
        }
    }

    // Filtered Logs list
    val filteredLogs = remember(logs, selectedFilter) {
        when (selectedFilter) {
            LogFilter.ALL -> logs
            LogFilter.RX -> logs.filter { it.isRx && !it.isSystem }
            LogFilter.TX -> logs.filter { !it.isRx && !it.isSystem }
            LogFilter.SYSTEM -> logs.filter { it.isSystem }
        }
    }

    val timeFormat = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding() // Proper safe inset padding at bottom
        ) {
            // Header Operations Panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Localization.get("terminal_header_title", appLanguage),
                        color = Color(0xFF1D1B20),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (connectionState is ConnectionState.Connected) Color(0xFF21C35E) 
                                    else Color(0xFFB3261E)
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (connectionState) {
                                is ConnectionState.Connected -> Localization.get("terminal_status_connected", appLanguage)
                                is ConnectionState.Connecting -> Localization.get("terminal_status_connecting", appLanguage)
                                else -> Localization.get("terminal_status_disconnected", appLanguage)
                            },
                            color = Color(0xFF49454F),
                            fontSize = 11.sp
                        )
                    }
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LanguageSelector(
                        currentLanguage = appLanguage,
                        onLanguageChange = { viewModel.setLanguage(it) }
                    )
                    // Copy All logs button
                    IconButton(
                        onClick = {
                            if (filteredLogs.isNotEmpty()) {
                                val logText = filteredLogs.joinToString("\n") { log ->
                                    val prefix = if (log.isSystem) "[M]" else if (log.isRx) "[RX]" else "[TX]"
                                    "${timeFormat.format(Date(log.timestamp))} $prefix: ${log.message}"
                                }
                                clipboardManager.setText(AnnotatedString(logText))
                                Toast.makeText(context, Localization.get("terminal_toast_copied", appLanguage), Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xFFEADDFF), RoundedCornerShape(8.dp))
                            .size(40.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy logs", tint = Color(0xFF21005D), modifier = Modifier.size(20.dp))
                    }

                    // Garbage bin clear terminal log button
                    IconButton(
                        onClick = { viewModel.clearLogs() },
                        modifier = Modifier
                            .background(Color(0xFFFFD8E4), RoundedCornerShape(8.dp))
                            .size(40.dp)
                            .testTag("clear_terminal_button")
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear console", tint = Color(0xFFB3261E), modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Filter Chips + Settings Line Scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Filter buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LogFilter.values().forEach { filter ->
                        val isSelected = selectedFilter == filter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFFEADDFF) else Color(0xFFF3EDF7))
                                .clickable { selectedFilter = filter }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = when (filter) {
                                    LogFilter.ALL -> Localization.get("terminal_filter_all", appLanguage)
                                    LogFilter.RX -> "RX"
                                    LogFilter.TX -> "TX"
                                    LogFilter.SYSTEM -> Localization.get("terminal_filter_system", appLanguage)
                                },
                                color = if (isSelected) Color(0xFF21005D) else Color(0xFF49454F),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Autoscroll toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { autoScrollEnabled = !autoScrollEnabled }
                ) {
                    Icon(
                        imageVector = if (autoScrollEnabled) Icons.Default.VerticalAlignBottom else Icons.Default.Pause,
                        contentDescription = "Auto Scroll",
                        tint = if (autoScrollEnabled) Color(0xFF6750A4) else Color(0xFF49454F),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        Localization.get("terminal_autoscroll", appLanguage),
                        color = if (autoScrollEnabled) Color(0xFF21005D) else Color(0xFF49454F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main CLI Screen panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
                    .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1D1B20))
            ) {
                if (filteredLogs.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = Localization.get("terminal_empty", appLanguage),
                            color = Color(0xFF8F9BB3),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredLogs) { log ->
                            TerminalRow(log, timeFormat)
                        }
                    }
                }
            }

            // Quick Horizontal Macros strip (For fast tapping on commands!)
            if (macros.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Macros Quick",
                        tint = Color(0xFF6750A4),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(Localization.get("terminal_quick_commands", appLanguage), color = Color(0xFF49454F), fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp),
                        reverseLayout = false
                    ) {
                        // Let's lay them horizontally using Row inside item
                        item {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                macros.take(6).forEach { macro ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0xFFEADDFF))
                                            .border(1.dp, Color(android.graphics.Color.parseColor(macro.colorHex)), RoundedCornerShape(20.dp))
                                            .clickable {
                                                viewModel.sendCommand(macro.command, macro.isHexMode)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = macro.label,
                                            color = Color(0xFF21005D),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Text Send Terminal Input controls base
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3EDF7))
                    .border(width = (0.5).dp, color = Color(0xFFCAC4D0))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Column {
                    // Line ending selectors & HEX togglers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Ending Char Selector
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.KeyboardTab,
                                contentDescription = "End symbol",
                                tint = Color(0xFF49454F),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = Localization.get("terminal_line_ending", appLanguage),
                                color = Color(0xFF49454F),
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            
                            // Dropdown or sequential selector helper
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFEADDFF))
                                    .clickable {
                                        val values = LineEnding.values()
                                        val nextIndex = (selectedLineEnding.ordinal + 1) % values.size
                                        selectedLineEnding = values[nextIndex]
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = selectedLineEnding.label,
                                    color = Color(0xFF21005D),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // HEX Mode Toggle button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { isHexMode = !isHexMode }
                        ) {
                            Checkbox(
                                checked = isHexMode,
                                onCheckedChange = { isHexMode = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFF6750A4),
                                    uncheckedColor = Color(0xFFCAC4D0),
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier.size(24.dp).padding(end = 4.dp)
                            )
                            Text(
                                Localization.get("terminal_hex_mode", appLanguage),
                                color = if (isHexMode) Color(0xFF6750A4) else Color(0xFF49454F),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Input Text Field Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = if (isHexMode) Localization.get("terminal_placeholder_hex", appLanguage) else Localization.get("terminal_placeholder_text", appLanguage),
                                    color = Color(0xFF49454F)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("terminal_input_field"),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = if (isHexMode) {
                                LocalTextStyle.current.copy(color = Color(0xFF1D1B20), fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                            } else {
                                LocalTextStyle.current.copy(color = Color(0xFF1D1B20), fontSize = 14.sp)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF1D1B20),
                                unfocusedBorderColor = Color(0xFFCAC4D0),
                                focusedBorderColor = Color(0xFF6750A4),
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Send
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (inputText.isNotEmpty()) {
                                        val commandToSend = inputText + selectedLineEnding.suffix
                                        viewModel.sendCommand(commandToSend, isHexMode)
                                        inputText = ""
                                    }
                                }
                            ),
                            singleLine = true
                        )

                        // Send Floating Action style Button
                        IconButton(
                            onClick = {
                                if (inputText.isNotEmpty()) {
                                    val commandToSend = inputText + selectedLineEnding.suffix
                                    viewModel.sendCommand(commandToSend, isHexMode)
                                    inputText = ""
                                }
                            },
                            modifier = Modifier
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF6750A4), Color(0xFF4F378B))
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .size(52.dp)
                                .testTag("send_command_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send Command",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TerminalRow(
    log: TerminalLogEntity,
    timeFormat: SimpleDateFormat
) {
    val dateText = timeFormat.format(Date(log.timestamp))
    
    val color = when {
        log.isSystem -> Color(0xFFC4C7C5)
        log.isRx -> Color(0xFF21C35E) // Bright Green for RX
        else -> Color(0xFF13B5FF)    // Bright Blue for TX
    }
    
    val logPrefix = when {
        log.isSystem -> "🛠️ [SYS]"
        log.isRx -> "⬅️ [RX]"
        else -> "➡️ [TX]"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "$dateText ",
                color = Color(0xFF8F9BB3),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp
            )
            Text(
                text = "$logPrefix ",
                color = color.copy(alpha = 0.8f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
            Text(
                text = log.message,
                color = color,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
