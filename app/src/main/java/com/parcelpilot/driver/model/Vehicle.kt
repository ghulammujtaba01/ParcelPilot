package com.parcelpilot.driver.model

data class Vehicle(
    val id: String,
    val name: String,
    val manufacturer: String,
    val year: Int,
    val type: String,
    val color: String,
    val powertrain: String,
    val transmission: String,
    val purpose: String,
    val assignedDriver: String,
    val bluetoothSupported: Boolean,
    val imageResId: Int? = null
)
