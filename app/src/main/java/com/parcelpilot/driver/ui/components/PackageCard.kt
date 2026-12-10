package com.parcelpilot.driver.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.model.ParcelStatus
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.DateTimeUtils

@Composable
fun PackageCard(
    parcel: Parcel,
    onClick: () -> Unit
) {

    val statusColor = when (parcel.status) {

        ParcelStatus.DELIVERED -> PilotGreen

        ParcelStatus.FAILED -> PilotRed

        else -> PilotOrangeDark
    }

    val statusLabel = when (parcel.status) {

        ParcelStatus.DELIVERED -> "Delivered"

        ParcelStatus.FAILED -> "Failed"

        ParcelStatus.OUT_FOR_DELIVERY ->
            "Out for delivery"

        else -> "Pending"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = PilotWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .background(
                            PilotOrangeLight,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = "Package",
                        tint = PilotOrangeDark
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "PP-${parcel.id.toString().padStart(5, '0')}",
                        color = PilotBlack,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = parcel.priority,
                        color = PilotGray,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            statusColor.copy(alpha = 0.1f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                ) {

                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = PilotBorder)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = parcel.recipientName,
                color = PilotBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.Top
            ) {

                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = PilotOrangeDark,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = parcel.address,
                    fontSize = 13.sp,
                    color = PilotGray,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = if (
                        parcel.status == ParcelStatus.DELIVERED
                    ) {

                        "Delivered: " +
                                DateTimeUtils.formatTime(
                                    parcel.deliveredAt
                                )

                    } else {

                        "Added: " +
                                DateTimeUtils.formatTime(
                                    parcel.createdAt
                                )
                    },
                    color = PilotGray,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector =
                        Icons.Default.ChevronRight,
                    contentDescription = "View package",
                    tint = PilotOrangeDark
                )
            }
        }
    }
}
