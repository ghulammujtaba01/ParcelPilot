package com.parcelpilot.driver.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateTimeUtils {

    fun formatDateTime(timestamp: Long?): String {

        if (timestamp == null) return "Not available"

        val formatter = SimpleDateFormat(

            "MMM d, yyyy • h:mm a",

            Locale.CANADA
        )

        return formatter.format(Date(timestamp))
    }


    fun formatDate(timestamp: Long?): String {

        if (timestamp == null) return "Not available"

        val formatter = SimpleDateFormat(

            "MMMM d, yyyy",

            Locale.CANADA
        )

        return formatter.format(Date(timestamp))
    }


    fun formatTime(timestamp: Long?): String {

        if (timestamp == null) return "Not available"

        val formatter = SimpleDateFormat(

            "h:mm a",

            Locale.CANADA
        )

        return formatter.format(Date(timestamp))
    }


    fun formatDuration(milliseconds: Long): String {

        val totalMinutes =
            milliseconds.coerceAtLeast(0) / 60000

        val hours = totalMinutes / 60

        val minutes = totalMinutes % 60

        return "${hours}h ${minutes}m"
    }
}
