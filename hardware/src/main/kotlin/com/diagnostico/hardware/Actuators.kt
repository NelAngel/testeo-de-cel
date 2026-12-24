package com.diagnostico.hardware

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class Actuators(context: Context) {
    private val camera = context.getSystemService(CameraManager::class.java)

    @Suppress("DEPRECATION") // Única vía antes de API 31.
    private val vibrator: Vibrator =
        if (Build.VERSION.SDK_INT >= 31) context.getSystemService(VibratorManager::class.java).defaultVibrator
        else context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    val hasVibrator get() = vibrator.hasVibrator()

    fun vibrate(pattern: LongArray) =
        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))

    fun stopVibration() = vibrator.cancel()

    private fun flashId(): String? = runCatching {
        camera.cameraIdList.firstOrNull {
            camera.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }.getOrNull()

    val hasFlash get() = flashId() != null

    /** Devuelve false si no hay flash o la cámara está ocupada. */
    fun torch(on: Boolean): Boolean {
        val id = flashId() ?: return false
        return runCatching { camera.setTorchMode(id, on) }.isSuccess
    }
}
