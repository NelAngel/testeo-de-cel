package com.diagnostico.app

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.diagnostico.hardware.batteryInfo
import com.diagnostico.hardware.systemInfo
import kotlinx.coroutines.delay

@Composable
private fun Rows(rows: List<Pair<String, String>>) = rows.forEach { (label, value) ->
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value)
        }
    }
}

@Composable
fun InfoPanel() {
    val context = LocalContext.current
    Rows(remember { systemInfo(context) })
}

@Composable
fun BatteryPanel() {
    val context = LocalContext.current
    var rows by remember { mutableStateOf(batteryInfo(context)) }
    LaunchedEffect(Unit) {
        while (true) { delay(1000); rows = batteryInfo(context) }
    }
    Text("Conecta y desconecta el cargador para comprobar la respuesta.")
    Rows(rows)
}

@Composable
fun SensorPanel() {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(SensorManager::class.java) }
    val sensors = remember { manager.getSensorList(Sensor.TYPE_ALL) }
    var selected by remember { mutableStateOf<Sensor?>(null) }
    var reading by remember { mutableStateOf("") }

    DisposableEffect(selected) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                reading = e.values.joinToString { "%.2f".format(it) }
            }
            override fun onAccuracyChanged(s: Sensor?, accuracy: Int) = Unit
        }
        selected?.let {
            reading = "Esperando datos…"
            if (!manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)) {
                reading = "No se puede leer este sensor."
            }
        }
        onDispose { manager.unregisterListener(listener) }
    }

    Text("${sensors.size} sensores. Toca uno y muévelo o cúbrelo.")
    sensors.forEach { s ->
        OutlinedButton({ selected = s }, Modifier.fillMaxWidth()) { Text(s.name) }
        if (s == selected) Text(
            "Valores: $reading\nFabricante: ${s.vendor} · v${s.version}\n" +
                "Rango: ${s.maximumRange} · Resolución: ${s.resolution} · ${s.power} mA"
        )
    }
}
