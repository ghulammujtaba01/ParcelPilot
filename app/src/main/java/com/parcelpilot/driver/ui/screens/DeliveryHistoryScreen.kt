package com.parcelpilot.driver.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.model.ParcelStatus
import com.parcelpilot.driver.ui.components.PackageCard
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.DateTimeUtils

@Composable
fun DeliveryHistoryScreen(
    parcels: List<Parcel>,
    onSelect: (Parcel) -> Unit,
    onBack: () -> Unit
) {

    var search by rememberSaveable {
        mutableStateOf("")
    }

    val completed = parcels.filter {

        it.status == ParcelStatus.DELIVERED
    }.sortedByDescending {

        it.deliveredAt
    }

    val results = completed.filter {

        it.recipientName.contains(
            search,
            ignoreCase = true
        ) ||

                it.address.contains(
                    search,
                    ignoreCase = true
                ) ||

                it.id.toString().contains(search) ||

                it.trackingId.contains(
                    search,
                    ignoreCase = true
                )
    }

    val grouped = results.groupBy {

        DateTimeUtils.formatDate(it.deliveredAt)
    }

    Scaffold(
        containerColor = PilotBackground
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {

            ScreenHeader(
                title = "Delivery History",
                subtitle = "View completed deliveries and proof",
                onBack = onBack
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PilotBlack
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(
                        text = "SUCCESSFUL DELIVERIES",
                        color = PilotOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = completed.size.toString(),
                        color = PilotWhite,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Completed package records",
                        color = PilotWhite.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = {

                    Text("Search deliveries")
                },
                leadingIcon = {

                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (results.isEmpty()) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = PilotGray,
                        modifier = Modifier.size(65.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "No deliveries found",
                        color = PilotBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )

                    Text(
                        text = "Completed deliveries will appear here.",
                        color = PilotGray,
                        fontSize = 13.sp
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp),
                    contentPadding =
                        PaddingValues(bottom = 20.dp)
                ) {

                    grouped.forEach { (date, records) ->

                        item {

                            Text(
                                text = date,
                                color = PilotBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        items(
                            items = records,
                            key = { it.id }
                        ) { parcel ->

                            PackageCard(
                                parcel = parcel,
                                onClick = {

                                    onSelect(parcel)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
