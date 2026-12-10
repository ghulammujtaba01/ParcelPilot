package com.parcelpilot.driver.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.parcelpilot.driver.bluetooth.BluetoothDeviceInfo
import com.parcelpilot.driver.bluetooth.TruckBluetoothManager

class BluetoothViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val manager =
        TruckBluetoothManager(application)

    val devices = manager.devices

    val isScanning = manager.isScanning

    val isConnected = manager.isConnected

    val batteryLevel = manager.batteryLevel

    val powerOn = manager.powerOn

    val connectedDevice =
        manager.connectedDevice

    val status = manager.status

    val busy = manager.busy

    fun isBluetoothEnabled(): Boolean {

        return manager.isBluetoothEnabled()
    }

    fun startScan() {

        manager.startScan()
    }

    fun stopScan() {

        manager.stopScan()
    }

    fun connect(device: BluetoothDeviceInfo) {

        manager.connect(device)
    }

    fun disconnect() {

        manager.disconnect()
    }

    fun refresh() {

        manager.refresh()
    }

    fun setPower(enabled: Boolean) {

        manager.setPower(enabled)
    }

    fun setBatteryLevel(level: Int) {

        manager.setBatteryLevel(level)
    }

    override fun onCleared() {

        manager.close()

        super.onCleared()
    }
}
