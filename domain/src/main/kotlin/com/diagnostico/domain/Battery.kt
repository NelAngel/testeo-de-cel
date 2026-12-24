package com.diagnostico.domain

enum class Level { BIEN, ATENCION, MAL, SIN_DATOS }
data class Verdict(val level: Level, val message: String)

/**
 * Orientación sencilla. Los umbrales de ciclos (500 y 800) son referencias
 * generales de esta app, no un límite de cada fabricante.
 */
fun batteryVerdict(cycles: Int?, badHealth: Boolean, celsius: Double?): Verdict {
    val hot = celsius != null && celsius >= 45
    return when {
        badHealth -> Verdict(Level.MAL, "Android avisa de un problema en la batería. Hazla revisar antes de comprar o seguir usando el equipo.")
        cycles != null && cycles >= 800 -> Verdict(Level.MAL, "Batería muy usada ($cycles ciclos). Es probable que dure poco; calcula el costo de cambiarla.")
        hot -> Verdict(Level.ATENCION, "La batería está caliente. Deja enfriar el teléfono y vuelve a medir.")
        cycles != null && cycles >= 500 -> Verdict(Level.ATENCION, "Batería con desgaste ($cycles ciclos). Puede durarte menos que cuando era nueva.")
        cycles != null -> Verdict(Level.BIEN, "Pocos ciclos ($cycles). No se ven señales de mucho desgaste, aunque esto no mide la capacidad real.")
        else -> Verdict(Level.SIN_DATOS, "Este teléfono no entrega los ciclos: no se puede saber el desgaste. No asumas que la batería está bien.")
    }
}
