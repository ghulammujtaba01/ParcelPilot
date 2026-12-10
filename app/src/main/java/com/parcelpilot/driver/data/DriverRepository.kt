package com.parcelpilot.driver.data

import com.parcelpilot.driver.R
import com.parcelpilot.driver.model.Driver

object DriverRepository {

    private val drivers = listOf(

        Driver(
            id = "PP-DRV-001",
            username = "mujtaba",
            fullName = "Ghulam Mujtaba",
            role = "Lead Delivery Driver",
            email = "mujtaba@example.com",
            location = "Ottawa, Ontario",
            vehicleId = "PP-EV-001",
            photoResId = R.drawable.driver_mujtaba
        ),

        Driver(
            id = "PP-DRV-002",
            username = "sam",
            fullName = "Sam",
            role = "Delivery Driver",
            email = "sam@example.com",
            location = "Ottawa, Ontario",
            vehicleId = "PP-EX-002",
            photoResId = R.drawable.driver_sam
        ),

        Driver(
            id = "PP-DRV-003",
            username = "alex",
            fullName = "Alex Morgan",
            role = "Delivery Driver",
            email = "alex@example.com",
            location = "Ottawa, Ontario",
            vehicleId = "Unassigned"
        ),

        Driver(
            id = "PP-DRV-004",
            username = "daniel",
            fullName = "Daniel Wilson",
            role = "Express Delivery Driver",
            email = "daniel@example.com",
            location = "Ottawa, Ontario",
            vehicleId = "Unassigned"
        )
    )

    fun getDriver(username: String): Driver? {
        return drivers.find {
            it.username.equals(
                username,
                ignoreCase = true
            )
        }
    }

    fun getAllDrivers(): List<Driver> {
        return drivers
    }
}
