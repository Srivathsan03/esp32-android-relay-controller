package com.sri.relay.ui.screen

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sri.relay.viewmodel.SwitchViewModel

@Composable
fun SwitchScreen(
    modifier: Modifier = Modifier,
    onNavigateToSettings: (() -> Unit)? = null,
    vm: SwitchViewModel = viewModel()
) {
    val ui by vm.state.collectAsStateWithLifecycle()
    var askPermission by remember { mutableStateOf(true) }
    var granted by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(if (ui.isOn) "ON" else "OFF", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(24.dp))

        Switch(
            checked = ui.isOn,
            onCheckedChange = { vm.set(it) },
            enabled = !ui.loading,
        )

        if (ui.loading) {
            Spacer(Modifier.height(16.dp))
            CircularProgressIndicator()
        }

        if (onNavigateToSettings != null) {
            Spacer(Modifier.height(24.dp))
            TextButton(onClick = onNavigateToSettings) {
                Text("Wi-Fi Settings")
            }
        }

        if (askPermission) {
            RequestNearbyPermission { isGranted ->
                askPermission = false
                granted = isGranted
                if (isGranted) {
                    // start Wi-Fi scan / provisioning here
                }
            }
        }
    }
}

@Composable
fun RequestNearbyPermission(onResult: (Boolean) -> Unit) {
    val permission = when {
        Build.VERSION.SDK_INT >= 37 -> "android.permission.ACCESS_LOCAL_NETWORK"
        Build.VERSION.SDK_INT >= 33 -> Manifest.permission.NEARBY_WIFI_DEVICES
        else -> Manifest.permission.ACCESS_FINE_LOCATION
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        onResult
    )

    LaunchedEffect(Unit) { launcher.launch(permission) }
}