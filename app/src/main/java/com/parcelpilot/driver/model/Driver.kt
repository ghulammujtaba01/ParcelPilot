package com.parcelpilot.driver.model

data class Driver(
    val id: String,
    val username: String,
    val fullName: String,
    val role: String,
    val email: String,
    val location: String,
    val vehicleId: String,
    val photoResId: Int? = null
)
