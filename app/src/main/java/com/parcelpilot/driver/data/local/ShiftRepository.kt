package com.parcelpilot.driver.data.local

import android.content.Context
import com.parcelpilot.driver.model.DriverShift
import org.json.JSONArray
import org.json.JSONObject

class ShiftRepository(
    context: Context
) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "parcelpilot_shifts",
            Context.MODE_PRIVATE
        )

    fun saveShifts(
        driverId: String,
        shifts: List<DriverShift>
    ) {

        val array = JSONArray()

        shifts.forEach { shift ->

            val json = JSONObject().apply {

                put("id", shift.id)

                put("driverId", shift.driverId)

                put("startedAt", shift.startedAt)

                put(
                    "endedAt",
                    shift.endedAt ?: JSONObject.NULL
                )

                put(
                    "breakStartedAt",
                    shift.breakStartedAt ?: JSONObject.NULL
                )

                put(
                    "totalBreakMillis",
                    shift.totalBreakMillis
                )

                put(
                    "completedDeliveries",
                    shift.completedDeliveries
                )

                put(
                    "failedDeliveries",
                    shift.failedDeliveries
                )
            }

            array.put(json)
        }

        preferences.edit()
            .putString(
                "shifts_$driverId",
                array.toString()
            )
            .apply()
    }

    fun getShifts(
        driverId: String
    ): List<DriverShift> {

        val saved = preferences.getString(
            "shifts_$driverId",
            "[]"
        ) ?: "[]"

        return try {

            val array = JSONArray(saved)

            val shifts =
                mutableListOf<DriverShift>()

            for (index in 0 until array.length()) {

                val json = array.getJSONObject(index)

                shifts.add(

                    DriverShift(

                        id = json.getString("id"),

                        driverId =
                            json.getString("driverId"),

                        startedAt =
                            json.getLong("startedAt"),

                        endedAt =
                            if (json.isNull("endedAt")) {

                                null

                            } else {

                                json.getLong("endedAt")
                            },

                        breakStartedAt =
                            if (
                                json.isNull("breakStartedAt")
                            ) {

                                null

                            } else {

                                json.getLong(
                                    "breakStartedAt"
                                )
                            },

                        totalBreakMillis =
                            json.optLong(
                                "totalBreakMillis",
                                0L
                            ),

                        completedDeliveries =
                            json.optInt(
                                "completedDeliveries",
                                0
                            ),

                        failedDeliveries =
                            json.optInt(
                                "failedDeliveries",
                                0
                            )
                    )
                )
            }

            shifts.sortedByDescending {

                it.startedAt
            }

        } catch (e: Exception) {

            emptyList()
        }
    }
}
