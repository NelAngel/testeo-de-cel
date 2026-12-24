package com.diagnostico.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class FindImeiTest {
    @Test fun extrae() =
        assertEquals(listOf("490154203237518"), findImeis("IMEI1\n49 015420 323751 8\nSN 123"))
}
