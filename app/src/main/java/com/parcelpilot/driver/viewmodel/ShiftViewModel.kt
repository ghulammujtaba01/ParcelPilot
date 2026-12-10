package com.parcelpilot.driver.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.parcelpilot.driver.data.local.ShiftRepository
import com.parcelpilot.driver.model.DriverShift
import com.parcelpilot.driver.model.Parcel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ShiftViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        ShiftRepository(application)

    private var activeDriverId: String? = null

    private val _shifts =
        MutableStateFlow<List<DriverShift>>(
            emptyList()
        )

    val shifts = _shifts.asStateFlow()

    private val _currentShift =
        MutableStateFlow<DriverShift?>(null)

    val currentShift =
        _currentShift.asStateFlow()

    private val _currentTime =
        MutableStateFlow(
            System.currentTimeMillis()
        )

    val currentTime =
        _currentTime.asStateFlow()

    private val _message =
        MutableStateFlow("")

    val message = _message.asStateFlow()

    init {

        viewModelScope.launch {

            while (true) {

                _currentTime.value =
                    System.currentTimeMillis()

                delay(1000L)
            }
        }
    }

    fun setDriver(driverId: String?) {

        activeDriverId = driverId

        _message.value = ""

        if (driverId == null) {

            _shifts.value = emptyList()

            _currentShift.value = null

            return
        }

        val records =
            repository.getShifts(driverId)

        _shifts.value = records

        _currentShift.value = records.find {

            it.endedAt == null
        }
    }

    fun startShift() {

        val driverId =
            activeDriverId ?: return

        if (_currentShift.value != null) {

            _message.value =
                "You already have an active shift."

            return
        }

        val shift = DriverShift(

            id = UUID.randomUUID().toString(),

            driverId = driverId,

            startedAt = System.currentTimeMillis()
        )

        updateShift(shift)

        _message.value =
            "Shift started successfully."
    }

    fun startBreak() {

        val shift =
            _currentShift.value ?: return

        if (shift.breakStartedAt != null) return

        val updated = shift.copy(

            breakStartedAt =
                System.currentTimeMillis()
        )

        updateShift(updated)

        _message.value =
            "Break started."
    }

    fun resumeShift() {

        val shift =
            _currentShift.value ?: return

        val breakStart =
            shift.breakStartedAt ?: return

        val duration = (
                System.currentTimeMillis() - breakStart
                ).coerceAtLeast(0L)

        val updated = shift.copy(

            breakStartedAt = null,

            totalBreakMillis =
                shift.totalBreakMillis + duration
        )

        updateShift(updated)

        _message.value =
            "Shift resumed."
    }

    fun endShift(
        parcels: List<Parcel>
    ) {

        val shift =
            _currentShift.value ?: return

        val now =
            System.currentTimeMillis()

        val completed = parcels.count { parcel ->

            parcel.driverId == shift.driverId &&

                    parcel.deliveredAt?.let {

                        it in shift.startedAt..now

                    } == true
        }

        val failed = parcels.count { parcel ->

            parcel.driverId == shift.driverId &&

                    parcel.failedAt?.let {

                        it in shift.startedAt..now

                    } == true
        }

        val updated = shift.copy(

            endedAt = now,

            breakStartedAt = null,

            totalBreakMillis =
                shift.getBreakDuration(now),

            completedDeliveries = completed,

            failedDeliveries = failed
        )

        updateShift(updated)

        _message.value =
            "Shift completed successfully."
    }

    private fun updateShift(
        shift: DriverShift
    ) {

        val driverId =
            activeDriverId ?: return

        val updatedShifts =
            _shifts.value
                .filterNot {

                    it.id == shift.id

                } + shift

        val sorted = updatedShifts.sortedByDescending {

            it.startedAt
        }

        repository.saveShifts(
            driverId,
            sorted
        )

        _shifts.value = sorted

        _currentShift.value = sorted.find {

            it.endedAt == null
        }
    }

    fun clearMessage() {

        _message.value = ""
    }
}
