package com.jashmadhani.gymtracker.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.jashmadhani.gymtracker.viewmodel.AppViewModel

private data class Tab(val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("Dashboard", Icons.Default.Home),
    Tab("Calendar", Icons.Default.CalendarMonth),
    Tab("Protein", Icons.Default.LocalFireDepartment),
    Tab("Settings", Icons.Default.Settings),
)

@Composable
fun MainScreen(vm: AppViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> DashboardScreen(vm)
                1 -> CalendarScreen(vm)
                2 -> ProteinScreen(vm)
                3 -> SettingsScreen(vm)
            }
        }
    }
}
