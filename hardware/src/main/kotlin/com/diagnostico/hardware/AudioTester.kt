package com.diagnostico.hardware

import android.annotation.SuppressLint
import android.content.Context
import android.media.*
import android.os.Build
import kotlin.math.*

private const val RATE = 44100

class AudioTester(context: Context) {
    private val manager = context.getSystemService(AudioManager::class.java)

    /** pan: -1 izquierda, 0 ambos, 1 derecha. Bloquea: llamar fuera del hilo principal. */
    fun tone(hz: Int, pan: Int = 0, earpiece: Boolean = false) {
        val data = ShortArray(RATE * 2 * 2) { i ->
            val left = i % 2 == 0
            if ((pan < 0 && !left) || (pan > 0 && left)) 0
            else (sin(2 * PI * hz * (i / 2) / RATE) * 12000).toInt().toShort()
        }
        play(data, AudioFormat.CHANNEL_OUT_STEREO, earpiece)
    }

    fun play(data: ShortArray, channels: Int = AudioFormat.CHANNEL_OUT_MONO, earpiece: Boolean = false) {
        val previousMode = manager.mode
        if (earpiece) routeToEarpiece()
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(
                if (earpiece) AudioAttributes.USAGE_VOICE_COMMUNICATION else AudioAttributes.USAGE_MEDIA
            ).build())
            .setAudioFormat(AudioFormat.Builder().setSampleRate(RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(channels).build())
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(data.size * 2)
            .build()
        try {
            track.write(data, 0, data.size)
            track.play()
            val frames = if (channels == AudioFormat.CHANNEL_OUT_STEREO) data.size / 2 else data.size
            Thread.sleep(frames * 1000L / RATE)
        } finally {
            track.release()
            if (earpiece) {
                if (Build.VERSION.SDK_INT >= 31) manager.clearCommunicationDevice()
                manager.mode = previousMode
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun routeToEarpiece() {
        manager.mode = AudioManager.MODE_IN_COMMUNICATION
        if (Build.VERSION.SDK_INT >= 31) {
            manager.availableCommunicationDevices
                .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                ?.let { manager.setCommunicationDevice(it) }
        } else manager.isSpeakerphoneOn = false
    }

    /** Graba 4 segundos. El llamador debe tener RECORD_AUDIO. */
    @SuppressLint("MissingPermission")
    fun record(): ShortArray {
        val min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val recorder = AudioRecord(MediaRecorder.AudioSource.MIC, RATE,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, max(min, 8192))
        val data = ShortArray(RATE * 4)
        try {
            recorder.startRecording()
            var read = 0
            while (read < data.size) {
                val n = recorder.read(data, read, data.size - read)
                check(n > 0) { "Error de grabación" }
                read += n
            }
        } finally {
            recorder.release()
        }
        return data
    }
}
