package com.diagnostico.domain

import com.diagnostico.core.DiagnosticStatus
import com.diagnostico.core.DiagnosticStatus.*
import kotlin.math.roundToInt

/**
 * Puntuación 0..100 solo con resultados verificables.
 * No probado, no compatible y revisión manual no penalizan.
 * Devuelve null si no hay nada que puntuar.
 */
fun score(results: List<DiagnosticStatus>): Int? {
    val points = results.mapNotNull {
        when (it) {
            CORRECTO -> 1.0
            ADVERTENCIA -> 0.5
            INCORRECTO -> 0.0
            NO_COMPATIBLE, NO_PROBADO, REVISION_MANUAL -> null
        }
    }
    return if (points.isEmpty()) null else (points.average() * 100).roundToInt()
}
