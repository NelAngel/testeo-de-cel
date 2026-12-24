package com.diagnostico.hardware

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.opengl.EGL14
import android.opengl.GLES20
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.view.Display
import java.io.File
import java.util.Locale

private const val NA = "No disponible"
private fun gb(bytes: Long) = String.format(Locale.getDefault(), "%.2f GB", bytes / 1e9)

fun systemInfo(context: Context): List<Pair<String, String>> {
    val mem = ActivityManager.MemoryInfo()
    context.getSystemService(ActivityManager::class.java).getMemoryInfo(mem)
    val disk = StatFs(Environment.getDataDirectory().path)
    val display = context.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
    val freqs = (0 until Runtime.getRuntime().availableProcessors()).joinToString("\n") { i ->
        val khz = runCatching {
            File("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq").readText().trim().toLong()
        }.getOrNull()
        "Núcleo $i: ${khz?.let { "máx. ${it / 1000} MHz" } ?: NA}"
    }
    return listOf(
        "Procesador" to if (Build.VERSION.SDK_INT >= 31) "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}" else Build.HARDWARE,
        "Frecuencias de CPU" to freqs,
        "GPU" to gpu(),
        "RAM total / disponible" to "${gb(mem.totalMem)} / ${gb(mem.availMem)}",
        "Almacenamiento (datos) total / libre" to "${gb(disk.totalBytes)} / ${gb(disk.availableBytes)}",
        "Resolución" to "${display.mode.physicalWidth} × ${display.mode.physicalHeight}",
        "Densidad" to "${context.resources.displayMetrics.densityDpi} dpi",
        "Frecuencia actual" to "${display.mode.refreshRate.toInt()} Hz",
        "Frecuencias compatibles" to display.supportedModes.map { it.refreshRate.toInt() }.distinct().joinToString { "$it Hz" },
        "Kernel" to (System.getProperty("os.version") ?: NA),
        "Parche de seguridad" to Build.VERSION.SECURITY_PATCH,
        "Hardware / producto" to "${Build.HARDWARE} / ${Build.PRODUCT}",
    )
}

/** Crea un contexto EGL mínimo para consultar la GPU y lo libera. */
private fun gpu(): String = runCatching {
    val d = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
    val v = IntArray(2)
    check(EGL14.eglInitialize(d, v, 0, v, 1))
    val configs = arrayOfNulls<android.opengl.EGLConfig>(1)
    val n = IntArray(1)
    EGL14.eglChooseConfig(d, intArrayOf(EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
        EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT, EGL14.EGL_NONE), 0, configs, 0, 1, n, 0)
    val ctx = EGL14.eglCreateContext(d, configs[0], EGL14.EGL_NO_CONTEXT,
        intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0)
    val surface = EGL14.eglCreatePbufferSurface(d, configs[0],
        intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE), 0)
    check(EGL14.eglMakeCurrent(d, surface, surface, ctx))
    val text = listOf(GLES20.GL_VENDOR, GLES20.GL_RENDERER, GLES20.GL_VERSION)
        .joinToString("\n") { GLES20.glGetString(it) ?: NA }
    EGL14.eglMakeCurrent(d, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
    EGL14.eglDestroySurface(d, surface)
    EGL14.eglDestroyContext(d, ctx)
    text
}.getOrDefault(NA)

fun batteryInfo(context: Context): List<Pair<String, String>> {
    val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        ?: return listOf("Batería" to NA)
    fun x(key: String) = i.getIntExtra(key, -1)
    val current = context.getSystemService(BatteryManager::class.java)
        .getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
    val cycles = if (Build.VERSION.SDK_INT >= 34) x(BatteryManager.EXTRA_CYCLE_COUNT) else -1
    return listOf(
        "Nivel" to "${x(BatteryManager.EXTRA_LEVEL) * 100 / x(BatteryManager.EXTRA_SCALE).coerceAtLeast(1)} %",
        "Estado" to when (x(BatteryManager.EXTRA_STATUS)) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Cargando"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Descargando"
            BatteryManager.BATTERY_STATUS_FULL -> "Completa"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Sin cargar"
            else -> NA
        },
        "Alimentación" to when (x(BatteryManager.EXTRA_PLUGGED)) {
            BatteryManager.BATTERY_PLUGGED_AC -> "Cargador"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Inalámbrica"
            0 -> "Desconectado"
            else -> "Otra"
        },
        "Temperatura" to "${x(BatteryManager.EXTRA_TEMPERATURE) / 10.0} °C",
        "Voltaje" to "${x(BatteryManager.EXTRA_VOLTAGE)} mV",
        "Corriente (valor del sistema, unidad varía según fabricante)" to
            if (current == Int.MIN_VALUE || current == 0) NA else current.toString(),
        "Salud según Android" to when (x(BatteryManager.EXTRA_HEALTH)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Buena"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Sobrecalentada"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Agotada"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Sobrevoltaje"
            else -> NA
        },
        "Tecnología" to (i.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: NA),
        "Ciclos" to if (cycles > 0) cycles.toString() else NA,
    )
}

data class BatteryWear(val cycles: Int?, val badHealth: Boolean, val celsius: Double?)

fun batteryWear(context: Context): BatteryWear {
    val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val cycles = if (Build.VERSION.SDK_INT >= 34) i?.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1) else null
    val health = i?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
    val temp = i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
    return BatteryWear(
        cycles = cycles?.takeIf { it > 0 },
        badHealth = health == BatteryManager.BATTERY_HEALTH_DEAD ||
            health == BatteryManager.BATTERY_HEALTH_OVERHEAT ||
            health == BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE ||
            health == BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE,
        celsius = temp?.takeIf { it > 0 }?.div(10.0),
    )
}
