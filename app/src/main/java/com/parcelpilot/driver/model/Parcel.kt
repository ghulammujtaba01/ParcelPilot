package com.parcelpilot.driver.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "parcels",
    indices = [
        Index(value = ["driverId"]),
        Index(value = ["status"]),
        Index(value = ["trackingId"], unique = true)
    ]
)
data class Parcel(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val trackingId: String =
        "PP-${UUID.randomUUID().toString().uppercase()}",

    val driverId: String,

    val recipientName: String,

    val address: String,

    val qrContent: String,

    val status: String = ParcelStatus.PENDING,

    val priority: String = "Standard",

    val createdAt: Long = System.currentTimeMillis(),

    val deliveredAt: Long? = null,

    val photoBase64: String? = null,

    val deliveryLocation: String = "",

    val deliveryNotes: String = "",

    val failureReason: String = "",

    val failedAt: Long? = null,

    val deliveryLatitude: Double? = null,

    val deliveryLongitude: Double? = null,

    val vehicleId: String = ""
)

object ParcelStatus {

    const val PENDING = "PENDING"

    const val OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY"

    const val DELIVERED = "DELIVERED"

    const val FAILED = "FAILED"
}
