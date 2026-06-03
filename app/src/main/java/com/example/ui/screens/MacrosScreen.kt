package com.example.ui.screens

import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MacroEntity
import com.example.viewmodel.SerialViewModel
import com.example.viewmodel.AppLanguage
import com.example.ui.Localization
import com.example.ui.components.LanguageSelector

@Composable
fun MacrosScreen(
    viewModel: SerialViewModel,
    modifier: Modifier = Modifier
) {
    val macros by viewModel.macros.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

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
            // Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Localization.get("macros_header_title", appLanguage),
                        color = Color(0xFF1D1B20),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = Localization.get("macros_header_subtitle", appLanguage),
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

                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6750A4),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("add_macro_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Localization.get("macros_button_add", appLanguage), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Macros Grid
            if (macros.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No macros",
                            tint = Color(0xFF49454F),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = Localization.get("macros_empty_title", appLanguage),
                            color = Color(0xFF1D1B20),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Localization.get("macros_empty_desc", appLanguage),
                            color = Color(0xFF49454F),
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(macros) { macro ->
                        MacroGridItem(
                            macro = macro,
                            onSendClick = { viewModel.sendCommand(macro.command, macro.isHexMode) },
                            onDeleteClick = { viewModel.deleteMacro(macro) }
                        )
                    }
                }
            }
        }

        // Add Macro Dialog Modal
        if (showAddDialog) {
            AddMacroDialog(
                appLanguage = appLanguage,
                onDismiss = { showAddDialog = false },
                onSave = { label, cmd, colorHex, isHex ->
                    viewModel.addMacro(label, cmd, colorHex, isHex)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun MacroGridItem(
    macro: MacroEntity,
    onSendClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val parsedColor = remember(macro.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(macro.colorHex))
        } catch (e: Exception) {
            Color(0xFF6750A4) // fallback accent purple
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF3EDF7))
            .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(14.dp))
            .clickable { onSendClick() }
            .padding(14.dp)
            .testTag("macro_item_${macro.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Glow tag indicator
                Box(
                    modifier = Modifier
                        .height(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(parsedColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (macro.isHexMode) "HEX" else "TEXT",
                        color = parsedColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Delete Button Trash Icon
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Macro",
                        tint = Color(0xFFB3261E).copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Label Title
            Text(
                text = macro.label,
                color = Color(0xFF1D1B20),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Command string display box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFFEF7FF))
                    .padding(6.dp)
            ) {
                Text(
                    text = macro.command.replace("\n", "\\n").replace("\r", "\\r"),
                    color = parsedColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AddMacroDialog(
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (label: String, command: String, colorHex: String, isHex: Boolean) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var command by remember { mutableStateOf("") }
    var isHex by remember { mutableStateOf(false) }
    
    val presetColors = listOf("#6750A4", "#039BE5", "#B3261E", "#00897B", "#E65100", "#1D1B20")
    var selectedColorHex by remember { mutableStateOf(presetColors[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = Localization.get("macros_dialog_title", appLanguage),
                color = Color(0xFF1D1B20),
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        containerColor = Color(0xFFFEF7FF),
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Button tag label input
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(Localization.get("macros_dialog_label_hint", appLanguage)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20),
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0)
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Command input field
                OutlinedTextField(
                    value = command,
                    onValueChange = { command = it },
                    label = { Text(Localization.get("macros_dialog_command_hint", appLanguage)) },
                    placeholder = { 
                        Text(
                            if (appLanguage == AppLanguage.BANGLA) "যেমন \\n বা \\r এস্কেপ ক্যারেক্টার ব্যবহারযোগ্য" 
                            else "Escape characters like \\n\\r are supported"
                        ) 
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20),
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F),
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFFCAC4D0)
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace)
                )

                // Hex mode toggle checkbox
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isHex = !isHex }
                ) {
                    Checkbox(
                        checked = isHex,
                        onCheckedChange = { isHex = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF6750A4),
                            uncheckedColor = Color(0xFFCAC4D0),
                            checkmarkColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(Localization.get("macros_dialog_hex_checkbox", appLanguage), color = Color(0xFF1D1B20), fontSize = 14.sp)
                }

                // Accent Palette colors Selection Row
                Column {
                    Text(Localization.get("macros_dialog_theme_color", appLanguage), color = Color(0xFF49454F), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        presetColors.forEach { hex ->
                            val color = Color(android.graphics.Color.parseColor(hex))
                            val isSelected = selectedColorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) Color(0xFF21005D) else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColorHex = hex }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (label.isNotEmpty() && command.isNotEmpty()) {
                        onSave(label, command, selectedColorHex, isHex)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6750A4),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(Localization.get("macros_dialog_create_button", appLanguage), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Localization.get("macros_dialog_cancel_button", appLanguage), color = Color(0xFF49454F))
            }
        }
    )
}
