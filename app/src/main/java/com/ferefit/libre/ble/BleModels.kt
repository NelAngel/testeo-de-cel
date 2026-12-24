package com.ferefit.libre.ble

data class ScannedDevice(
    val name: String?,
    val address: String,
    val rssi: Int,
)

data class GattCharacteristicInfo(
    val uuid: String,
    val properties: Int,
)

data class GattServiceInfo(
    val uuid: String,
    val characteristics: List<GattCharacteristicInfo>,
)
