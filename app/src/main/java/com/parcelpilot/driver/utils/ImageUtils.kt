package com.parcelpilot.driver.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream

object ImageUtils {

    fun bitmapToBase64(
        bitmap: Bitmap
    ): String {

        val outputStream = ByteArrayOutputStream()

        bitmap.compress(

            Bitmap.CompressFormat.JPEG,

            70,

            outputStream
        )

        val byteArray = outputStream.toByteArray()

        return Base64.encodeToString(

            byteArray,

            Base64.NO_WRAP
        )
    }


    fun base64ToBitmap(
        base64String: String?
    ): Bitmap? {

        if (base64String.isNullOrBlank()) {

            return null
        }

        return try {

            val decodedBytes = Base64.decode(

                base64String,

                Base64.DEFAULT
            )

            BitmapFactory.decodeByteArray(

                decodedBytes,

                0,

                decodedBytes.size
            )

        } catch (e: Exception) {

            null
        }
    }
}
