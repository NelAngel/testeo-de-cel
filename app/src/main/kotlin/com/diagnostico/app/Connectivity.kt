package com.diagnostico.app

import android.Manifest
import android.app.Activity
import android.bluetooth.*
import android.content.*
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.location.*
import android.net.*
import android.net.wifi.WifiManager
import android.nfc.NfcAdapter
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import android.view.KeyEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.diagnostico.hardware.batteryInfo
import kotlinx.coroutines.delay

object Keys { var listener: ((Int) -> Unit)? = null }

private fun yes(v: Boolean) = if (v) "Sí" else "No"

@Composable
private fun SettingsButton(label: String, action: String) {
    val context = LocalContext.current
    OutlinedButton({ runCatching { context.startActivity(Intent(action)) } }) { Text(label) }
}

@Composable
private fun WithPermissions(permissions: List<String>, content: @Composable () -> Unit) {
    val context = LocalContext.current
    fun all() = permissions.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    var granted by remember { mutableStateOf(all()) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted = all() }
    if (granted) content() else Button({ ask.launch(permissions.toTypedArray()) }) { Text("Dar permisos para probar") }
}

/** Refresca el texto cada segundo. */
@Composable
private fun Live(read: () -> String) {
    var text by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) { text = runCatching(read).getOrDefault("No disponible"); delay(1000) }
    }
    Text(text)
}

@Suppress("DEPRECATION")
@Composable
fun WifiPanel() {
    val context = LocalContext.current
    val wifi = context.applicationContext.getSystemService(WifiManager::class.java)
    val net = context.getSystemService(ConnectivityManager::class.java)
    Live {
        val caps = net.getNetworkCapabilities(net.activeNetwork)
        val onWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        "Wi-Fi encendido: ${yes(wifi.isWifiEnabled)}\nConectado por Wi-Fi: ${yes(onWifi)}\n" +
            "Internet verificado (red activa): ${yes(caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true)}" +
            if (onWifi) "\nSeñal: ${wifi.connectionInfo.rssi} dBm\nEnlace: ${wifi.connectionInfo.linkSpeed} Mbps" else ""
    }
    SettingsButton("Ajustes de Wi-Fi", Settings.ACTION_WIFI_SETTINGS)
}

@Composable
fun BluetoothPanel() {
    val context = LocalContext.current
    val adapter = context.getSystemService(BluetoothManager::class.java).adapter
    if (adapter == null) { Text("No compatible."); return }
    val needed = if (Build.VERSION.SDK_INT >= 31)
        listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
    else listOf(Manifest.permission.ACCESS_FINE_LOCATION)
    WithPermissions(needed) {
        var found by remember { mutableStateOf(setOf<String>()) }
        var message by remember { mutableStateOf("") }
        DisposableEffect(Unit) {
            val receiver = object : BroadcastReceiver() {
                @Suppress("DEPRECATION", "MissingPermission")
                override fun onReceive(c: Context, i: Intent) {
                    val d: BluetoothDevice = i.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE) ?: return
                    found = found + "${d.name ?: "Sin nombre"} · ${d.address}"
                }
            }
            ContextCompat.registerReceiver(context, receiver, IntentFilter(BluetoothDevice.ACTION_FOUND), ContextCompat.RECEIVER_EXPORTED)
            onDispose {
                context.unregisterReceiver(receiver)
                runCatching { adapter.cancelDiscovery() }
            }
        }
        Button({
            message = if (runCatching { adapter.startDiscovery() }.getOrDefault(false)) "Buscando…"
            else "Enciende Bluetooth (y ubicación en Android antiguo)."
        }) { Text("Buscar dispositivos") }
        Text(message)
        found.forEach { Text(it) }
        SettingsButton("Emparejar y conectar", Settings.ACTION_BLUETOOTH_SETTINGS)
    }
}

@Composable
fun GpsPanel() = WithPermissions(listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) {
    val context = LocalContext.current
    var position by remember { mutableStateOf("Esperando señal… prueba al aire libre.") }
    var satellites by remember { mutableStateOf("") }
    DisposableEffect(Unit) {
        val manager = context.getSystemService(LocationManager::class.java)
        val listener = object : LocationListener {
            override fun onLocationChanged(l: Location) {
                position = "${l.latitude}, ${l.longitude}\nPrecisión: ${l.accuracy} m"
            }
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) { position = "Activa la ubicación." }
            @Deprecated("Android antiguo")
            override fun onStatusChanged(p: String?, s: Int, e: android.os.Bundle?) = Unit
        }
        val gnss = object : GnssStatus.Callback() {
            override fun onSatelliteStatusChanged(s: GnssStatus) {
                satellites = "Satélites visibles: ${s.satelliteCount} · usados: ${(0 until s.satelliteCount).count { s.usedInFix(it) }}"
            }
        }
        try {
            manager.registerGnssStatusCallback(gnss, android.os.Handler(context.mainLooper))
            manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, listener)
        } catch (e: SecurityException) { position = "Falta permiso." }
        catch (e: IllegalArgumentException) { position = "No compatible: sin GPS." }
        onDispose {
            manager.removeUpdates(listener)
            manager.unregisterGnssStatusCallback(gnss)
        }
    }
    Text(position)
    Text(satellites)
}

@Composable
fun NfcPanel() {
    val context = LocalContext.current
    val adapter = remember { NfcAdapter.getDefaultAdapter(context) }
    if (adapter == null) { Text("No compatible: este teléfono no tiene NFC."); return }
    var message by remember { mutableStateOf("Acerca una etiqueta NFC tuya a la parte trasera.") }
    DisposableEffect(Unit) {
        val activity = context as Activity
        adapter.enableReaderMode(activity, { activity.runOnUiThread { message = "Etiqueta detectada: NFC lee." } },
            NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_NFC_V, null)
        onDispose { adapter.disableReaderMode(activity) }
    }
    Live { if (adapter.isEnabled) "NFC encendido" else "NFC apagado" }
    Text(message)
    SettingsButton("Ajustes de NFC", Settings.ACTION_NFC_SETTINGS)
}

@Composable
fun NetworkPanel() {
    val phone = LocalContext.current.getSystemService(TelephonyManager::class.java)
    Live {
        "SIM: ${if (phone.simState == TelephonyManager.SIM_STATE_READY) "Lista" else "No detectada o bloqueada"}\n" +
            "Operador: ${phone.networkOperatorName.ifEmpty { "Sin red" }}\nRanuras/módems: ${if (Build.VERSION.SDK_INT >= 30) phone.activeModemCount.toString() else "No disponible"}"
    }
    Text("Para comprobar llamadas y datos, haz una llamada y navega sin Wi-Fi con cada chip.")
}

@Composable
fun UsbPanel() {
    val context = LocalContext.current
    val usb = context.getSystemService(UsbManager::class.java)
    Live {
        val power = batteryInfo(context).toMap()["Alimentación"]
        "Alimentación: $power\nAccesorios OTG detectados: ${usb?.deviceList?.size ?: 0}"
    }
    Text("Que cargue no prueba los datos: conecta a una PC y copia un archivo.")
}

@Composable
fun ButtonsPanel() {
    val context = LocalContext.current
    var seen by remember { mutableStateOf(setOf<String>()) }
    DisposableEffect(Unit) {
        Keys.listener = { code ->
            seen = seen + if (code == KeyEvent.KEYCODE_VOLUME_UP) "Volumen +" else "Volumen −"
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) { seen = seen + "Encendido (pantalla apagada)" }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
        onDispose { Keys.listener = null; context.unregisterReceiver(receiver) }
    }
    Text("Presiona Volumen +, Volumen − y Encendido; luego desbloquea.")
    seen.forEach { Text("✔ $it") }
}
