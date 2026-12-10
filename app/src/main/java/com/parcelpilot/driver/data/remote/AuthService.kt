
package com.parcelpilot.driver.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object AuthService {

    private const val BASE_URL =
        "http://127.0.0.1:8080"

    suspend fun login(
        username: String,
        password: String
    ): Boolean = withContext(Dispatchers.IO) {

        val url = URL("$BASE_URL/login")

        val connection =
            url.openConnection() as HttpURLConnection

        try {

            connection.requestMethod = "POST"

            connection.connectTimeout = 10000

            connection.readTimeout = 10000

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            connection.doOutput = true

            val requestBody = JSONObject().apply {

                put("username", username)

                put("password", password)
            }

            connection.outputStream.use { stream ->

                stream.write(
                    requestBody.toString()
                        .toByteArray(Charsets.UTF_8)
                )
            }

            if (connection.responseCode != 200) {

                throw IllegalStateException(
                    "Authentication server error."
                )
            }

            val response =
                connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }
                    .trim()

            when (response) {

                "true" -> true

                "false" -> false

                else -> throw IllegalStateException(
                    "Invalid server response."
                )
            }

        } finally {

            connection.disconnect()
        }
    }
}
