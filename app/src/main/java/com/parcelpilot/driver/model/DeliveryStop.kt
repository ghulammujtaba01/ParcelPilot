package com.parcelpilot.driver.model

import com.parcelpilot.driver.utils.Coordinates

data class DeliveryStop(

    val parcel: Parcel,

    val coordinates: Coordinates? = null,

    val distanceKm: Double? = null
)
