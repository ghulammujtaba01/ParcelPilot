package com.parcelpilot.driver.model

data class DriverShift(

    val id: String,

    val driverId: String,

    val startedAt: Long,

    val endedAt: Long? = null,

    val breakStartedAt: Long? = null,

    val totalBreakMillis: Long = 0L,

    val completedDeliveries: Int = 0,

    val failedDeliveries: Int = 0
) {

    fun getBreakDuration(
        now: Long = System.currentTimeMillis()
    ): Long {

        val currentBreak = breakStartedAt?.let {

            (now - it).coerceAtLeast(0L)

        } ?: 0L

        return totalBreakMillis + currentBreak
    }

    fun getWorkingDuration(
        now: Long = System.currentTimeMillis()
    ): Long {

        val end = endedAt ?: now

        return (
                end - startedAt - getBreakDuration(end)
                ).coerceAtLeast(0L)
    }

    fun getTotalDuration(
        now: Long = System.currentTimeMillis()
    ): Long {

        return (
                (endedAt ?: now) - startedAt
                ).coerceAtLeast(0L)
    }

    val status: String
        get() = when {

            endedAt != null -> "COMPLETED"

            breakStartedAt != null -> "ON_BREAK"

            else -> "ON_DUTY"
        }
}
