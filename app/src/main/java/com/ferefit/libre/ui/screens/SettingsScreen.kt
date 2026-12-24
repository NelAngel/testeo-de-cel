package com.ferefit.libre.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ferefit.libre.data.AppRepository
import com.ferefit.libre.ui.SectionTitle
import com.ferefit.libre.ui.ToggleRow

@Composable
fun SettingsScreen(repo: AppRepository) {
    var name by remember { mutableStateOf(repo.userName) }
    var height by remember { mutableStateOf(repo.heightCm.toString()) }
    var weight by remember { mutableStateOf("%.1f".format(repo.weightKg)) }
    var goal by remember { mutableStateOf(repo.dailyGoalSteps.toString()) }
    var metric by remember { mutableStateOf(repo.unitMetric) }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Perfil y ajustes", style = MaterialTheme.typography.headlineMedium)

        SectionTitle("Perfil")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it.filter(Char::isDigit) },
                    label = { Text("Altura (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Peso (kg)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it.filter(Char::isDigit) },
                    label = { Text("Meta diaria de pasos") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                ToggleRow(
                    title = "Unidades métricas",
                    subtitle = "Kilómetros, kilogramos y grados Celsius",
                    checked = metric,
                    onCheckedChange = { metric = it },
                )
                Button(onClick = {
                    repo.saveProfile(
                        name = name.ifBlank { "Usuario" },
                        height = height.toIntOrNull() ?: repo.heightCm,
                        weight = weight.toFloatOrNull() ?: repo.weightKg,
                        goal = goal.toIntOrNull() ?: repo.dailyGoalSteps,
                        metric = metric,
                    )
                    saved = true
                }) {
                    Text("Guardar perfil")
                }
                if (saved) {
                    Text(
                        text = "Perfil guardado",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        SectionTitle("Módulos de la app original en preparación")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "Traducción e IA" to "Traducción en tiempo real y conversaciones",
                    "Mapas y navegación" to "Rutas, GPS y mapas",
                    "Oración y Corán" to "Horarios, qibla y Corán",
                    "Ruido blanco" to "Sonidos para dormir y concentrarse",
                    "Salud femenina" to "Registro y recordatorios",
                    "Tienda de esferas" to "Esferas y fondos personalizados",
                ).forEach { (title, subtitle) ->
                    Column {
                        Text(text = title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        SectionTitle("Acerca de")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "FereFit Libre", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Versión 0.1.0 · Sin anuncios · Implementación propia compatible con relojes de la app Fere fit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
