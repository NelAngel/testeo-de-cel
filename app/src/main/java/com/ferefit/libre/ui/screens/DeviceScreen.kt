package com.ferefit.libre.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ferefit.libre.ble.BleManager
import com.ferefit.libre.ble.GattServiceInfo
import com.ferefit.libre.ble.ScannedDevice
import com.ferefit.libre.data.AppRepository
import com.ferefit.libre.ui.SectionTitle
import com.ferefit.libre.ui.ToggleRow

@Composable
fun DeviceScreen(
    repo: AppRepository,
    bleManager: BleManager,
    connectedAddress: String?,
    onConnected: (String?) -> Unit,
) {
    val context = LocalContext.current
    val devices = remember { mutableStateListOf<ScannedDevice>() }
    var status by remember { mutableStateOf("Listo para buscar dispositivos") }
    var scanning by remember { mutableStateOf(false) }
    var services by remember { mutableStateOf<List<GattServiceInfo>>(emptyList()) }

    fun requiredPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }

    fun startScan() {
        devices.clear()
        services = emptyList()
        status = "Buscando dispositivos BLE..."
        scanning = true
        bleManager.startScan(
            onDevice = { device ->
                val index = devices.indexOfFirst { it.address == device.address }
                if (index >= 0) devices[index] = device else devices.add(device)
            },
            onError = {
                scanning = false
                status = it
            },
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val denied = result.filterValues { !it }.keys
        if (denied.isEmpty()) {
            startScan()
        } else {
            scanning = false
            status = "Permisos necesarios denegados: ${denied.joinToString()}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Dispositivo", style = MaterialTheme.typography.headlineMedium)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (connectedAddress != null) "Conectado" else "Sin conexión",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = repo.boundDeviceName ?: "Ningún reloj vinculado",
                    style = MaterialTheme.typography.bodyMedium,
                )
                repo.boundDeviceAddress?.let { address ->
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { permissionLauncher.launch(requiredPermissions()) },
                        enabled = !scanning,
                    ) {
                        Text("Buscar")
                    }
                    OutlinedButton(
                        onClick = {
                            bleManager.stopScan()
                            scanning = false
                            status = "Escaneo detenido"
                        },
                        enabled = scanning,
                    ) {
                        Text("Detener")
                    }
                    if (repo.boundDeviceAddress != null) {
                        OutlinedButton(onClick = {
                            bleManager.disconnect()
                            onConnected(null)
                            repo.unbindDevice()
                            services = emptyList()
                            status = "Dispositivo olvidado"
                        }) {
                            Text("Olvidar")
                        }
                    }
                }
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (devices.isNotEmpty()) {
            SectionTitle("Dispositivos encontrados")
            devices.take(20).forEach { device ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        bleManager.stopScan()
                        scanning = false
                        services = emptyList()
                        bleManager.connect(
                            address = device.address,
                            onStatus = { message ->
                                status = message
                                if (message.startsWith("Conectado")) {
                                    repo.bindDevice(device.name, device.address)
                                    onConnected(device.address)
                                } else if (message.startsWith("Desconectado")) {
                                    onConnected(null)
                                }
                            },
                            onServices = { services = it },
                        )
                    },
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = device.name ?: "(sin nombre)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${device.address}   RSSI ${device.rssi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (services.isNotEmpty()) {
            SectionTitle("Servicios GATT")
            services.forEach { service ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = service.uuid, style = MaterialTheme.typography.bodySmall)
                        service.characteristics.forEach { characteristic ->
                            Text(
                                text = "  ${characteristic.uuid}  props=${characteristic.properties}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        SectionTitle("Ajustes del reloj")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                ToggleRow(
                    title = "Levantar muñeca",
                    subtitle = "Encender pantalla al levantar la muñeca",
                    checked = repo.raiseToWake,
                    onCheckedChange = { repo.updateRaiseToWake(it) },
                )
                ToggleRow(
                    title = "No molestar",
                    subtitle = "Silenciar avisos en el reloj",
                    checked = repo.doNotDisturb,
                    onCheckedChange = { repo.updateDoNotDisturb(it) },
                )
                ToggleRow(
                    title = "Alerta anti-pérdida",
                    subtitle = "Avisar si el reloj se aleja",
                    checked = repo.antiLost,
                    onCheckedChange = { repo.updateAntiLost(it) },
                )
                ToggleRow(
                    title = "Notificaciones",
                    subtitle = "Reenviar notificaciones al reloj",
                    checked = repo.notificationsEnabled,
                    onCheckedChange = { repo.updateNotificationsEnabled(it) },
                )
                ToggleRow(
                    title = "Vibrar al buscar teléfono",
                    subtitle = "Vibrar cuando el reloj busca el teléfono",
                    checked = repo.findPhoneVibration,
                    onCheckedChange = { repo.updateFindPhoneVibration(it) },
                )
            }
        }

        SectionTitle("Esferas")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repo.watchFaces.forEach { face ->
                FilterChip(
                    selected = repo.selectedWatchFace == face.id,
                    onClick = { repo.setWatchFace(face.id) },
                    label = { Text(face.name) },
                )
            }
        }
        Text(
            text = repo.watchFaces.firstOrNull { it.id == repo.selectedWatchFace }?.description ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SectionTitle("Alarmas")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                repo.alarms.forEachIndexed { index, alarm ->
                    ToggleRow(
                        title = "%02d:%02d  %s".format(alarm.hour, alarm.minute, alarm.label),
                        subtitle = "Alarma del reloj",
                        checked = alarm.enabled,
                        onCheckedChange = { repo.toggleAlarm(index, it) },
                    )
                }
            }
        }
    }
}
