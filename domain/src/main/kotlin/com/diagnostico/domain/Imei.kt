package com.diagnostico.domain

/** Comprueba formato (15 dígitos) y dígito de control Luhn. No prueba autenticidad. */
fun isValidImei(imei: String): Boolean =
    imei.length == 15 && imei.all { it in '0'..'9' } &&
        imei.reversed().mapIndexed { i, c ->
            val n = c.digitToInt() * if (i % 2 == 1) 2 else 1
            if (n > 9) n - 9 else n
        }.sum() % 10 == 0

/** Extrae hasta dos IMEI válidos de un texto reconocido por OCR. */
fun findImeis(text: String): List<String> =
    text.lines().flatMap { line ->
        val exact = Regex("(?<!\\d)\\d{15}(?!\\d)").findAll(line).map { it.value }.toList()
        exact.ifEmpty { listOf(line.filterNot { it == ' ' || it == '-' }) }
    }.filter(::isValidImei).distinct().take(2)
