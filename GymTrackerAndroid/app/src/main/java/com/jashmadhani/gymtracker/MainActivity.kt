package com.jashmadhani.gymtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jashmadhani.gymtracker.ui.screen.MainScreen
import com.jashmadhani.gymtracker.ui.screen.UserPickerScreen
import com.jashmadhani.gymtracker.ui.screen.WelcomeScreen
import com.jashmadhani.gymtracker.ui.theme.GymTrackerTheme
import com.jashmadhani.gymtracker.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymTrackerTheme {
                val vm: AppViewModel = viewModel()
                val appData by vm.appData.collectAsState()

                when {
                    appData.users.isEmpty() -> WelcomeScreen(vm)
                    appData.activeUserId == null -> UserPickerScreen(vm)
                    else -> MainScreen(vm)
                }
            }
        }
    }
}
