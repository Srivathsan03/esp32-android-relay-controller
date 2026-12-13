package com.sri.relay.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sri.relay.ui.screen.SettingsScreen
import com.sri.relay.ui.screen.SwitchScreen
import com.sri.relay.ui.theme.RelayTheme

enum class Screen {
    Switch,
    Settings
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RelayTheme {
                var currentScreen by remember { mutableStateOf(Screen.Switch) }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        Screen.Switch -> SwitchScreen(
                            modifier = Modifier.padding(innerPadding),
                            onNavigateToSettings = { currentScreen = Screen.Settings }
                        )
                        Screen.Settings -> SettingsScreen(
                            modifier = Modifier.padding(innerPadding),
                            onNavigateBack = { currentScreen = Screen.Switch }
                        )
                    }
                }
            }
        }
    }
}
