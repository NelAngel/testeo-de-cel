package com.ferefit.libre.protocol

object FreeFitCodec {
    const val NOTIFICATION_HEADER_0: Byte = -102
    const val NOTIFICATION_HEADER_1: Byte = 1

    fun sum8(data: ByteArray, from: Int = 0, until: Int = data.size): Byte {
        var sum = 0
        for (index in from until until) {
            sum = (sum + (data[index].toInt() and 0xFF)) and 0xFF
        }
        return sum.toByte()
    }

    fun sum16(data: ByteArray): Int = data.sumOf { it.toInt() and 0xFF }

    fun appendChecksum16(data: ByteArray): ByteArray {
        val sum = sum16(data)
        return data + byteArrayOf(
            (sum and 0xFF).toByte(),
            ((sum shr 8) and 0xFF).toByte(),
        )
    }

    fun buildNotificationFrame(payload: ByteArray, sequence: Int): ByteArray {
        require(sequence in 0..0xFFFE) { "sequence must be in 0..0xFFFE" }
        require(payload.size <= 0xFF) { "payload must fit in one byte length" }
        val nextSequence = sequence + 1
        val frame = ByteArray(payload.size + 6)
        frame[0] = NOTIFICATION_HEADER_0
        frame[1] = NOTIFICATION_HEADER_1
        frame[2] = ((nextSequence shr 8) and 0xFF).toByte()
        frame[3] = (nextSequence and 0xFF).toByte()
        frame[4] = payload.size.toByte()
        payload.copyInto(frame, 5)
        frame[frame.lastIndex] = sum8(frame, 0, frame.lastIndex)
        return frame
    }

    fun verifySum8(frame: ByteArray): Boolean {
        if (frame.size < 2) return false
        return sum8(frame, 0, frame.lastIndex) == frame.last()
    }

    fun initStartFrame(): ByteArray =
        byteArrayOf(FreeFitCommands.INIT_START, 0)
}
