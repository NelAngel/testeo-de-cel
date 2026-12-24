package com.ferefit.libre.ui.screens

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ferefit.libre.data.AppRepository
import com.ferefit.libre.ui.SectionTitle
import com.ferefit.libre.ui.formatDuration
import kotlinx.coroutines.delay

private val workoutTypes = listOf("Caminata", "Correr", "Ciclismo")

@Composable
fun SportScreen(repo: AppRepository) {
    var selectedType by remember { mutableStateOf(workoutTypes.first()) }
    var active by remember { mutableStateOf(false) }
    var elapsed by remember { mutableStateOf(0) }

    LaunchedEffect(active) {
        while (active) {
            delay(1000)
            elapsed += 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Deporte", style = MaterialTheme.typography.headlineMedium)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = formatDuration(elapsed),
                    style = MaterialTheme.typography.displaySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    workoutTypes.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = {
                                if (!active) selectedType = type
                            },
                            label = { Text(type) },
                            enabled = !active,
                        )
                    }
                }
                if (active) {
                    Button(onClick = {
                        active = false
                        if (elapsed > 0) {
                            repo.addWorkout(selectedType, elapsed)
                        }
                        elapsed = 0
                    }) {
                        Text("Finalizar entrenamiento")
                    }
                } else {
                    Button(onClick = {
                        elapsed = 0
                        active = true
                    }) {
                        Text("Iniciar $selectedType")
                    }
                }
            }
        }

        SectionTitle("Historial")
        repo.workouts.forEach { workout ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = workout.type, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Duración ${formatDuration(workout.durationSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(text = "${workout.calories} kcal", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
