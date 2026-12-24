package com.diagnostico.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.diagnostico.core.DiagnosticStatus
import com.diagnostico.domain.score
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Oscuro como tema principal; el selector llegará con Configuración.
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) { App() }
            }
        }
    }
}

@Composable
private fun App() {
    // Resultados de la sesión; el historial persistente llega con Room.
    var results by rememberSaveable { mutableStateOf(HashMap<Test, DiagnosticStatus>()) }
    var current by rememberSaveable { mutableStateOf<Test?>(null) }
    val test = current
    if (test == null) HomeScreen(results) { current = it }
    else TestScreen(test) { status ->
        if (status != null) results = HashMap(results).apply { put(test, status) }
        current = null
    }
}

@Composable
private fun HomeScreen(
    results: Map<Test, DiagnosticStatus>,
    vm: HomeViewModel = viewModel(),
    onOpen: (Test) -> Unit,
) {
    val info by vm.state.collectAsStateWithLifecycle()
    Column(
        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Diagnóstico HW", style = MaterialTheme.typography.headlineMedium)
        Text("Puntuación: ${score(results.values.toList())?.let { "$it / 100" } ?: "sin datos"}")
        Test.entries.forEach { t ->
            OutlinedButton({ onOpen(t) }, Modifier.fillMaxWidth()) {
                Text(
                    if (t == Test.INFO || t == Test.IMEI) t.title
                    else "${t.title} · ${results[t]?.name?.replace('_', ' ') ?: "NO PROBADO"}"
                )
            }
        }
        listOf(
            "Fabricante" to info.manufacturer,
            "Marca" to info.brand,
            "Modelo" to info.model,
            "Android" to "${info.androidVersion} (API ${info.apiLevel})",
            "Compilación" to info.buildNumber,
            "Arquitecturas" to info.abis.joinToString(),
            "Núcleos disponibles" to info.cpuCores.toString(),
        ).forEach { (label, value) ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(label, style = MaterialTheme.typography.labelMedium)
                    Text(value, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
