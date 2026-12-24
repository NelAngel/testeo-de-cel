package com.diagnostico.app

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.diagnostico.core.DiagnosticStatus
import com.diagnostico.domain.score
import com.diagnostico.hardware.batteryInfo
import com.diagnostico.hardware.systemInfo
import java.text.DateFormat
import java.util.Date

private val dark = darkColorScheme(primary = Color(0xFF22D3EE), onPrimary = Color(0xFF00252B),
    background = Color(0xFF0B1220), surface = Color(0xFF0B1220), surfaceVariant = Color(0xFF172136))
private val light = lightColorScheme(primary = Color(0xFF00677A))

class MainActivity : ComponentActivity() {
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val volume = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
        val listener = Keys.listener
        if (!volume || listener == null) return super.dispatchKeyEvent(event)
        if (event.action == KeyEvent.ACTION_DOWN) listener(event.keyCode)
        return true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val system = isSystemInDarkTheme()
            var isDark by rememberSaveable { mutableStateOf(true) }
            MaterialTheme(colorScheme = if (isDark) dark else light) {
                Surface(Modifier.fillMaxSize()) { App { isDark = !isDark } }
            }
        }
    }
}

@Composable
private fun App(toggleTheme: () -> Unit) {
    val context = LocalContext.current
    var results by rememberSaveable { mutableStateOf(HashMap<Test, DiagnosticStatus>()) }
    var current by rememberSaveable { mutableStateOf<Test?>(null) }
    var notes by rememberSaveable { mutableStateOf("") }
    var saved by remember { mutableStateOf(history(context)) }
    val test = current
    if (test != null) {
        TestScreen(test) { status ->
            if (status != null) results = HashMap(results).apply { put(test, status) }
            current = null
        }
        return
    }
    Column(
        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Testeo Lygane", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        TextButton(toggleTheme) { Text("Cambiar tema claro / oscuro") }
        val checks = Test.entries.filter { it != Test.INFO && it != Test.IMEI }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(score(results.values.toList())?.let { "$it / 100" } ?: "Sin evaluar",
                    style = MaterialTheme.typography.headlineMedium)
                Text("${results.size} de ${checks.size} pruebas marcadas. La nota no cubre lo no probado.")
                LinearProgressIndicator({ results.size.toFloat() / checks.size }, Modifier.fillMaxWidth())
            }
        }
        Button({ current = Test.IMEI }, Modifier.fillMaxWidth()) { Text("⚠ Antes de comprar: verifica el IMEI") }
        checks.firstOrNull { it !in results }?.let { next ->
            Button({ current = next }, Modifier.fillMaxWidth()) { Text("Diagnóstico guiado: ${next.title}") }
        }
        Test.entries.forEach { t ->
            val status = results[t]
            Card(onClick = { current = t }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(t.title, style = MaterialTheme.typography.titleMedium)
                    if (t in checks) Text(status?.name?.replace('_', ' ') ?: "NO PROBADO", color = when (status) {
                        DiagnosticStatus.CORRECTO -> Color(0xFF4CAF50)
                        DiagnosticStatus.INCORRECTO -> Color(0xFFEF5350)
                        DiagnosticStatus.REVISION_MANUAL -> Color(0xFFFFA726)
                        else -> Color.Gray
                    })
                }
            }
        }
        OutlinedTextField(notes, { notes = it }, Modifier.fillMaxWidth(), label = { Text("Observaciones del técnico") })
        Button({
            val report = buildString {
                appendLine("TESTEO LYGANE - Informe de diagnóstico")
                appendLine(DateFormat.getDateTimeInstance().format(Date()))
                appendLine("${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} - Android ${android.os.Build.VERSION.RELEASE}")
                appendLine("\nRESULTADOS (observación del usuario)")
                checks.forEach { appendLine("${it.title}: ${results[it]?.name ?: "NO_PROBADO"}") }
                appendLine("\nBATERÍA")
                batteryInfo(context).forEach { appendLine("${it.first}: ${it.second}") }
                appendLine("\nEQUIPO")
                systemInfo(context).forEach { appendLine("${it.first}: ${it.second}") }
                appendLine("\nObservaciones: $notes")
            }
            saved = listOf(report) + saved
            saveHistory(context, saved)
        }, Modifier.fillMaxWidth()) { Text("Guardar informe") }
        TextButton({ results = HashMap(); notes = "" }) { Text("Nuevo diagnóstico") }
        if (saved.isNotEmpty()) Text("Historial", style = MaterialTheme.typography.titleLarge)
        saved.forEach { report ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(report.lines().drop(1).take(2).joinToString("\n"))
                    Row {
                        TextButton({ sharePdf(context, report) }) { Text("Compartir PDF") }
                        TextButton({ saved = saved - report; saveHistory(context, saved) }) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}
