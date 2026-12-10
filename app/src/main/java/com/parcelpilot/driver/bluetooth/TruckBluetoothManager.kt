package com.parcelpilot.driver.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

@SuppressLint("MissingPermission")
class TruckBluetoothManager(
    context: Context
) {

    private val appContext =
        context.applicationContext

    private val bluetoothManager =
        appContext.getSystemService(
            Context.BLUETOOTH_SERVICE
        ) as BluetoothManager

    private val adapter
        get() = bluetoothManager.adapter

    private val handler =
        Handler(Looper.getMainLooper())

    private var bluetoothGatt: BluetoothGatt? = null

    private var activeScanner: BluetoothLeScanner? = null

    private var batteryCharacteristic:
            BluetoothGattCharacteristic? = null

    private var powerCharacteristic:
            BluetoothGattCharacteristic? = null

    private var operationInProgress = false

    private var batteryFormat = 1

    private var powerFormat = 1

    private var automaticRead = false

    private var pendingBattery: Int? = null

    private var pendingPower: Boolean? = null

    private val notificationQueue =
        ArrayDeque<BluetoothGattCharacteristic>()

    private val notificationDescriptorUuid =
        UUID.fromString(
            "00002902-0000-1000-8000-00805f9b34fb"
        )

    private val _devices =
        MutableStateFlow<List<BluetoothDeviceInfo>>(
            emptyList()
        )

    val devices = _devices.asStateFlow()

    private val _isScanning =
        MutableStateFlow(false)

    val isScanning = _isScanning.asStateFlow()

    private val _isConnected =
        MutableStateFlow(false)

    val isConnected = _isConnected.asStateFlow()

    private val _batteryLevel =
        MutableStateFlow<Int?>(null)

    val batteryLevel = _batteryLevel.asStateFlow()

    private val _powerOn =
        MutableStateFlow<Boolean?>(null)

    val powerOn = _powerOn.asStateFlow()

    private val _connectedDevice =
        MutableStateFlow("")

    val connectedDevice =
        _connectedDevice.asStateFlow()

    private val _status =
        MutableStateFlow("Disconnected")

    val status = _status.asStateFlow()

    private val _busy =
        MutableStateFlow(false)

    val busy = _busy.asStateFlow()

    // Automatically synchronize vehicle information.

    private val autoRefreshRunnable =
        object : Runnable {

            override fun run() {

                if (!_isConnected.value) return

                if (!operationInProgress) {

                    if (!processPendingWrite()) {

                        readVehicleData(
                            automatic = true
                        )
                    }
                }

                handler.postDelayed(
                    this,
                    1000L
                )
            }
        }

    private fun startAutoRefresh() {

        handler.removeCallbacks(
            autoRefreshRunnable
        )

        handler.postDelayed(
            autoRefreshRunnable,
            1000L
        )
    }

    private fun stopAutoRefresh() {

        handler.removeCallbacks(
            autoRefreshRunnable
        )
    }

    private val stopScanRunnable = Runnable {

        stopScan()

        _status.value =
            if (_devices.value.isEmpty()) {

                "No compatible trucks found."

            } else {

                "${_devices.value.size} compatible devices found."
            }
    }

    private val timeoutRunnable = Runnable {

        disconnect()

        _status.value =
            "Bluetooth operation timed out. Reconnect and try again."
    }

    private fun beginOperation(
        silent: Boolean = false
    ) {

        operationInProgress = true

        _busy.value = !silent

        resetTimeout()
    }

    private fun resetTimeout() {

        handler.removeCallbacks(
            timeoutRunnable
        )

        handler.postDelayed(
            timeoutRunnable,
            12000L
        )
    }

    private fun endOperation() {

        operationInProgress = false

        _busy.value = false

        automaticRead = false

        handler.removeCallbacks(
            timeoutRunnable
        )
    }

    fun isBluetoothEnabled(): Boolean {

        return try {

            adapter?.isEnabled == true

        } catch (e: Exception) {

            false
        }
    }

    private val scanCallback =
        object : ScanCallback() {

            override fun onScanResult(
                callbackType: Int,
                result: ScanResult
            ) {

                handler.post {

                    if (!_isScanning.value) {
                        return@post
                    }

                    val device = result.device

                    val name =
                        result.scanRecord?.deviceName
                            ?: device.name
                            ?: "ParcelPilot Truck"

                    val info =
                        BluetoothDeviceInfo(
                            name = name,
                            address = device.address,
                            rssi = result.rssi
                        )

                    val updated =
                        _devices.value.toMutableList()

                    val index =
                        updated.indexOfFirst {

                            it.address == info.address
                        }

                    if (index >= 0) {

                        updated[index] = info

                    } else {

                        updated.add(info)
                    }

                    _devices.value =
                        updated.sortedByDescending {

                            it.rssi
                        }
                }
            }

            override fun onScanFailed(
                errorCode: Int
            ) {

                handler.post {

                    stopScan()

                    _status.value =
                        "Bluetooth scan failed: $errorCode"
                }
            }
        }

    fun startScan() {

        if (
            !BluetoothPermissions.hasPermissions(
                appContext
            )
        ) {

            _status.value =
                "Bluetooth permissions are required."

            return
        }

        if (!isBluetoothEnabled()) {

            _status.value =
                "Please enable Bluetooth first."

            return
        }

        if (
            _isConnected.value ||
            operationInProgress
        ) {

            _status.value =
                "Disconnect the current truck first."

            return
        }

        stopScan()

        _devices.value = emptyList()

        val scanner =
            adapter?.bluetoothLeScanner

        if (scanner == null) {

            _status.value =
                "Bluetooth LE scanner unavailable."

            return
        }

        try {

            val filter =
                ScanFilter.Builder()

                    .setServiceUuid(
                        ParcelUuid(
                            BluetoothConstants
                                .TRUCK_SERVICE_UUID
                        )
                    )

                    .build()

            val settings =
                ScanSettings.Builder()

                    .setScanMode(
                        ScanSettings
                            .SCAN_MODE_LOW_LATENCY
                    )

                    .build()

            activeScanner = scanner

            _isScanning.value = true

            _status.value =
                "Searching for compatible trucks..."

            scanner.startScan(
                listOf(filter),
                settings,
                scanCallback
            )

            handler.postDelayed(
                stopScanRunnable,
                BluetoothConstants.SCAN_DURATION
            )

        } catch (e: Exception) {

            stopScan()

            _status.value =
                "Unable to start Bluetooth scan."
        }
    }

    fun stopScan() {

        handler.removeCallbacks(
            stopScanRunnable
        )

        try {

            activeScanner?.stopScan(
                scanCallback
            )

        } catch (e: Exception) {

            // Scanner may already be stopped.
        }

        activeScanner = null

        _isScanning.value = false
    }

    fun connect(
        deviceInfo: BluetoothDeviceInfo
    ) {

        if (
            !BluetoothPermissions.hasPermissions(
                appContext
            )
        ) {

            _status.value =
                "Bluetooth permissions are required."

            return
        }

        disconnect()

        try {

            val device =
                adapter?.getRemoteDevice(
                    deviceInfo.address
                )

            if (device == null) {

                _status.value =
                    "Bluetooth device unavailable."

                return
            }

            _status.value =
                "Connecting to ${deviceInfo.name}..."

            _connectedDevice.value =
                deviceInfo.name

            beginOperation()

            bluetoothGatt =
                device.connectGatt(
                    appContext,
                    false,
                    gattCallback,
                    BluetoothDevice.TRANSPORT_LE
                )

            if (bluetoothGatt == null) {

                disconnect()

                _status.value =
                    "Unable to create GATT connection."
            }

        } catch (e: Exception) {

            disconnect()

            _status.value =
                "Unable to connect to truck."
        }
    }

    private val gattCallback =
        object : BluetoothGattCallback() {

            override fun onConnectionStateChange(
                gatt: BluetoothGatt,
                status: Int,
                newState: Int
            ) {

                handler.post {

                    if (gatt !== bluetoothGatt) {

                        gatt.close()

                        return@post
                    }

                    if (
                        status ==
                        BluetoothGatt.GATT_SUCCESS &&
                        newState ==
                        BluetoothProfile.STATE_CONNECTED
                    ) {

                        _status.value =
                            "Discovering truck services..."

                        resetTimeout()

                        if (!gatt.discoverServices()) {

                            disconnect()

                            _status.value =
                                "Service discovery could not start."
                        }

                    } else if (
                        newState ==
                        BluetoothProfile.STATE_DISCONNECTED ||
                        status !=
                        BluetoothGatt.GATT_SUCCESS
                    ) {

                        disconnect()

                        _status.value =
                            "Truck disconnected."
                    }
                }
            }

            override fun onServicesDiscovered(
                gatt: BluetoothGatt,
                status: Int
            ) {

                handler.post {

                    if (gatt !== bluetoothGatt) {
                        return@post
                    }

                    if (
                        status !=
                        BluetoothGatt.GATT_SUCCESS
                    ) {

                        disconnect()

                        _status.value =
                            "Service discovery failed."

                        return@post
                    }

                    val service =
                        gatt.getService(
                            BluetoothConstants
                                .TRUCK_SERVICE_UUID
                        )

                    batteryCharacteristic =
                        service?.getCharacteristic(
                            BluetoothConstants
                                .BATTERY_CHARACTERISTIC_UUID
                        )

                    powerCharacteristic =
                        service?.getCharacteristic(
                            BluetoothConstants
                                .POWER_CHARACTERISTIC_UUID
                        )

                    if (
                        batteryCharacteristic == null ||
                        powerCharacteristic == null
                    ) {

                        disconnect()

                        _status.value =
                            "Required truck characteristics not found."

                        return@post
                    }

                    _isConnected.value = true

                    _status.value =
                        "Configuring automatic synchronization..."

                    notificationQueue.clear()

                    listOfNotNull(
                        batteryCharacteristic,
                        powerCharacteristic
                    ).forEach { characteristic ->

                        val properties =
                            characteristic.properties

                        val supportsNotify =
                            properties and
                                    BluetoothGattCharacteristic
                                        .PROPERTY_NOTIFY != 0

                        val supportsIndicate =
                            properties and
                                    BluetoothGattCharacteristic
                                        .PROPERTY_INDICATE != 0

                        if (
                            supportsNotify ||
                            supportsIndicate
                        ) {

                            notificationQueue.addLast(
                                characteristic
                            )
                        }
                    }

                    configureNextNotification(
                        gatt
                    )
                }
            }

            override fun onDescriptorWrite(
                gatt: BluetoothGatt,
                descriptor: BluetoothGattDescriptor,
                status: Int
            ) {

                handler.post {

                    if (gatt !== bluetoothGatt) {
                        return@post
                    }

                    if (
                        descriptor.uuid !=
                        notificationDescriptorUuid
                    ) {
                        return@post
                    }

                    if (
                        status !=
                        BluetoothGatt.GATT_SUCCESS
                    ) {

                        try {

                            gatt.setCharacteristicNotification(
                                descriptor.characteristic,
                                false
                            )

                        } catch (e: Exception) {

                            // Automatic polling remains available.
                        }
                    }

                    configureNextNotification(
                        gatt
                    )
                }
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray
            ) {

                val data = value.copyOf()

                handler.post {

                    if (gatt !== bluetoothGatt) {
                        return@post
                    }

                    updateVehicleValue(
                        characteristic.uuid,
                        data
                    )
                }
            }

            @Deprecated("Used for older Android devices")
            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {

                if (
                    Build.VERSION.SDK_INT <
                    Build.VERSION_CODES.TIRAMISU
                ) {

                    val data =
                        characteristic.value?.copyOf()
                            ?: byteArrayOf()

                    handler.post {

                        if (gatt !== bluetoothGatt) {
                            return@post
                        }

                        updateVehicleValue(
                            characteristic.uuid,
                            data
                        )
                    }
                }
            }

            override fun onCharacteristicRead(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray,
                status: Int
            ) {

                val data = value.copyOf()

                handler.post {

                    handleRead(
                        gatt,
                        characteristic.uuid,
                        data,
                        status
                    )
                }
            }

            @Deprecated("Used for older Android devices")
            override fun onCharacteristicRead(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {

                if (
                    Build.VERSION.SDK_INT <
                    Build.VERSION_CODES.TIRAMISU
                ) {

                    val data =
                        characteristic.value?.copyOf()
                            ?: byteArrayOf()

                    handler.post {

                        handleRead(
                            gatt,
                            characteristic.uuid,
                            data,
                            status
                        )
                    }
                }
            }

            override fun onCharacteristicWrite(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {

                handler.post {

                    if (gatt !== bluetoothGatt) {
                        return@post
                    }

                    endOperation()

                    if (
                        status ==
                        BluetoothGatt.GATT_SUCCESS
                    ) {

                        _status.value =
                            "Vehicle setting updated."

                        if (!processPendingWrite()) {

                            readVehicleData(
                                automatic = false
                            )
                        }

                    } else {

                        _status.value =
                            "Unable to update vehicle setting."

                        processPendingWrite()
                    }
                }
            }
        }

    // Enable notifications or indications when supported.

    @Suppress("DEPRECATION")
    private fun configureNextNotification(
        gatt: BluetoothGatt
    ) {

        if (gatt !== bluetoothGatt) return

        while (notificationQueue.isNotEmpty()) {

            val characteristic =
                notificationQueue.removeFirst()

            val descriptor =
                characteristic.getDescriptor(
                    notificationDescriptorUuid
                ) ?: continue

            try {

                val enabled =
                    gatt.setCharacteristicNotification(
                        characteristic,
                        true
                    )

                if (!enabled) continue

                val supportsNotify =
                    characteristic.properties and
                            BluetoothGattCharacteristic
                                .PROPERTY_NOTIFY != 0

                val descriptorValue =
                    if (supportsNotify) {

                        BluetoothGattDescriptor
                            .ENABLE_NOTIFICATION_VALUE

                    } else {

                        BluetoothGattDescriptor
                            .ENABLE_INDICATION_VALUE
                    }

                resetTimeout()

                val started =
                    if (
                        Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.TIRAMISU
                    ) {

                        gatt.writeDescriptor(
                            descriptor,
                            descriptorValue
                        ) ==
                                BluetoothStatusCodes.SUCCESS

                    } else {

                        descriptor.value =
                            descriptorValue

                        gatt.writeDescriptor(
                            descriptor
                        )
                    }

                if (started) return

                gatt.setCharacteristicNotification(
                    characteristic,
                    false
                )

            } catch (e: Exception) {

                // Continue with automatic polling
                // if notification setup is unavailable.
            }
        }

        endOperation()

        _status.value =
            "Connected • Automatic synchronization active"

        readVehicleData(
            automatic = false
        )

        startAutoRefresh()
    }

    // Updates StateFlow values and automatically
    // refreshes the Jetpack Compose interface.

    private fun updateVehicleValue(
        uuid: UUID,
        value: ByteArray
    ) {

        val number =
            decodeInteger(value)

        when (uuid) {

            BluetoothConstants
                .BATTERY_CHARACTERISTIC_UUID -> {

                if (
                    number != null &&
                    number in 0..100
                ) {

                    batteryFormat = value.size

                    _batteryLevel.value =
                        number
                }
            }

            BluetoothConstants
                .POWER_CHARACTERISTIC_UUID -> {

                if (number == 0 || number == 1) {

                    powerFormat = value.size

                    _powerOn.value =
                        number == 1
                }
            }
        }
    }

    private fun handleRead(
        gatt: BluetoothGatt,
        uuid: UUID,
        value: ByteArray,
        status: Int
    ) {

        if (gatt !== bluetoothGatt) return

        if (
            status !=
            BluetoothGatt.GATT_SUCCESS
        ) {

            endOperation()

            _status.value =
                "Unable to read vehicle information."

            processPendingWrite()

            return
        }

        updateVehicleValue(
            uuid,
            value
        )

        when (uuid) {

            BluetoothConstants
                .BATTERY_CHARACTERISTIC_UUID -> {

                if (
                    pendingBattery != null ||
                    pendingPower != null
                ) {

                    endOperation()

                    if (processPendingWrite()) {
                        return
                    }
                }

                val power =
                    powerCharacteristic

                try {

                    resetTimeout()

                    if (
                        power == null ||
                        !gatt.readCharacteristic(power)
                    ) {

                        endOperation()

                        _status.value =
                            "Unable to read vehicle power."

                        processPendingWrite()
                    }

                } catch (e: Exception) {

                    endOperation()

                    _status.value =
                        "Bluetooth communication error."

                    processPendingWrite()
                }
            }

            BluetoothConstants
                .POWER_CHARACTERISTIC_UUID -> {

                endOperation()

                _status.value =
                    "Connected • Automatic synchronization active"

                processPendingWrite()
            }

            else -> {

                endOperation()

                processPendingWrite()
            }
        }
    }

    fun refresh() {

        readVehicleData(
            automatic = false
        )
    }

    private fun readVehicleData(
        automatic: Boolean
    ) {

        val gatt =
            bluetoothGatt ?: return

        val battery =
            batteryCharacteristic ?: return

        if (
            !_isConnected.value ||
            operationInProgress
        ) return

        try {

            automaticRead = automatic

            beginOperation(
                silent = automatic
            )

            if (!automatic) {

                _status.value =
                    "Reading vehicle information..."
            }

            if (
                !gatt.readCharacteristic(
                    battery
                )
            ) {

                endOperation()

                _status.value =
                    "Unable to read battery level."

                processPendingWrite()
            }

        } catch (e: Exception) {

            endOperation()

            _status.value =
                "Bluetooth communication error."

            processPendingWrite()
        }
    }

    fun setPower(
        enabled: Boolean
    ) {

        if (!_isConnected.value) return

        if (_powerOn.value == null) return

        pendingPower = enabled

        processPendingWrite()
    }

    fun setBatteryLevel(
        level: Int
    ) {

        if (level !in 0..100) return

        if (!_isConnected.value) return

        if (_batteryLevel.value == null) return

        pendingBattery = level

        processPendingWrite()
    }

    // Queue manual writes so they are not lost
    // during automatic Bluetooth reads.

    private fun processPendingWrite(): Boolean {

        if (
            !_isConnected.value ||
            operationInProgress
        ) {

            return false
        }

        val batteryValue =
            pendingBattery

        if (batteryValue != null) {

            pendingBattery = null

            val characteristic =
                batteryCharacteristic

            if (characteristic != null) {

                writeInteger(
                    characteristic,
                    batteryValue,
                    batteryFormat
                )

                return true
            }
        }

        val powerValue =
            pendingPower

        if (powerValue != null) {

            pendingPower = null

            val characteristic =
                powerCharacteristic

            if (characteristic != null) {

                writeInteger(
                    characteristic,
                    if (powerValue) 1 else 0,
                    powerFormat
                )

                return true
            }
        }

        return false
    }

    @Suppress("DEPRECATION")
    private fun writeInteger(
        characteristic: BluetoothGattCharacteristic,
        value: Int,
        format: Int
    ) {

        val gatt =
            bluetoothGatt ?: return

        if (
            !_isConnected.value ||
            operationInProgress
        ) return

        try {

            val bytes =
                encodeInteger(
                    value,
                    format
                )

            beginOperation()

            _status.value =
                "Updating simulated vehicle..."

            val success =
                if (
                    Build.VERSION.SDK_INT >=
                    Build.VERSION_CODES.TIRAMISU
                ) {

                    gatt.writeCharacteristic(
                        characteristic,
                        bytes,
                        BluetoothGattCharacteristic
                            .WRITE_TYPE_DEFAULT
                    ) ==
                            BluetoothStatusCodes.SUCCESS

                } else {

                    characteristic.writeType =
                        BluetoothGattCharacteristic
                            .WRITE_TYPE_DEFAULT

                    characteristic.value = bytes

                    gatt.writeCharacteristic(
                        characteristic
                    )
                }

            if (!success) {

                endOperation()

                _status.value =
                    "Vehicle update could not start."
            }

        } catch (e: Exception) {

            endOperation()

            _status.value =
                "Bluetooth write failed."
        }
    }

    private fun decodeInteger(
        bytes: ByteArray
    ): Int? {

        return when (bytes.size) {

            1 -> bytes[0].toInt() and 0xFF

            2 -> ByteBuffer.wrap(bytes)

                .order(
                    ByteOrder.LITTLE_ENDIAN
                )

                .short.toInt() and 0xFFFF

            4 -> ByteBuffer.wrap(bytes)

                .order(
                    ByteOrder.LITTLE_ENDIAN
                )

                .int

            else -> null
        }
    }

    private fun encodeInteger(
        value: Int,
        format: Int
    ): ByteArray {

        return when (format) {

            2 -> ByteBuffer.allocate(2)

                .order(
                    ByteOrder.LITTLE_ENDIAN
                )

                .putShort(
                    value.toShort()
                )

                .array()

            4 -> ByteBuffer.allocate(4)

                .order(
                    ByteOrder.LITTLE_ENDIAN
                )

                .putInt(value)

                .array()

            else -> byteArrayOf(
                value.toByte()
            )
        }
    }

    fun disconnect() {

        stopScan()

        stopAutoRefresh()

        notificationQueue.clear()

        pendingBattery = null

        pendingPower = null

        val oldGatt =
            bluetoothGatt

        bluetoothGatt = null

        try {

            oldGatt?.disconnect()

            oldGatt?.close()

        } catch (e: Exception) {

            // Connection may already be closed.
        }

        batteryCharacteristic = null

        powerCharacteristic = null

        batteryFormat = 1

        powerFormat = 1

        _isConnected.value = false

        _batteryLevel.value = null

        _powerOn.value = null

        _connectedDevice.value = ""

        endOperation()

        _status.value =
            "Disconnected"
    }

    fun close() {

        disconnect()

        handler.removeCallbacksAndMessages(
            null
        )
    }
}
