
package com.parcelpilot.driver.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object NavigationUtils {

    fun navigateToAddress(
        context: Context,
        address: String
    ) {

        if (address.isBlank()) {

            Toast.makeText(
                context,
                "Delivery address unavailable.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val navigationUri = Uri.parse(
            "google.navigation:q=${Uri.encode(address)}&mode=d"
        )

        val mapsIntent = Intent(
            Intent.ACTION_VIEW,
            navigationUri
        ).apply {

            setPackage("com.google.android.apps.maps")
        }

        try {

            context.startActivity(mapsIntent)

        } catch (e: Exception) {

            val browserUri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1" +
                        "&destination=${Uri.encode(address)}" +
                        "&travelmode=driving"
            )

            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                browserUri
            )

            try {

                context.startActivity(browserIntent)

            } catch (e: Exception) {

                Toast.makeText(
                    context,
                    "No navigation application available.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun viewAddress(
        context: Context,
        address: String
    ) {

        val uri = Uri.parse(
            "https://www.google.com/maps/search/?api=1" +
                    "&query=${Uri.encode(address)}"
        )

        try {

            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri)
            )

        } catch (e: Exception) {

            Toast.makeText(
                context,
                "Unable to open map.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
