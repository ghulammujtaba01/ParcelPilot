package com.parcelpilot.driver.bluetooth

import java.util.UUID

object BluetoothConstants {

    val TRUCK_SERVICE_UUID: UUID =
        UUID.fromString(
            "00000211-b2d1-43f0-9b88-960cebf8b91e"
        )

    val BATTERY_CHARACTERISTIC_UUID: UUID =
        UUID.fromString(
            "00000212-b2d1-43f0-9b88-960cebf8b91e"
        )

    val POWER_CHARACTERISTIC_UUID: UUID =
        UUID.fromString(
            "00000214-b2d1-43f0-9b88-960cebf8b91e"
        )

    const val SCAN_DURATION = 10000L
}
