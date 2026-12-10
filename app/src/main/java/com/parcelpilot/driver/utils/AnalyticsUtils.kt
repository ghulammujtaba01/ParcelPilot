package com.parcelpilot.driver.utils

import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.model.ParcelStatus
import com.parcelpilot.driver.model.DriverShift
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DailyDeliveryStats(
    val day: String,
    val date: LocalDate,
    val delivered: Int,
    val failed: Int
)

data class PerformanceStats(
    val totalPackages: Int,
    val delivered: Int,
    val pending: Int,
    val failed: Int,
    val successRate: Double,
    val workingMillis: Long,
    val completedShifts: Int,
    val deliveriesPerHour: Double
)

object AnalyticsUtils {

    private val zone: ZoneId =
        ZoneId.systemDefault()

    fun getDate(timestamp: Long): LocalDate {

        return Instant.ofEpochMilli(timestamp)
            .atZone(zone)
            .toLocalDate()
    }

    fun getStartDate(
        period: String
    ): LocalDate? {

        val today = LocalDate.now(zone)

        return when (period) {

            "Today" -> today

            "Last 7 Days" -> today.minusDays(6)

            else -> null
        }
    }

    fun calculateStats(
        parcels: List<Parcel>,
        shifts: List<DriverShift>,
        period: String
    ): PerformanceStats {

        val startDate = getStartDate(period)

        val today = LocalDate.now(zone)

        val startMillis = startDate
            ?.atStartOfDay(zone)
            ?.toInstant()
            ?.toEpochMilli()

        val endMillis =
            today.plusDays(1)
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()

        fun inPeriod(timestamp: Long?): Boolean {

            if (timestamp == null) return false

            return timestamp < endMillis &&
                    (startMillis == null ||
                            timestamp >= startMillis)
        }

        val delivered = parcels.count {

            it.status == ParcelStatus.DELIVERED &&
                    inPeriod(it.deliveredAt)
        }

        val failed = parcels.count {

            it.status == ParcelStatus.FAILED &&
                    inPeriod(it.failedAt)
        }

        val pending = parcels.count {

            (
                    it.status == ParcelStatus.PENDING ||
                            it.status == ParcelStatus.OUT_FOR_DELIVERY
                    ) && inPeriod(it.createdAt)
        }

        val total = delivered + failed + pending

        val attempted = delivered + failed

        val successRate =
            if (attempted == 0) {

                0.0

            } else {

                delivered.toDouble() /
                        attempted * 100
            }

        val completedShifts = shifts.filter {

            it.endedAt != null &&
                    inPeriod(it.endedAt)
        }

        val workingMillis =
            completedShifts.sumOf {

                it.getWorkingDuration()
            }

        val workingHours =
            workingMillis / 3600000.0

        val deliveriesPerHour =
            if (workingHours > 0) {

                completedShifts.sumOf {
                    it.completedDeliveries
                } / workingHours

            } else {

                0.0
            }

        return PerformanceStats(

            totalPackages = total,

            delivered = delivered,

            pending = pending,

            failed = failed,

            successRate = successRate,

            workingMillis = workingMillis,

            completedShifts =
                completedShifts.size,

            deliveriesPerHour =
                deliveriesPerHour
        )
    }

    fun getWeeklyStats(
        parcels: List<Parcel>
    ): List<DailyDeliveryStats> {

        val today = LocalDate.now(zone)

        val formatter =
            DateTimeFormatter.ofPattern(
                "EEE",
                Locale.CANADA
            )

        return (6 downTo 0).map { offset ->

            val date =
                today.minusDays(offset.toLong())

            val delivered = parcels.count {

                it.status == ParcelStatus.DELIVERED &&

                        it.deliveredAt?.let { time ->

                            getDate(time) == date

                        } == true
            }

            val failed = parcels.count {

                it.status == ParcelStatus.FAILED &&

                        it.failedAt?.let { time ->

                            getDate(time) == date

                        } == true
            }

            DailyDeliveryStats(

                day = date.format(formatter),

                date = date,

                delivered = delivered,

                failed = failed
            )
        }
    }

    fun formatPercentage(
        value: Double
    ): String {

        return String.format(
            Locale.CANADA,
            "%.1f%%",
            value
        )
    }

    fun formatDecimal(
        value: Double
    ): String {

        return String.format(
            Locale.CANADA,
            "%.1f",
            value
        )
    }
}
