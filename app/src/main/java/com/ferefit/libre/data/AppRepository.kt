package com.ferefit.libre.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ferefit_libre", Context.MODE_PRIVATE)

    var userName by mutableStateOf(prefs.getString("user_name", "Usuario") ?: "Usuario")
    var heightCm by mutableStateOf(prefs.getInt("height_cm", 170))
    var weightKg by mutableStateOf(prefs.getFloat("weight_kg", 72.4f))
    var dailyGoalSteps by mutableStateOf(prefs.getInt("goal_steps", 8000))
    var unitMetric by mutableStateOf(prefs.getBoolean("unit_metric", true))
    var boundDeviceName by mutableStateOf(prefs.getString("device_name", null))
    var boundDeviceAddress by mutableStateOf(prefs.getString("device_address", null))
    var selectedWatchFace by mutableStateOf(prefs.getString("watch_face", "clasico") ?: "clasico")
    var raiseToWake by mutableStateOf(prefs.getBoolean("raise_to_wake", true))
    var doNotDisturb by mutableStateOf(prefs.getBoolean("dnd", false))
    var antiLost by mutableStateOf(prefs.getBoolean("anti_lost", false))
    var notificationsEnabled by mutableStateOf(prefs.getBoolean("notifications", true))
    var findPhoneVibration by mutableStateOf(prefs.getBoolean("find_phone", true))

    val steps = 6842
    val calories = 312
    val heartRate = 72
    val spo2 = 98
    val systolic = 120
    val diastolic = 80
    val temperature = 36.5
    val glucose = 95
    val sleepHours = 7.2

    val weeklySteps = listOf(5200, 7400, 6800, 9100, 10200, 8400, 6842)
    val weekLabels = listOf("L", "M", "X", "J", "V", "S", "D")
    val heartRateSeries = listOf(64, 68, 70, 66, 74, 79, 72, 70, 76, 72, 69, 71)

    val watchFaces = listOf(
        WatchFace("clasico", "Clásico", "Analógico con fecha"),
        WatchFace("deportivo", "Deportivo", "Pasos, ritmo y batería"),
        WatchFace("minimalista", "Minimalista", "Solo hora y minutos"),
    )

    val workouts = mutableStateListOf(
        Workout(1, "Caminata", 2_340, 148, 1_760_000_000_000),
        Workout(2, "Ciclismo", 3_600, 420, 1_759_913_600_000),
        Workout(3, "Correr", 1_560, 260, 1_759_827_200_000),
    )

    val alarms = mutableStateListOf(
        AlarmItem(7, 0, true, "Despertar"),
        AlarmItem(22, 30, false, "Dormir"),
    )

    fun saveProfile(name: String, height: Int, weight: Float, goal: Int, metric: Boolean) {
        userName = name
        heightCm = height
        weightKg = weight
        dailyGoalSteps = goal
        unitMetric = metric
        prefs.edit()
            .putString("user_name", name)
            .putInt("height_cm", height)
            .putFloat("weight_kg", weight)
            .putInt("goal_steps", goal)
            .putBoolean("unit_metric", metric)
            .apply()
    }

    fun bindDevice(name: String?, address: String) {
        val resolvedName = name?.takeIf { it.isNotBlank() } ?: "Dispositivo $address"
        boundDeviceName = resolvedName
        boundDeviceAddress = address
        prefs.edit()
            .putString("device_name", resolvedName)
            .putString("device_address", address)
            .apply()
    }

    fun unbindDevice() {
        boundDeviceName = null
        boundDeviceAddress = null
        prefs.edit()
            .remove("device_name")
            .remove("device_address")
            .apply()
    }

    fun setWatchFace(id: String) {
        selectedWatchFace = id
        prefs.edit().putString("watch_face", id).apply()
    }

    fun updateRaiseToWake(value: Boolean) {
        raiseToWake = value
        prefs.edit().putBoolean("raise_to_wake", value).apply()
    }

    fun updateDoNotDisturb(value: Boolean) {
        doNotDisturb = value
        prefs.edit().putBoolean("dnd", value).apply()
    }

    fun updateAntiLost(value: Boolean) {
        antiLost = value
        prefs.edit().putBoolean("anti_lost", value).apply()
    }

    fun updateNotificationsEnabled(value: Boolean) {
        notificationsEnabled = value
        prefs.edit().putBoolean("notifications", value).apply()
    }

    fun updateFindPhoneVibration(value: Boolean) {
        findPhoneVibration = value
        prefs.edit().putBoolean("find_phone", value).apply()
    }

    fun toggleAlarm(index: Int, enabled: Boolean) {
        val current = alarms[index]
        alarms[index] = current.copy(enabled = enabled)
    }

    fun addWorkout(type: String, durationSeconds: Int) {
        val minutes = durationSeconds / 60
        val calories = when (type) {
            "Correr" -> minutes * 9
            "Ciclismo" -> minutes * 7
            else -> minutes * 4
        }
        val nextId = (workouts.maxOfOrNull { it.id } ?: 0) + 1
        workouts.add(
            0,
            Workout(
                id = nextId,
                type = type,
                durationSeconds = durationSeconds,
                calories = calories,
                timestamp = System.currentTimeMillis(),
            ),
        )
    }
}
