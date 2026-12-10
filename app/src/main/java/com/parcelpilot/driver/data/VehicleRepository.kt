package com.parcelpilot.driver.data

import com.parcelpilot.driver.R
import com.parcelpilot.driver.model.Vehicle

object VehicleRepository {

    private val vehicles = listOf(

        Vehicle(
            id = "PP-EV-001",
            name = "Ford E-Transit",
            manufacturer = "Ford",
            year = 2025,
            type = "Electric Delivery Van",
            color = "White",
            powertrain = "Fully Electric",
            transmission = "Automatic",
            purpose = "Commercial Parcel Delivery",
            assignedDriver = "Ghulam Mujtaba",
            bluetoothSupported = true,
            imageResId = R.drawable.ford_etransit
        ),

        Vehicle(
            id = "PP-EX-002",
            name = "Toyota Camry XSE",
            manufacturer = "Toyota",
            year = 2020,
            type = "Express Delivery Sedan",
            color = "White / Black Roof",
            powertrain = "2.5L Gasoline",
            transmission = "Automatic",
            purpose = "Express Parcel Delivery",
            assignedDriver = "Sam",
            bluetoothSupported = false,
            imageResId = R.drawable.toyota_camry
        )
    )

    fun getVehicles(): List<Vehicle> {

        return vehicles
    }

    fun getVehicle(id: String): Vehicle? {

        return vehicles.find {
            it.id == id
        }
    }
}
