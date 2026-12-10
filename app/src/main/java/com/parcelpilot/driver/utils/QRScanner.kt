package com.parcelpilot.driver.utils

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable
fun rememberQRScanner(
    onResult: (String) -> Unit,
    onCancelled: () -> Unit = {}
): () -> Unit {

    val currentOnResult =
        rememberUpdatedState(onResult)

    val currentOnCancelled =
        rememberUpdatedState(onCancelled)

    val launcher =
        rememberLauncherForActivityResult(
            contract = ScanContract()
        ) { result ->

            val content = result.contents

            if (content != null) {

                currentOnResult.value(content)

            } else {

                currentOnCancelled.value()
            }
        }

    return {

        val options = ScanOptions().apply {

            setDesiredBarcodeFormats(
                ScanOptions.QR_CODE
            )

            setPrompt(
                "ParcelPilot • Scan package QR code"
            )

            setBeepEnabled(true)

            setBarcodeImageEnabled(false)

            setOrientationLocked(false)

            setCameraId(0)
        }

        launcher.launch(options)
    }
}
