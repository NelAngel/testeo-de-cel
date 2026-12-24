package com.ferefit.libre.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ferefit.libre.data.AppRepository
import com.ferefit.libre.ui.MetricCard
import com.ferefit.libre.ui.SectionTitle
import com.ferefit.libre.ui.WeeklyBarChart
import com.ferefit.libre.ui.formatDuration

@Composable
fun HomeScreen(
    repo: AppRepository,
    deviceConnected: Boolean,
    onOpenDevice: () -> Unit,
) {
    val progress = (repo.steps.toFloat() / repo.dailyGoalSteps.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Hola, ${repo.userName}", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Resumen de hoy",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (deviceConnected) "Reloj conectado" else "Reloj desconectado",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = repo.boundDeviceName ?: "Aún no has vinculado un dispositivo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = onOpenDevice) {
                    Text("Dispositivo")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(108.dp),
                        strokeWidth = 10.dp,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "${repo.steps}", style = MaterialTheme.typography.titleLarge)
                        Text(text = "pasos", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Actividad diaria", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Meta: ${repo.dailyGoalSteps} pasos", style = MaterialTheme.typography.bodySmall)
                    Text(text = "Calorías: ${repo.calories} kcal", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${(progress * 100).toInt()}% completado",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                title = "Pulso",
                value = "${repo.heartRate}",
                unit = "lpm",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Oxígeno",
                value = "${repo.spo2}",
                unit = "%",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Sueño",
                value = "${repo.sleepHours}",
                unit = "h",
                modifier = Modifier.weight(1f),
            )
        }

        SectionTitle("Pasos de la semana")
        Card(modifier = Modifier.fillMaxWidth()) {
            WeeklyBarChart(
                values = repo.weeklySteps,
                labels = repo.weekLabels,
                modifier = Modifier.padding(16.dp),
            )
        }

        SectionTitle("Últimos entrenamientos")
        repo.workouts.take(3).forEach { workout ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = workout.type, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = formatDuration(workout.durationSeconds),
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
