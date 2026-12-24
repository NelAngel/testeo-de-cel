package com.diagnostico.domain

import org.junit.Assert.*
import org.junit.Test

class BatteryImeiTest {
    @Test fun luhn() {
        assertTrue(isValidImei("490154203237518"))
        assertFalse(isValidImei("490154203237519"))
        assertFalse(isValidImei("123"))
    }
    @Test fun bateria() {
        assertEquals(Level.MAL, batteryVerdict(900, false, 30.0).level)
        assertEquals(Level.SIN_DATOS, batteryVerdict(null, false, 30.0).level)
    }
}
