package com.ferefit.libre.data

data class Workout(
    val id: Long,
    val type: String,
    val durationSeconds: Int,
    val calories: Int,
    val timestamp: Long,
)

data class AlarmItem(
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
    val label: String,
)

data class WatchFace(
    val id: String,
    val name: String,
    val description: String,
)
