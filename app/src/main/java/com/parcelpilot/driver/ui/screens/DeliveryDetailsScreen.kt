package com.parcelpilot.driver.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.components.PdfExportButton
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.DateTimeUtils
import com.parcelpilot.driver.utils.ImageUtils
import com.parcelpilot.driver.utils.PdfReportUtils

@Composable
fun DeliveryDetailsScreen(
    parcel: Parcel,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val photo = remember(parcel.photoBase64) {

        ImageUtils.base64ToBitmap(
            parcel.photoBase64
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PilotBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        ScreenHeader(
            title = "Delivery Details",
            subtitle = "Digital delivery confirmation",
            onBack = onBack
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor =
                    PilotGreen.copy(alpha = 0.1f)
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector =
                        Icons.Default.CheckCircle,
                    contentDescription =
                        "Successfully delivered",
                    tint = PilotGreen,
                    modifier = Modifier.size(60.dp)
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "Successfully Delivered",
                    color = PilotGreen,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = DateTimeUtils.formatDateTime(
                        parcel.deliveredAt
                    ),
                    color = PilotGray,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Photographic Proof",
            color = PilotBlack,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (photo != null) {

            Image(
                bitmap = photo.asImageBitmap(),
                contentDescription =
                    "Delivery confirmation photograph",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(
                        RoundedCornerShape(20.dp)
                    ),
                contentScale = ContentScale.Fit
            )

        } else {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        PilotWhite,
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = PilotGray
                    )

                    Text(
                        text = "Photograph unavailable",
                        color = PilotGray,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Delivery information",
            color = PilotBlack,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotWhite
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                DetailRow(
                    "Tracking ID",
                    parcel.trackingId
                )

                DetailRow(
                    "Recipient",
                    parcel.recipientName
                )

                DetailRow(
                    "Delivery address",
                    parcel.address
                )

                DetailRow(
                    "Delivery date",
                    DateTimeUtils.formatDate(
                        parcel.deliveredAt
                    )
                )

                DetailRow(
                    "Delivery time",
                    DateTimeUtils.formatTime(
                        parcel.deliveredAt
                    )
                )

                DetailRow(
                    "Delivered by",
                    parcel.driverId
                )

                DetailRow(
                    "Vehicle",
                    parcel.vehicleId.ifBlank {
                        "Unassigned"
                    }
                )

                DetailRow(
                    "Delivery location",
                    parcel.deliveryLocation.ifBlank {
                        "Not specified"
                    }
                )

                DetailRow(
                    "Driver notes",
                    parcel.deliveryNotes.ifBlank {
                        "No additional notes"
                    }
                )

                DetailRow(
                    "Status",
                    "Delivered"
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Delivery Documentation",
            color = PilotBlack,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotOrangeLight
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Official Delivery Receipt",
                    color = PilotBlack,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "Generate a branded PDF containing delivery information, timestamp and photographic proof.",
                    color = PilotGray,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                if (parcel.deliveredAt != null) {

                    PdfExportButton(
                        title = "Export Delivery Receipt",
                        createPdf = {

                            PdfReportUtils.createDeliveryReceipt(
                                context = context,
                                parcel = parcel
                            )
                        }
                    )
                }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = "PDF document • Share securely",
                    color = PilotGray,
                    fontSize = 11.sp,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "PARCELPILOT • DIGITAL DELIVERY RECORD",
            color = PilotGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {

        Text(
            text = label,
            color = PilotGray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = value,
            color = PilotBlack,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )
    }

    HorizontalDivider(color = PilotBorder)
}
