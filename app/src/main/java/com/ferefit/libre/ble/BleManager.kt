package com.ferefit.libre.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.os.Handler
import android.os.Looper

class BleManager(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val manager = appContext.getSystemService(BluetoothManager::class.java)
    val adapter: BluetoothAdapter? = manager?.adapter

    private var scanCallback: ScanCallback? = null
    private var gatt: BluetoothGatt? = null

    @SuppressLint("MissingPermission")
    fun startScan(onDevice: (ScannedDevice) -> Unit, onError: (String) -> Unit) {
        val currentAdapter = adapter
        if (currentAdapter == null || !currentAdapter.isEnabled) {
            onError("Bluetooth desactivado")
            return
        }
        val scanner = currentAdapter.bluetoothLeScanner
        if (scanner == null) {
            onError("Escaneo BLE no disponible")
            return
        }
        stopScan()
        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val device = result.device
                mainHandler.post {
                    onDevice(ScannedDevice(device.name, device.address, result.rssi))
                }
            }

            override fun onScanFailed(errorCode: Int) {
                mainHandler.post { onError("Error de escaneo BLE: $errorCode") }
            }
        }
        scanCallback = callback
        scanner.startScan(callback)
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        val callback = scanCallback ?: return
        scanCallback = null
        adapter?.bluetoothLeScanner?.stopScan(callback)
    }

    @SuppressLint("MissingPermission")
    fun connect(
        address: String,
        onStatus: (String) -> Unit,
        onServices: (List<GattServiceInfo>) -> Unit,
    ) {
        val currentAdapter = adapter
        if (currentAdapter == null) {
            onStatus("Bluetooth no disponible")
            return
        }
        val device = currentAdapter.getRemoteDevice(address)
        disconnect()
        onStatus("Conectando a $address...")
        val callback = object : BluetoothGattCallback() {
            override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
                when (newState) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        mainHandler.post { onStatus("Conectado, descubriendo servicios...") }
                        g.discoverServices()
                    }
                    BluetoothProfile.STATE_DISCONNECTED -> {
                        mainHandler.post { onStatus("Desconectado (estado $status)") }
                    }
                }
            }

            override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    mainHandler.post { onStatus("Error descubriendo servicios: $status") }
                    return
                }
                val services = g.services.map { service ->
                    GattServiceInfo(
                        uuid = service.uuid.toString(),
                        characteristics = service.characteristics.map { characteristic ->
                            GattCharacteristicInfo(
                                uuid = characteristic.uuid.toString(),
                                properties = characteristic.properties,
                            )
                        },
                    )
                }
                mainHandler.post {
                    onServices(services)
                    onStatus("Servicios descubiertos: ${services.size}")
                }
            }
        }
        gatt = device.connectGatt(appContext, false, callback, BluetoothDevice.TRANSPORT_LE)
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        val current = gatt ?: return
        gatt = null
        current.disconnect()
        current.close()
    }
}
