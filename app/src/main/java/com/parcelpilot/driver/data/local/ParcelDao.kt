package com.parcelpilot.driver.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.parcelpilot.driver.model.Parcel
import kotlinx.coroutines.flow.Flow

@Dao
interface ParcelDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertParcel(parcel: Parcel): Long


    @Update
    suspend fun updateParcel(parcel: Parcel)


    @Query(
        """
        SELECT * FROM parcels
        WHERE driverId = :driverId
        ORDER BY createdAt DESC
        """
    )
    fun getAllParcels(
        driverId: String
    ): Flow<List<Parcel>>


    @Query(
        """
        SELECT * FROM parcels
        WHERE driverId = :driverId
        AND status IN ('PENDING', 'OUT_FOR_DELIVERY')
        ORDER BY createdAt ASC
        """
    )
    fun getPendingParcels(
        driverId: String
    ): Flow<List<Parcel>>


    @Query(
        """
        SELECT * FROM parcels
        WHERE driverId = :driverId
        AND status = 'DELIVERED'
        ORDER BY deliveredAt DESC
        """
    )
    fun getDeliveredParcels(
        driverId: String
    ): Flow<List<Parcel>>


    @Query(
        """
        SELECT * FROM parcels
        WHERE driverId = :driverId
        AND status = 'FAILED'
        ORDER BY failedAt DESC
        """
    )
    fun getFailedParcels(
        driverId: String
    ): Flow<List<Parcel>>


    @Query(
        """
        SELECT * FROM parcels
        WHERE id = :parcelId
        AND driverId = :driverId
        LIMIT 1
        """
    )
    suspend fun getParcelById(
        parcelId: Long,
        driverId: String
    ): Parcel?


    @Query(
        """
        SELECT * FROM parcels
        WHERE driverId = :driverId
        AND recipientName = :recipientName
        AND address = :address
        AND status IN ('PENDING', 'OUT_FOR_DELIVERY')
        ORDER BY createdAt ASC
        """
    )
    suspend fun findPendingParcels(
        driverId: String,
        recipientName: String,
        address: String
    ): List<Parcel>


    @Query(
        """
        SELECT COUNT(*) FROM parcels
        WHERE driverId = :driverId
        AND status IN ('PENDING', 'OUT_FOR_DELIVERY')
        """
    )
    fun getPendingCount(
        driverId: String
    ): Flow<Int>


    @Query(
        """
        SELECT COUNT(*) FROM parcels
        WHERE driverId = :driverId
        AND status = 'DELIVERED'
        """
    )
    fun getDeliveredCount(
        driverId: String
    ): Flow<Int>


    @Query(
        """
        SELECT COUNT(*) FROM parcels
        WHERE driverId = :driverId
        AND status = 'FAILED'
        """
    )
    fun getFailedCount(
        driverId: String
    ): Flow<Int>


    @Query(
        """
        SELECT * FROM parcels
        WHERE driverId = :driverId
        AND status = 'DELIVERED'
        AND deliveredAt BETWEEN :startTime AND :endTime
        ORDER BY deliveredAt DESC
        """
    )
    fun getDeliveriesBetween(
        driverId: String,
        startTime: Long,
        endTime: Long
    ): Flow<List<Parcel>>


    @Query(
        """
        UPDATE parcels
        SET status = 'DELIVERED',
            deliveredAt = :deliveryTime,
            photoBase64 = :photo,
            deliveryLocation = :location,
            deliveryNotes = :notes,
            deliveryLatitude = :latitude,
            deliveryLongitude = :longitude,
            failureReason = '',
            failedAt = NULL
        WHERE id = :parcelId
        AND driverId = :driverId
        AND status IN ('PENDING', 'OUT_FOR_DELIVERY')
        """
    )
    suspend fun markAsDelivered(
        parcelId: Long,
        driverId: String,
        deliveryTime: Long,
        photo: String,
        location: String,
        notes: String,
        latitude: Double?,
        longitude: Double?
    ): Int


    @Query(
        """
        UPDATE parcels
        SET status = 'FAILED',
            failureReason = :reason,
            deliveryNotes = :notes,
            failedAt = :failedTime
        WHERE id = :parcelId
        AND driverId = :driverId
        AND status IN ('PENDING', 'OUT_FOR_DELIVERY')
        """
    )
    suspend fun markAsFailed(
        parcelId: Long,
        driverId: String,
        reason: String,
        notes: String,
        failedTime: Long
    ): Int


    @Query(
        """
        UPDATE parcels
        SET status = 'PENDING',
            failureReason = '',
            failedAt = NULL
        WHERE id = :parcelId
        AND driverId = :driverId
        AND status = 'FAILED'
        """
    )
    suspend fun retryDelivery(
        parcelId: Long,
        driverId: String
    ): Int


    @Query(
        """
        DELETE FROM parcels
        WHERE id = :parcelId
        AND driverId = :driverId
        AND status = 'PENDING'
        """
    )
    suspend fun deletePendingParcel(
        parcelId: Long,
        driverId: String
    ): Int
}
