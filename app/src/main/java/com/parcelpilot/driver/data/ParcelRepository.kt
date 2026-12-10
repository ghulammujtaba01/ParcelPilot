package com.parcelpilot.driver.data

import com.parcelpilot.driver.data.local.ParcelDao
import com.parcelpilot.driver.model.Parcel

class ParcelRepository(
    private val parcelDao: ParcelDao
) {

    fun getAllParcels(driverId: String) =
        parcelDao.getAllParcels(driverId)


    fun getPendingParcels(driverId: String) =
        parcelDao.getPendingParcels(driverId)


    fun getDeliveredParcels(driverId: String) =
        parcelDao.getDeliveredParcels(driverId)


    fun getFailedParcels(driverId: String) =
        parcelDao.getFailedParcels(driverId)


    fun getPendingCount(driverId: String) =
        parcelDao.getPendingCount(driverId)


    fun getDeliveredCount(driverId: String) =
        parcelDao.getDeliveredCount(driverId)


    fun getFailedCount(driverId: String) =
        parcelDao.getFailedCount(driverId)


    fun getDeliveriesBetween(
        driverId: String,
        startTime: Long,
        endTime: Long
    ) = parcelDao.getDeliveriesBetween(
        driverId,
        startTime,
        endTime
    )


    suspend fun addParcel(parcel: Parcel): Long {

        return parcelDao.insertParcel(parcel)
    }


    suspend fun updateParcel(parcel: Parcel) {

        parcelDao.updateParcel(parcel)
    }


    suspend fun getParcelById(
        parcelId: Long,
        driverId: String
    ): Parcel? {

        return parcelDao.getParcelById(
            parcelId,
            driverId
        )
    }


    suspend fun findPendingParcels(
        driverId: String,
        recipientName: String,
        address: String
    ): List<Parcel> {

        return parcelDao.findPendingParcels(
            driverId,
            recipientName,
            address
        )
    }


    suspend fun markAsDelivered(
        parcelId: Long,
        driverId: String,
        photo: String,
        location: String,
        notes: String,
        latitude: Double? = null,
        longitude: Double? = null
    ): Boolean {

        if (photo.isBlank()) return false

        return parcelDao.markAsDelivered(

            parcelId = parcelId,

            driverId = driverId,

            deliveryTime = System.currentTimeMillis(),

            photo = photo,

            location = location,

            notes = notes,

            latitude = latitude,

            longitude = longitude

        ) > 0
    }


    suspend fun markAsFailed(
        parcelId: Long,
        driverId: String,
        reason: String,
        notes: String
    ): Boolean {

        if (reason.isBlank()) return false

        return parcelDao.markAsFailed(

            parcelId = parcelId,

            driverId = driverId,

            reason = reason,

            notes = notes,

            failedTime = System.currentTimeMillis()

        ) > 0
    }


    suspend fun retryDelivery(
        parcelId: Long,
        driverId: String
    ): Boolean {

        return parcelDao.retryDelivery(
            parcelId,
            driverId
        ) > 0
    }


    suspend fun deletePendingParcel(
        parcelId: Long,
        driverId: String
    ): Boolean {

        return parcelDao.deletePendingParcel(
            parcelId,
            driverId
        ) > 0
    }
}
