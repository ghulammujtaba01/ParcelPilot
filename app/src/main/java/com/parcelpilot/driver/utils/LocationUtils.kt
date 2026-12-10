package com.parcelpilot.driver.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class Coordinates(
    val latitude: Double,
    val longitude: Double
)

object LocationUtils {

    fun hasLocationPermission(
        context: Context
    ): Boolean {

        val fineLocation =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        return fineLocation || coarseLocation
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(
        context: Context
    ): Coordinates? {

        if (!hasLocationPermission(context)) {

            return null
        }

        val manager = context.getSystemService(
            Context.LOCATION_SERVICE
        ) as LocationManager

        val providers = manager.getProviders(true)
            .filter {
                it != LocationManager.PASSIVE_PROVIDER
            }

        for (provider in providers) {

            val location = withTimeoutOrNull(8000L) {

                suspendCancellableCoroutine<Location?> {
                        continuation ->

                    val cancellationSignal =
                        CancellationSignal()

                    continuation.invokeOnCancellation {

                        cancellationSignal.cancel()
                    }

                    try {

                        LocationManagerCompat.getCurrentLocation(
                            manager,
                            provider,
                            cancellationSignal,
                            ContextCompat.getMainExecutor(context)
                        ) { result ->

                            if (continuation.isActive) {

                                continuation.resume(result)
                            }
                        }

                    } catch (e: Exception) {

                        if (continuation.isActive) {

                            continuation.resume(null)
                        }
                    }
                }
            }

            if (location != null) {

                return Coordinates(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            }
        }

        return null
    }

    @Suppress("DEPRECATION")
    suspend fun getAddressCoordinates(
        context: Context,
        address: String
    ): Coordinates? = withContext(Dispatchers.IO) {

        try {

            if (!Geocoder.isPresent()) {

                return@withContext null
            }

            val geocoder = Geocoder(
                context,
                Locale.CANADA
            )

            val results = geocoder.getFromLocationName(
                address,
                1
            )

            val result = results?.firstOrNull()

            if (
                result != null &&
                result.hasLatitude() &&
                result.hasLongitude()
            ) {

                Coordinates(
                    latitude = result.latitude,
                    longitude = result.longitude
                )

            } else {

                null
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            null
        }
    }

    fun calculateDistance(
        start: Coordinates,
        destination: Coordinates
    ): Double {

        val results = FloatArray(1)

        Location.distanceBetween(
            start.latitude,
            start.longitude,
            destination.latitude,
            destination.longitude,
            results
        )

        return results[0].toDouble() / 1000.0
    }

    fun formatDistance(
        distance: Double?
    ): String {

        if (distance == null) {

            return "Distance unavailable"
        }

        return if (distance < 1) {

            "${(distance * 1000).toInt()} m"

        } else {

            String.format(
                Locale.CANADA,
                "%.1f km",
                distance
            )
        }
    }
}
