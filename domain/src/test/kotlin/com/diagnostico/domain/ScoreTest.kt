package com.diagnostico.domain

import com.diagnostico.core.DiagnosticStatus.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScoreTest {
    @Test fun ignoraLoNoProbado() = assertEquals(50, score(listOf(CORRECTO, INCORRECTO, NO_PROBADO)))
    @Test fun sinDatosNoHayNota() = assertNull(score(listOf(NO_COMPATIBLE, NO_PROBADO)))
}
