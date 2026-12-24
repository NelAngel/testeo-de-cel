package com.ferefit.libre

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.ferefit.libre.ble.BleManager
import com.ferefit.libre.data.AppRepository
import com.ferefit.libre.ui.screens.DeviceScreen
import com.ferefit.libre.ui.screens.HealthScreen
import com.ferefit.libre.ui.screens.HomeScreen
import com.ferefit.libre.ui.screens.SettingsScreen
import com.ferefit.libre.ui.screens.SportScreen
import com.ferefit.libre.ui.theme.FereFitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = AppRepository(applicationContext)
        setContent {
            FereFitTheme {
                MainApp(repository)
            }
        }
    }
}

private enum class AppTab(val label: String) {
    Home("Inicio"),
    Health("Salud"),
    Sport("Deporte"),
    Device("Reloj"),
    Settings("Ajustes"),
}

@Composable
private fun MainApp(repo: AppRepository) {
    val context = LocalContext.current
    val bleManager = remember { BleManager(context) }
    var tab by remember { mutableStateOf(AppTab.Home) }
    var connectedAddress by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = {
                            Icon(
                                imageVector = when (item) {
                                    AppTab.Home -> Icons.Filled.Home
                                    AppTab.Health -> Icons.Filled.Favorite
                                    AppTab.Sport -> Icons.Filled.DirectionsRun
                                    AppTab.Device -> Icons.Filled.Watch
                                    AppTab.Settings -> Icons.Filled.Settings
                                },
                                contentDescription = item.label,
                            )
                        },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (tab) {
                AppTab.Home -> HomeScreen(
                    repo = repo,
                    deviceConnected = connectedAddress != null,
                    onOpenDevice = { tab = AppTab.Device },
                )
                AppTab.Health -> HealthScreen(repo)
                AppTab.Sport -> SportScreen(repo)
                AppTab.Device -> DeviceScreen(
                    repo = repo,
                    bleManager = bleManager,
                    connectedAddress = connectedAddress,
                    onConnected = { connectedAddress = it },
                )
                AppTab.Settings -> SettingsScreen(repo)
            }
        }
    }
}
