package com.ferefit.libre.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ferefit.libre.data.AppRepository
import com.ferefit.libre.ui.MetricCard
import com.ferefit.libre.ui.SectionTitle
import com.ferefit.libre.ui.Sparkline
import com.ferefit.libre.ui.WeeklyBarChart

@Composable
fun HealthScreen(repo: AppRepository) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Salud", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                title = "Frecuencia cardiaca",
                value = "${repo.heartRate}",
                unit = "lpm",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Oxígeno en sangre",
                value = "${repo.spo2}",
                unit = "%",
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                title = "Presión arterial",
                value = "${repo.systolic}/${repo.diastolic}",
                unit = "mmHg",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Temperatura",
                value = "${repo.temperature}",
                unit = "°C",
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                title = "Glucosa",
                value = "${repo.glucose}",
                unit = "mg/dL",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Peso",
                value = "%.1f".format(repo.weightKg),
                unit = "kg",
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard(
                title = "Sueño",
                value = "${repo.sleepHours}",
                unit = "horas",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Pasos",
                value = "${repo.steps}",
                unit = "hoy",
                modifier = Modifier.weight(1f),
            )
        }

        SectionTitle("Ritmo cardiaco reciente")
        Card(modifier = Modifier.fillMaxWidth()) {
            Sparkline(
                values = repo.heartRateSeries,
                modifier = Modifier.padding(16.dp),
            )
        }

        SectionTitle("Pasos por día")
        Card(modifier = Modifier.fillMaxWidth()) {
            WeeklyBarChart(
                values = repo.weeklySteps,
                labels = repo.weekLabels,
                modifier = Modifier.padding(16.dp),
            )
        }

        Text(
            text = "Datos de ejemplo local. La lectura real del reloj se activará al identificar su protocolo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
