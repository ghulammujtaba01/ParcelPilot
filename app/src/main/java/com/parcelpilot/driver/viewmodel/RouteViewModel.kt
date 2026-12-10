package com.parcelpilot.driver.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.parcelpilot.driver.model.DeliveryStop
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.model.ParcelStatus
import com.parcelpilot.driver.utils.Coordinates
import com.parcelpilot.driver.utils.LocationUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RouteViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val context = application.applicationContext

    private val _stops =
        MutableStateFlow<List<DeliveryStop>>(emptyList())

    val stops = _stops.asStateFlow()

    private val _currentLocation =
        MutableStateFlow<Coordinates?>(null)

    val currentLocation = _currentLocation.asStateFlow()

    private val _loading =
        MutableStateFlow(false)

    val loading = _loading.asStateFlow()

    private val _message =
        MutableStateFlow("")

    val message = _message.asStateFlow()

    private val _sortedByDistance =
        MutableStateFlow(false)

    val sortedByDistance =
        _sortedByDistance.asStateFlow()

    private val coordinateCache =
        mutableMapOf<String, Coordinates>()

    private var routeJob: Job? = null

    private var activeParcels: List<Parcel> =
        emptyList()

    fun updateParcels(
        parcels: List<Parcel>
    ) {

        activeParcels = parcels.filter {

            it.status == ParcelStatus.PENDING ||
                    it.status == ParcelStatus.OUT_FOR_DELIVERY

        }.sortedBy {
            it.createdAt
        }

        rebuildRoute()
    }

    fun refreshLocation() {

        if (_loading.value) return

        if (
            !LocationUtils.hasLocationPermission(
                context
            )
        ) {

            _message.value =
                "Location permission is required."

            return
        }

        routeJob?.cancel()

        routeJob = viewModelScope.launch {

            _loading.value = true
            _message.value = ""

            try {

                val location =
                    LocationUtils.getCurrentLocation(context)

                if (location == null) {

                    _currentLocation.value = null

                    _message.value =
                        "Unable to obtain location. Check location settings."

                    rebuildRoute()

                    return@launch
                }

                _currentLocation.value = location

                val addresses = activeParcels
                    .map { it.address }
                    .distinct()

                addresses.forEach { address ->

                    if (
                        !coordinateCache.containsKey(address)
                    ) {

                        val coordinates =
                            LocationUtils.getAddressCoordinates(
                                context,
                                address
                            )

                        if (coordinates != null) {

                            coordinateCache[address] =
                                coordinates
                        }
                    }
                }

                _sortedByDistance.value = true

                rebuildRoute()

                _message.value =
                    "Delivery route refreshed."

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _message.value =
                    "Unable to refresh delivery route."

            } finally {

                _loading.value = false
            }
        }
    }

    fun sortByNearest() {

        _sortedByDistance.value = true

        rebuildRoute()
    }

    fun sortByAddedTime() {

        _sortedByDistance.value = false

        rebuildRoute()
    }

    private fun rebuildRoute() {

        val location = _currentLocation.value

        val deliveryStops = activeParcels.map { parcel ->

            val coordinates =
                coordinateCache[parcel.address]

            val distance = if (
                location != null &&
                coordinates != null
            ) {

                LocationUtils.calculateDistance(
                    location,
                    coordinates
                )

            } else {

                null
            }

            DeliveryStop(
                parcel = parcel,
                coordinates = coordinates,
                distanceKm = distance
            )
        }

        _stops.value =
            if (_sortedByDistance.value) {

                deliveryStops.sortedBy {

                    it.distanceKm
                        ?: Double.MAX_VALUE
                }

            } else {

                deliveryStops.sortedBy {

                    it.parcel.createdAt
                }
            }
    }

    fun clearMessage() {

        _message.value = ""
    }

    fun reset() {

        routeJob?.cancel()
        routeJob = null

        activeParcels = emptyList()

        coordinateCache.clear()

        _stops.value = emptyList()

        _currentLocation.value = null

        _sortedByDistance.value = false

        _loading.value = false

        _message.value = ""
    }
}
