package com.parcelpilot.driver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.data.VehicleRepository
import com.parcelpilot.driver.model.ParcelStatus
import com.parcelpilot.driver.ui.screens.*
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.viewmodel.*

class MainActivity : ComponentActivity() {

    private val authViewModel:
            AuthViewModel by viewModels()

    private val parcelViewModel:
            ParcelViewModel by viewModels()

    private val bluetoothViewModel:
            BluetoothViewModel by viewModels()

    private val routeViewModel:
            RouteViewModel by viewModels()

    private val shiftViewModel:
            ShiftViewModel by viewModels()

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContent {

            ParcelPilotTheme(darkTheme = false) {

                var showSplash by rememberSaveable {

                    mutableStateOf(true)
                }

                var currentScreen by rememberSaveable {

                    mutableStateOf("dashboard")
                }

                var selectedDeliveryId by rememberSaveable {

                    mutableStateOf<Long?>(null)
                }

                var selectedVehicleId by rememberSaveable {

                    mutableStateOf("")
                }

                val driver =
                    authViewModel.currentDriver

                val parcels by
                parcelViewModel.parcels.collectAsState()

                val shifts by
                shiftViewModel.shifts.collectAsState()

                LaunchedEffect(driver?.id) {

                    parcelViewModel.setDriver(driver)

                    routeViewModel.reset()

                    shiftViewModel.setDriver(
                        driver?.id
                    )
                }

                val driverParcels = parcels.filter {

                    it.driverId == driver?.id
                }

                val driverShifts = shifts.filter {

                    it.driverId == driver?.id
                }

                val pendingCount =
                    driverParcels.count {

                        it.status == ParcelStatus.PENDING ||

                                it.status ==
                                ParcelStatus.OUT_FOR_DELIVERY
                    }

                val deliveredCount =
                    driverParcels.count {

                        it.status == ParcelStatus.DELIVERED
                    }

                val failedCount =
                    driverParcels.count {

                        it.status == ParcelStatus.FAILED
                    }

                val goHome: () -> Unit = {

                    parcelViewModel.clearSelection()

                    parcelViewModel.clearMessage()

                    bluetoothViewModel.stopScan()

                    currentScreen = "dashboard"
                }

                val logout: () -> Unit = {

                    bluetoothViewModel.disconnect()

                    parcelViewModel.setDriver(null)

                    routeViewModel.reset()

                    shiftViewModel.setDriver(null)

                    authViewModel.logout()

                    selectedDeliveryId = null

                    selectedVehicleId = ""

                    currentScreen = "dashboard"
                }

                BackHandler(
                    enabled = driver != null &&
                            currentScreen != "dashboard"
                ) {

                    when (currentScreen) {

                        "delivery_details" -> {

                            currentScreen = "history"
                        }

                        "truck_settings" -> {

                            bluetoothViewModel.stopScan()

                            currentScreen = "fleet"
                        }

                        else -> {

                            goHome()
                        }
                    }
                }

                val destination = when {

                    showSplash -> "splash"

                    driver == null -> "login"

                    else -> currentScreen
                }

                // Only the active screen is composed.
                // This avoids overlapping camera and QR launchers.

                key(destination, driver?.id) {

                    PilotScreenEntrance(
                        enabled =
                            destination != "splash" &&
                                    destination != "login"
                    ) {

                        when {

                            showSplash -> {

                                SplashScreen(
                                    onFinished = {

                                        showSplash = false
                                    }
                                )
                            }

                            driver == null -> {

                                LoginScreen(
                                    onLogin = { username, password ->

                                        currentScreen = "dashboard"

                                        authViewModel.login(
                                            username,
                                            password
                                        )
                                    },
                                    message =
                                        authViewModel.errorMessage,
                                    isLoading =
                                        authViewModel.isLoading
                                )
                            }

                            currentScreen == "dashboard" -> {

                                DashboardScreen(
                                    driver = driver,
                                    pendingCount = pendingCount,
                                    deliveredCount = deliveredCount,
                                    failedCount = failedCount,
                                    onNavigate = { destination ->

                                        parcelViewModel.clearSelection()

                                        parcelViewModel.clearMessage()

                                        currentScreen = destination
                                    },
                                    onLogout = logout
                                )
                            }

                            currentScreen == "profile" -> {

                                ProfileScreen(
                                    driver = driver,
                                    onBack = goHome,
                                    onLogout = logout
                                )
                            }

                            currentScreen == "packages" -> {

                                PackagesScreen(
                                    viewModel = parcelViewModel,
                                    onBack = goHome
                                )
                            }

                            currentScreen == "deliver" -> {

                                DeliverScreen(
                                    viewModel = parcelViewModel,
                                    onBack = goHome
                                )
                            }

                            currentScreen == "history" -> {

                                DeliveryHistoryScreen(
                                    parcels = driverParcels,
                                    onSelect = { parcel ->

                                        selectedDeliveryId = parcel.id

                                        currentScreen =
                                            "delivery_details"
                                    },
                                    onBack = goHome
                                )
                            }

                            currentScreen == "delivery_details" -> {

                                val selectedDelivery =
                                    driverParcels.find {

                                        it.id == selectedDeliveryId &&

                                                it.status ==
                                                ParcelStatus.DELIVERED
                                    }

                                if (selectedDelivery != null) {

                                    DeliveryDetailsScreen(
                                        parcel = selectedDelivery,
                                        onBack = {

                                            currentScreen = "history"
                                        }
                                    )

                                } else {

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .safeDrawingPadding(),
                                        contentAlignment =
                                            Alignment.Center
                                    ) {

                                        Column(
                                            horizontalAlignment =
                                                Alignment.CenterHorizontally
                                        ) {

                                            Text(
                                                "Delivery record unavailable."
                                            )

                                            Spacer(
                                                modifier =
                                                    Modifier.height(12.dp)
                                            )

                                            Button(
                                                onClick = {

                                                    currentScreen =
                                                        "history"
                                                }
                                            ) {

                                                Text("Back to History")
                                            }
                                        }
                                    }
                                }
                            }

                            currentScreen == "fleet" -> {

                                FleetScreen(
                                    assignedVehicleId =
                                        driver.vehicleId,
                                    onSelectVehicle = { vehicle ->

                                        if (
                                            selectedVehicleId !=
                                            vehicle.id
                                        ) {

                                            bluetoothViewModel.disconnect()
                                        }

                                        selectedVehicleId = vehicle.id

                                        currentScreen =
                                            "truck_settings"
                                    },
                                    onBack = goHome
                                )
                            }

                            currentScreen == "truck_settings" -> {

                                val vehicle =
                                    VehicleRepository.getVehicle(
                                        selectedVehicleId
                                    )

                                if (vehicle != null) {

                                    TruckSettingsScreen(
                                        vehicle = vehicle,
                                        viewModel = bluetoothViewModel,
                                        onBack = {

                                            bluetoothViewModel.stopScan()

                                            currentScreen = "fleet"
                                        }
                                    )

                                } else {

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .safeDrawingPadding(),
                                        contentAlignment =
                                            Alignment.Center
                                    ) {

                                        Button(
                                            onClick = {

                                                currentScreen = "fleet"
                                            }
                                        ) {

                                            Text("Select Vehicle")
                                        }
                                    }
                                }
                            }

                            currentScreen == "route" -> {

                                RouteScreen(
                                    parcels = driverParcels,
                                    viewModel = routeViewModel,
                                    onBack = goHome
                                )
                            }

                            currentScreen == "shift" -> {

                                ShiftScreen(
                                    driver = driver,
                                    parcels = driverParcels,
                                    viewModel = shiftViewModel,
                                    onBack = goHome
                                )
                            }

                            currentScreen == "analytics" -> {

                                AnalyticsScreen(
                                    driver = driver,
                                    parcels = driverParcels,
                                    shifts = driverShifts,
                                    onBack = goHome
                                )
                            }

                            else -> {

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(PilotBackground)
                                        .safeDrawingPadding()
                                        .padding(24.dp),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {

                                    Text(
                                        text = "ParcelPilot",
                                        color = PilotBlack,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.height(20.dp)
                                    )

                                    Text(
                                        text = "Screen unavailable.",
                                        color = PilotGray
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.height(24.dp)
                                    )

                                    Button(onClick = goHome) {

                                        Text("Back to Dashboard")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PilotScreenEntrance(
    enabled: Boolean,
    content: @Composable () -> Unit
) {

    val entrance = remember {

        Animatable(
            if (enabled) 0f else 1f
        )
    }

    LaunchedEffect(enabled) {

        if (enabled) {

            entrance.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 280,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PilotBackground)
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {

                    alpha = entrance.value

                    translationY =
                        12.dp.toPx() *
                                (1f - entrance.value)
                }
        ) {

            content()
        }
    }
}
