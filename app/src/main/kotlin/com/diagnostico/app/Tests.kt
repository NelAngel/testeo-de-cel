package com.diagnostico.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.diagnostico.core.DiagnosticStatus
import com.diagnostico.hardware.Actuators

enum class Test(val title: String) {
    COLORES("Pantalla: colores"),
    AMOLED("AMOLED Ghost Screen Test"),
    TACTIL("Táctil y multitáctil"),
    VIBRADOR("Vibrador"),
    LINTERNA("Linterna"),
    AUDIO("Altavoces y auricular"),
    MICROFONO("Micrófono"),
    CAMARAS("Cámaras"),
    HUELLA("Lector de huella"),
    BATERIA("Batería y carga"),
    SENSORES("Sensores"),
    WIFI("📶 Wi-Fi"),
    BLUETOOTH("🔷 Bluetooth"),
    GPS("📍 GPS"),
    NFC("💳 NFC"),
    RED("📡 SIM y red móvil"),
    USB("🔌 Puerto USB"),
    BOTONES("🔘 Botones"),
    INFO("Información completa"),
    IMEI("IMEI y OSIPTEL"),
}

private fun gray(percent: Int) = Color(percent / 100f, percent / 100f, percent / 100f)

private val colorPatterns = listOf(
    Color.White, Color.Black, Color.Red, Color.Green, Color.Blue, Color.Yellow,
    Color.Cyan, Color.Magenta, gray(5), gray(10), gray(20), gray(50), gray(75),
)
private val ghostPatterns = listOf(
    Color.Black, gray(5), gray(10), gray(20), Color.White, Color.Red, Color.Green, Color.Blue,
)

@Composable
fun TestScreen(test: Test, onDone: (DiagnosticStatus?) -> Unit) {
    var observing by remember { mutableStateOf(test == Test.COLORES || test == Test.AMOLED || test == Test.TACTIL) }
    var detail by remember { mutableStateOf("") }
    BackHandler { if (observing) observing = false else onDone(null) }
    when {
        observing && test == Test.TACTIL -> TouchTest { detail = it; observing = false }
        observing -> Patterns(if (test == Test.AMOLED) ghostPatterns else colorPatterns) { observing = false }
        else -> Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(test.title, style = MaterialTheme.typography.headlineSmall)
            if (detail.isNotEmpty()) Text(detail)
            if (test == Test.VIBRADOR || test == Test.LINTERNA) ActuatorControls(test)
            if (test == Test.AMOLED) Text(
                "¿Viste sombras, manchas o imágenes fantasma? Una retención temporal puede desaparecer; " +
                    "si persiste, márcalo para revisión."
            )
            if (test == Test.AUDIO) AudioPanel()
            if (test == Test.MICROFONO) MicPanel()
            if (test == Test.CAMARAS) CameraPanel()
            if (test == Test.HUELLA) FingerprintPanel()
            if (test == Test.WIFI) WifiPanel()
            if (test == Test.BLUETOOTH) BluetoothPanel()
            if (test == Test.GPS) GpsPanel()
            if (test == Test.NFC) NfcPanel()
            if (test == Test.RED) NetworkPanel()
            if (test == Test.USB) UsbPanel()
            if (test == Test.BOTONES) ButtonsPanel()
            if (test == Test.BATERIA) BatteryPanel()
            if (test == Test.SENSORES) SensorPanel()
            if (test == Test.INFO || test == Test.IMEI) {
                if (test == Test.INFO) InfoPanel() else ImeiPanel()
                TextButton({ onDone(null) }) { Text("Volver") }
                return@Column
            }
            Text("Tu observación:")
            listOf(
                "Correcto" to DiagnosticStatus.CORRECTO,
                "Con fallo" to DiagnosticStatus.INCORRECTO,
                "Requiere revisión" to DiagnosticStatus.REVISION_MANUAL,
            ).forEach { (label, status) ->
                Button({ onDone(status) }, Modifier.fillMaxWidth()) { Text(label) }
            }
            TextButton({ onDone(null) }) { Text("Volver sin guardar") }
        }
    }
}

@Composable
private fun Immersive() {
    val view = LocalView.current
    DisposableEffect(Unit) {
        val bars = WindowCompat.getInsetsController((view.context as Activity).window, view)
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        bars.hide(WindowInsetsCompat.Type.systemBars())
        view.keepScreenOn = true
        onDispose {
            bars.show(WindowInsetsCompat.Type.systemBars())
            view.keepScreenOn = false
        }
    }
}

@Composable
private fun Patterns(colors: List<Color>, onEnd: () -> Unit) {
    Immersive()
    var index by remember { mutableIntStateOf(0) }
    // Tocar avanza; atrás termina antes.
    Box(Modifier.fillMaxSize().background(colors[index]).clickable {
        if (index < colors.lastIndex) index++ else onEnd()
    })
}

@Composable
private fun TouchTest(onEnd: (String) -> Unit) {
    Immersive()
    val cols = 8
    val rows = 16
    val done = remember { mutableStateListOf<Boolean>().apply { repeat(cols * rows) { add(false) } } }
    var fingers by remember { mutableStateOf(emptyList<Offset>()) }
    var maxFingers by remember { mutableIntStateOf(0) }
    fun summary() = "Cobertura: ${done.count { it } * 100 / done.size} % · Máx. dedos: $maxFingers"
    BackHandler { onEnd(summary()) }

    Canvas(Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitPointerEvent().changes.filter { it.pressed }
                fingers = down.map { it.position }
                maxFingers = maxOf(maxFingers, down.size)
                down.forEach {
                    val x = (it.position.x * cols / size.width).toInt().coerceIn(0, cols - 1)
                    val y = (it.position.y * rows / size.height).toInt().coerceIn(0, rows - 1)
                    done[y * cols + x] = true
                    it.consume()
                }
                if (done.all { it }) onEnd(summary())
            }
        }
    }) {
        val cell = Size(size.width / cols, size.height / rows)
        done.forEachIndexed { i, ok ->
            drawRect(
                if (ok) Color(0xFF2E7D32) else Color(0xFF333333),
                Offset((i % cols) * cell.width, (i / cols) * cell.height),
                Size(cell.width - 2, cell.height - 2),
            )
        }
        fingers.forEach { drawCircle(Color.White, 40f, it) }
    }
}

@Composable
private fun ActuatorControls(test: Test) {
    val context = LocalContext.current
    val hw = remember { Actuators(context.applicationContext) }
    var message by remember { mutableStateOf("") }
    DisposableEffect(Unit) {
        onDispose { hw.stopVibration(); hw.torch(false) }
    }
    if (test == Test.VIBRADOR) {
        if (!hw.hasVibrator) Text("No compatible: no se detecta vibrador.")
        else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ hw.vibrate(longArrayOf(0, 100)) }) { Text("Corta") }
            Button({ hw.vibrate(longArrayOf(0, 1000)) }) { Text("Larga") }
            Button({ hw.vibrate(longArrayOf(0, 200, 150, 200, 150, 500)) }) { Text("Patrón") }
        }
    } else {
        if (!hw.hasFlash) Text("No compatible: no se detecta flash.")
        else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ message = if (hw.torch(true)) "" else "No se pudo encender." }) { Text("Encender") }
            Button({ hw.torch(false) }) { Text("Apagar") }
        }
        Text(message)
    }
}
