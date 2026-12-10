package com.parcelpilot.driver.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.parcelpilot.driver.model.Parcel

@Database(
    entities = [Parcel::class],
    version = 1,
    exportSchema = true
)
abstract class ParcelPilotDatabase : RoomDatabase() {

    abstract fun parcelDao(): ParcelDao

    companion object {

        @Volatile
        private var INSTANCE: ParcelPilotDatabase? = null

        fun getDatabase(
            context: Context
        ): ParcelPilotDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(

                    context.applicationContext,

                    ParcelPilotDatabase::class.java,

                    "parcelpilot_database"

                ).build().also {

                    INSTANCE = it
                }
            }
        }
    }
}
