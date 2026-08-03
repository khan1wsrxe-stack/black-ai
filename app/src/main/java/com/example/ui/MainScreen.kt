package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcCyan
import com.example.ui.theme.ArcGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.JarvisTab
import com.example.ui.viewmodel.JarvisViewModel

@Composable
fun MainScreen(viewModel: JarvisViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val isUrduMode by viewModel.isUrduMode.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == JarvisTab.HUD_CORE,
                    onClick = { viewModel.selectTab(JarvisTab.HUD_CORE) },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = "Arc Reactor Core", modifier = Modifier.size(20.dp)) },
                    label = { Text("JARVIS", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ArcCyan,
                        selectedTextColor = ArcCyan,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = DarkCardBorder
                    ),
                    modifier = Modifier.testTag("tab_hud_core")
                )

                NavigationBarItem(
                    selected = selectedTab == JarvisTab.TELEMETRY,
                    onClick = { viewModel.selectTab(JarvisTab.TELEMETRY) },
                    icon = { Icon(Icons.Default.Memory, contentDescription = "System Telemetry", modifier = Modifier.size(20.dp)) },
                    label = { Text("CONTROL", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ArcGold,
                        selectedTextColor = ArcGold,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = DarkCardBorder
                    ),
                    modifier = Modifier.testTag("tab_telemetry")
                )

                NavigationBarItem(
                    selected = selectedTab == JarvisTab.TERMINAL_LOGS,
                    onClick = { viewModel.selectTab(JarvisTab.TERMINAL_LOGS) },
                    icon = { Icon(Icons.Default.Terminal, contentDescription = "Terminal Logs", modifier = Modifier.size(20.dp)) },
                    label = { Text("LOGS", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ArcCyan,
                        selectedTextColor = ArcCyan,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = DarkCardBorder
                    ),
                    modifier = Modifier.testTag("tab_terminal_logs")
                )

                NavigationBarItem(
                    selected = selectedTab == JarvisTab.SETTINGS,
                    onClick = { viewModel.selectTab(JarvisTab.SETTINGS) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings", modifier = Modifier.size(20.dp)) },
                    label = { Text("CONFIG", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ArcGold,
                        selectedTextColor = ArcGold,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = DarkCardBorder
                    ),
                    modifier = Modifier.testTag("tab_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            when (selectedTab) {
                JarvisTab.HUD_CORE -> ArcReactorScreen(viewModel)
                JarvisTab.TELEMETRY -> SystemControlScreen(viewModel)
                JarvisTab.TERMINAL_LOGS -> LogsAndNotesScreen(viewModel)
                JarvisTab.SETTINGS -> SettingsScreen(viewModel)
            }
        }
    }
}
