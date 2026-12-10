package com.parcelpilot.driver.utils

import org.json.JSONObject

data class ScannedParcel(

    val recipientName: String,

    val address: String,

    val rawContent: String
)

object QRCodeParser {

    fun parse(content: String): ScannedParcel? {

        if (content.isBlank()) return null

        val cleanedContent = content.trim()
            .replace('\u201C', '"')
            .replace('\u201D', '"')

        // First try the original JSON.
        parseJson(cleanedContent, content)?.let {

            return it
        }

        // Attempt to repair missing closing characters.
        val repairedContent = repairJson(
            cleanedContent
        ) ?: return null

        return parseJson(
            repairedContent,
            content
        )
    }

    private fun parseJson(
        jsonContent: String,
        originalContent: String
    ): ScannedParcel? {

        return try {

            val json = JSONObject(jsonContent)

            val name = json.optString(
                "Name",
                json.optString("name", "")
            ).trim()

            val address = json.optString(
                "Address",
                json.optString("address", "")
            ).trim()

            if (
                name.isBlank() ||
                address.isBlank() ||
                name.equals("null", ignoreCase = true) ||
                address.equals("null", ignoreCase = true)
            ) {

                null

            } else {

                ScannedParcel(
                    recipientName = name,
                    address = address,
                    rawContent = originalContent.trim()
                )
            }

        } catch (e: Exception) {

            null
        }
    }

    private fun repairJson(
        content: String
    ): String? {

        if (!content.startsWith("{")) {

            return null
        }

        // Only repair the expected Name and Address
        // structure when closing characters are missing.

        val pattern = Regex(
            """^\{\s*"(?:Name|name)"\s*:\s*"([^"\\\r\n]+)"\s*,\s*"(?:Address|address)"\s*:\s*"([^"\\{}\r\n]+)"?\s*\}?\s*$"""
        )

        val match = pattern.matchEntire(content)
            ?: return null

        val name = match.groupValues[1].trim()

        val address = match.groupValues[2].trim()

        if (name.isBlank() || address.isBlank()) {

            return null
        }

        return JSONObject().apply {

            put("Name", name)

            put("Address", address)

        }.toString()
    }
}
