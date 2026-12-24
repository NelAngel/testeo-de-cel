package com.diagnostico.domain

data class DeviceInfo(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val androidVersion: String,
    val apiLevel: Int,
    val buildNumber: String,
    val abis: List<String>,
    val cpuCores: Int,
)

/** Contrato que implementa la capa de hardware. */
interface DeviceInfoProvider {
    fun read(): DeviceInfo
}
