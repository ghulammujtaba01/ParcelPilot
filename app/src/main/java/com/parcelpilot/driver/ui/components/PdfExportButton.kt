package com.parcelpilot.driver.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.PdfReportUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PdfExportButton(
    title: String,
    createPdf: () -> File
) {

    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    var exporting by remember {

        mutableStateOf(false)
    }

    Button(
        onClick = {

            if (!exporting) {

                exporting = true

                scope.launch {

                    try {

                        val file = withContext(
                            Dispatchers.IO
                        ) {

                            createPdf()
                        }

                        PdfReportUtils.sharePdf(
                            context,
                            file
                        )

                    } catch (
                        e: CancellationException
                    ) {

                        throw e

                    } catch (e: Exception) {

                        Toast.makeText(
                            context,
                            "Unable to generate PDF: " +
                                    (e.message ?: "Unknown error"),
                            Toast.LENGTH_LONG
                        ).show()

                    } finally {

                        exporting = false
                    }
                }
            }
        },
        enabled = !exporting,
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PilotBlack,
            contentColor = PilotWhite
        )
    ) {

        if (exporting) {

            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = PilotWhite,
                strokeWidth = 2.dp
            )

        } else {

            Icon(
                imageVector =
                    Icons.Default.PictureAsPdf,
                contentDescription = null,
                tint = PilotOrange
            )
        }

        Spacer(
            modifier = Modifier.width(10.dp)
        )

        Text(
            text = if (exporting) {

                "Generating PDF..."

            } else {

                title
            },
            fontWeight = FontWeight.Bold
        )
    }
}
