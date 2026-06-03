package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.SerialViewModel
import com.example.ui.Localization

@Composable
fun MainScreen(
    viewModel: SerialViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    val appLanguage by viewModel.appLanguage.collectAsState()

    val tabs = remember(appLanguage) {
        listOf(
            TabItem(Localization.get("tab_devices", appLanguage), Icons.Default.Bluetooth, "devices_tab"),
            TabItem(Localization.get("tab_terminal", appLanguage), Icons.Default.Terminal, "terminal_tab"),
            TabItem(Localization.get("tab_macros", appLanguage), Icons.Default.Bolt, "macros_tab"),
            TabItem(Localization.get("tab_about", appLanguage), Icons.Default.Info, "about_tab")
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF)),
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF3EDF7),
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars, // Proper safe notch handling
                modifier = Modifier.height(72.dp)
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) MaterialTheme.typography.labelLarge.fontWeight else MaterialTheme.typography.labelMedium.fontWeight
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF21005D),
                            selectedTextColor = Color(0xFF21005D),
                            indicatorColor = Color(0xFFEADDFF),
                            unselectedIconColor = Color(0xFF49454F),
                            unselectedTextColor = Color(0xFF49454F)
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.statusBars // Prevents status bar overlapping
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DeviceListScreen(viewModel = viewModel)
                1 -> TerminalScreen(viewModel = viewModel)
                2 -> MacrosScreen(viewModel = viewModel)
                3 -> AboutScreen(viewModel = viewModel)
            }
        }
    }
}

data class TabItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
