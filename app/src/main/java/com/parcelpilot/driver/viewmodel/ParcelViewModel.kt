package com.parcelpilot.driver.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.parcelpilot.driver.data.ParcelRepository
import com.parcelpilot.driver.data.local.ParcelPilotDatabase
import com.parcelpilot.driver.model.Driver
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.model.ParcelStatus
import com.parcelpilot.driver.utils.QRCodeParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ParcelViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ParcelRepository(
        ParcelPilotDatabase
            .getDatabase(application)
            .parcelDao()
    )

    private val activeDriver =
        MutableStateFlow<Driver?>(null)

    private val _parcels =
        MutableStateFlow<List<Parcel>>(emptyList())

    val parcels = _parcels.asStateFlow()

    private val _message = MutableStateFlow("")
    val message = _message.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    private val _selectedParcel =
        MutableStateFlow<Parcel?>(null)

    val selectedParcel =
        _selectedParcel.asStateFlow()

    private val _matchingParcels =
        MutableStateFlow<List<Parcel>>(emptyList())

    val matchingParcels =
        _matchingParcels.asStateFlow()

    private val _duplicateContent =
        MutableStateFlow<String?>(null)

    val duplicateContent =
        _duplicateContent.asStateFlow()

    private var observeJob: kotlinx.coroutines.Job? = null

    fun setDriver(driver: Driver?) {

        observeJob?.cancel()

        activeDriver.value = driver

        _parcels.value = emptyList()
        _selectedParcel.value = null
        _matchingParcels.value = emptyList()
        _duplicateContent.value = null
        _message.value = ""

        if (driver == null) return

        observeJob = viewModelScope.launch {

            repository.getAllParcels(driver.id)
                .collect { records ->

                    _parcels.value = records
                }
        }
    }

    fun addParcel(
        content: String,
        allowDuplicate: Boolean = false
    ) {

        val driver = activeDriver.value ?: return

        val scanned = QRCodeParser.parse(content)

        if (scanned == null) {

            _message.value =
                "Invalid QR code. Name and Address are required."

            return
        }

        performOperation {

            val existing = repository.findPendingParcels(
                driverId = driver.id,
                recipientName = scanned.recipientName,
                address = scanned.address
            )

            if (
                existing.isNotEmpty() &&
                !allowDuplicate
            ) {

                _duplicateContent.value = content

                _message.value =
                    "A matching parcel already exists."

                return@performOperation
            }

            val parcel = Parcel(
                driverId = driver.id,
                recipientName = scanned.recipientName,
                address = scanned.address,
                qrContent = scanned.rawContent,
                vehicleId = driver.vehicleId
            )

            repository.addParcel(parcel)

            _duplicateContent.value = null

            _message.value =
                "Package added successfully."
        }
    }

    fun confirmDuplicate() {

        val content =
            _duplicateContent.value ?: return

        addParcel(
            content = content,
            allowDuplicate = true
        )
    }

    fun cancelDuplicate() {

        _duplicateContent.value = null
        _message.value = ""
    }

    fun findParcelForDelivery(content: String) {

        val driver = activeDriver.value ?: return

        _selectedParcel.value = null
        _matchingParcels.value = emptyList()

        val scanned = QRCodeParser.parse(content)

        if (scanned == null) {

            _message.value = "Invalid package QR code."

            return
        }

        performOperation {

            val matches = repository.findPendingParcels(
                driverId = driver.id,
                recipientName = scanned.recipientName,
                address = scanned.address
            )

            when (matches.size) {

                0 -> {

                    _message.value =
                        "No pending package found. Add the package first."
                }

                1 -> {

                    _selectedParcel.value = matches.first()

                    _message.value =
                        "Package verified successfully."
                }

                else -> {

                    _matchingParcels.value = matches

                    _message.value =
                        "Multiple matching packages found. Select one."
                }
            }
        }
    }

    fun selectParcel(parcel: Parcel) {

        val driver = activeDriver.value ?: return

        if (parcel.driverId != driver.id) return

        _selectedParcel.value = parcel
        _matchingParcels.value = emptyList()
        _message.value = ""
    }

    fun completeDelivery(
        parcelId: Long,
        photo: String,
        location: String,
        notes: String
    ) {

        val driver = activeDriver.value ?: return

        if (photo.isBlank()) {

            _message.value =
                "A delivery photograph is required."

            return
        }

        performOperation {

            val success = repository.markAsDelivered(
                parcelId = parcelId,
                driverId = driver.id,
                photo = photo,
                location = location,
                notes = notes
            )

            if (success) {

                _selectedParcel.value = null

                _message.value =
                    "Delivery completed successfully!"

            } else {

                _message.value =
                    "Unable to complete this delivery."
            }
        }
    }

    fun failDelivery(
        parcelId: Long,
        reason: String,
        notes: String
    ) {

        val driver = activeDriver.value ?: return

        performOperation {

            val success = repository.markAsFailed(
                parcelId = parcelId,
                driverId = driver.id,
                reason = reason,
                notes = notes
            )

            if (success) {

                _selectedParcel.value = null

                _message.value =
                    "Delivery exception recorded."

            } else {

                _message.value =
                    "Unable to record delivery exception."
            }
        }
    }

    fun retryDelivery(parcelId: Long) {

        val driver = activeDriver.value ?: return

        performOperation {

            val success = repository.retryDelivery(
                parcelId,
                driver.id
            )

            _message.value =
                if (success) {
                    "Package returned to pending deliveries."
                } else {
                    "Unable to retry this package."
                }
        }
    }

    fun deleteParcel(parcelId: Long) {

        val driver = activeDriver.value ?: return

        performOperation {

            val success = repository.deletePendingParcel(
                parcelId,
                driver.id
            )

            _message.value =
                if (success) {
                    "Package removed successfully."
                } else {
                    "Unable to remove this package."
                }
        }
    }

    fun clearSelection() {

        _selectedParcel.value = null
        _matchingParcels.value = emptyList()
        _message.value = ""
    }

    fun clearMessage() {

        _message.value = ""
    }

    private fun performOperation(
        operation: suspend () -> Unit
    ) {

        if (_busy.value) return

        _busy.value = true

        viewModelScope.launch {

            try {

                operation()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _message.value =
                    "Operation failed. Please try again."

            } finally {

                _busy.value = false
            }
        }
    }
}
