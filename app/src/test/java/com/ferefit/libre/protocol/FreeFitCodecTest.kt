package com.ferefit.libre.protocol

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeFitCodecTest {
    @Test
    fun initStartMatchesObservedBytes() {
        assertArrayEquals(byteArrayOf(-100, 0), FreeFitCodec.initStartFrame())
    }

    @Test
    fun appendChecksum16UsesLittleEndianUnsignedSum() {
        val input = byteArrayOf(1, 2, 3)
        assertArrayEquals(byteArrayOf(1, 2, 3, 6, 0), FreeFitCodec.appendChecksum16(input))

        val wide = ByteArray(20) { 20 }
        assertEquals(400, FreeFitCodec.sum16(wide))
        val framed = FreeFitCodec.appendChecksum16(wide)
        assertEquals(22, framed.size)
        assertEquals(0x90.toByte(), framed[20])
        assertEquals(0x01.toByte(), framed[21])
    }

    @Test
    fun notificationFrameMatchesObservedLayout() {
        val payload = "hola".toByteArray()
        val frame = FreeFitCodec.buildNotificationFrame(payload, sequence = 2)
        assertEquals((-102).toByte(), frame[0])
        assertEquals(1.toByte(), frame[1])
        assertEquals(0.toByte(), frame[2])
        assertEquals(3.toByte(), frame[3])
        assertEquals(4.toByte(), frame[4])
        assertArrayEquals(payload, frame.copyOfRange(5, 9))
        assertTrue(FreeFitCodec.verifySum8(frame))
        frame[frame.lastIndex] = (frame.last() + 1).toByte()
        assertFalse(FreeFitCodec.verifySum8(frame))
    }

    @Test
    fun notificationFrameRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            FreeFitCodec.buildNotificationFrame(ByteArray(1), sequence = -1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            FreeFitCodec.buildNotificationFrame(ByteArray(256), sequence = 0)
        }
    }
}
