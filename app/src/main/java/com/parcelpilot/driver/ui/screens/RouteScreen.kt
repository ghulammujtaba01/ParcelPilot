package com.parcelpilot.driver.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.model.DeliveryStop
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.model.ParcelStatus
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.LocationUtils
import com.parcelpilot.driver.utils.NavigationUtils
import com.parcelpilot.driver.viewmodel.RouteViewModel
import java.util.Locale

@Composable
fun RouteScreen(
    parcels: List<Parcel>,
    viewModel: RouteViewModel,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val stops by viewModel.stops.collectAsState()

    val location by
    viewModel.currentLocation.collectAsState()

    val loading by viewModel.loading.collectAsState()

    val message by viewModel.message.collectAsState()

    val sortedByDistance by
    viewModel.sortedByDistance.collectAsState()

    val snackbarHost = remember {

        SnackbarHostState()
    }

    val deliveredCount = parcels.count {

        it.status == ParcelStatus.DELIVERED
    }

    val pendingCount = parcels.count {

        it.status == ParcelStatus.PENDING ||
                it.status == ParcelStatus.OUT_FOR_DELIVERY
    }

    val total = deliveredCount + pendingCount

    val progress = if (total > 0) {

        deliveredCount.toFloat() / total

    } else {

        0f
    }

    LaunchedEffect(parcels) {

        viewModel.updateParcels(parcels)
    }

    LaunchedEffect(message) {

        if (message.isNotBlank()) {

            snackbarHost.showSnackbar(message)

            viewModel.clearMessage()
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {

            viewModel.refreshLocation()
        }

    val refreshLocation: () -> Unit = {

        if (
            LocationUtils.hasLocationPermission(context)
        ) {

            viewModel.refreshLocation()

        } else {

            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val recommendedStop = stops
        .filter {
            it.distanceKm != null
        }
        .minByOrNull {
            it.distanceKm ?: Double.MAX_VALUE
        }

    Scaffold(
        containerColor = PilotBackground,
        snackbarHost = {

            SnackbarHost(snackbarHost)
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement =
                Arrangement.spacedBy(14.dp),
            contentPadding =
                PaddingValues(bottom = 24.dp)
        ) {

            item {

                ScreenHeader(
                    title = "My Delivery Route",
                    subtitle = "Plan your stops and navigate efficiently",
                    onBack = onBack
                )
            }

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PilotBlack
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(22.dp)
                    ) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = "DELIVERY ITINERARY",
                                    color = PilotOrange,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )

                                Spacer(
                                    modifier = Modifier.height(10.dp)
                                )

                                Text(
                                    text = "$pendingCount Stops",
                                    color = PilotWhite,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black
                                )

                                Text(
                                    text = "Remaining deliveries",
                                    color = PilotWhite.copy(
                                        alpha = 0.7f
                                    ),
                                    fontSize = 13.sp
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.Route,
                                contentDescription = null,
                                tint = PilotOrange,
                                modifier = Modifier.size(55.dp)
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = PilotOrange,
                            trackColor = PilotCharcoal
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = "$deliveredCount of $total delivered",
                            color = PilotWhite,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            item {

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

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.MyLocation,
                                contentDescription = null,
                                tint = PilotOrangeDark,
                                modifier = Modifier.size(28.dp)
                            )

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = "Current Location",
                                    fontSize = 17.sp,
                                    color = PilotBlack,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = if (location != null) {

                                        "Location acquired"

                                    } else {

                                        "Location not acquired"
                                    },
                                    color = if (location != null) {

                                        PilotGreen

                                    } else {

                                        PilotGray
                                    },
                                    fontSize = 12.sp
                                )
                            }
                        }

                        location?.let { coordinates ->

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = String.format(
                                    Locale.CANADA,
                                    "Latitude: %.5f",
                                    coordinates.latitude
                                ),
                                color = PilotGray,
                                fontSize = 12.sp
                            )

                            Text(
                                text = String.format(
                                    Locale.CANADA,
                                    "Longitude: %.5f",
                                    coordinates.longitude
                                ),
                                color = PilotGray,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Button(
                            onClick = refreshLocation,
                            enabled = !loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {

                            if (loading) {

                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = PilotWhite,
                                    strokeWidth = 2.dp
                                )

                            } else {

                                Icon(
                                    imageVector =
                                        Icons.Default.Refresh,
                                    contentDescription = null
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Text(
                                if (loading) {

                                    "Finding delivery locations..."

                                } else {

                                    "Update My Location"
                                }
                            )
                        }
                    }
                }
            }

            recommendedStop?.let { stop ->

                item {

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
                                text = "RECOMMENDED NEXT STOP",
                                color = PilotOrangeDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = stop.parcel.recipientName,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = PilotBlack
                            )

                            Spacer(
                                modifier = Modifier.height(5.dp)
                            )

                            Text(
                                text = stop.parcel.address,
                                color = PilotGray,
                                fontSize = 13.sp
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = LocationUtils.formatDistance(
                                    stop.distanceKm
                                ) + " away (straight-line estimate)",
                                color = PilotOrangeDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )

                            Spacer(
                                modifier = Modifier.height(15.dp)
                            )

                            Button(
                                onClick = {

                                    NavigationUtils.navigateToAddress(
                                        context,
                                        stop.parcel.address
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PilotBlack
                                )
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Navigation,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.width(8.dp)
                                )

                                Text("Navigate to Next Stop")
                            }
                        }
                    }
                }
            }

            item {

                Text(
                    text = "Upcoming Stops",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = PilotBlack
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    FilterChip(
                        selected = !sortedByDistance,
                        onClick = {

                            viewModel.sortByAddedTime()
                        },
                        label = {

                            Text("Added order")
                        }
                    )

                    FilterChip(
                        selected = sortedByDistance,
                        onClick = {

                            if (location == null) {

                                refreshLocation()

                            } else {

                                viewModel.sortByNearest()
                            }
                        },
                        label = {

                            Text("Nearest first")
                        }
                    )
                }
            }

            if (stops.isEmpty()) {

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 35.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            tint = PilotGray,
                            modifier = Modifier.size(65.dp)
                        )

                        Spacer(
                            modifier = Modifier.height(15.dp)
                        )

                        Text(
                            text = "No pending stops",
                            color = PilotBlack,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Scan packages to create a delivery route.",
                            color = PilotGray,
                            fontSize = 13.sp
                        )
                    }
                }

            } else {

                itemsIndexed(
                    items = stops,
                    key = { _, stop -> stop.parcel.id }
                ) { index, stop ->

                    RouteStopCard(
                        number = index + 1,
                        stop = stop,
                        onNavigate = {

                            NavigationUtils.navigateToAddress(
                                context,
                                stop.parcel.address
                            )
                        },
                        onViewMap = {

                            NavigationUtils.viewAddress(
                                context,
                                stop.parcel.address
                            )
                        }
                    )
                }
            }

            item {

                Text(
                    text = "Distances are estimates, not actual road distances. Use navigation only when safe.",
                    color = PilotGray,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun RouteStopCard(
    number: Int,
    stop: DeliveryStop,
    onNavigate: () -> Unit,
    onViewMap: () -> Unit
) {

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

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            PilotBlack,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = number.toString(),
                        color = PilotOrange,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "STOP ${number.toString().padStart(2, '0')}",
                        color = PilotOrangeDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stop.parcel.recipientName,
                        color = PilotBlack,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.Top
            ) {

                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = PilotOrangeDark,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stop.parcel.address,
                    color = PilotGray,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(color = PilotBorder)

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = LocationUtils.formatDistance(
                    stop.distanceKm
                ),
                color = PilotOrangeDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(15.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                OutlinedButton(
                    onClick = onViewMap,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Text("View Map")
                }

                Button(
                    onClick = onNavigate,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Navigation,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Text("Navigate")
                }
            }
        }
    }
}
