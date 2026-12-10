package com.parcelpilot.driver.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.data.VehicleRepository
import com.parcelpilot.driver.model.Vehicle
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.theme.*

@Composable
fun FleetScreen(
    assignedVehicleId: String,
    onSelectVehicle: (Vehicle) -> Unit,
    onBack: () -> Unit
) {

    val vehicles =
        VehicleRepository.getVehicles()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PilotBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        ScreenHeader(
            title = "Vehicle Fleet",
            subtitle = "ParcelPilot delivery transportation",
            onBack = onBack
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotBlack
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "FLEET OPERATIONS",
                        color = PilotOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "${vehicles.size} Vehicles",
                        color = PilotWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 29.sp
                    )

                    Text(
                        text = "Delivery transportation network",
                        color = PilotWhite.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    tint = PilotOrange,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Registered vehicles",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = PilotBlack
        )

        Spacer(modifier = Modifier.height(14.dp))

        vehicles.forEach { vehicle ->

            FleetVehicleCard(
                vehicle = vehicle,
                assigned =
                    vehicle.id == assignedVehicleId,
                onClick = {

                    onSelectVehicle(vehicle)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = "Vehicle Bluetooth controls are for academic GATT simulation only.",
            color = PilotGray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FleetVehicleCard(
    vehicle: Vehicle,
    assigned: Boolean,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = PilotWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = vehicle.id,
                    color = PilotGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                if (assigned) {

                    Text(
                        text = "YOUR VEHICLE",
                        color = PilotGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .background(
                        PilotBackground,
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                if (vehicle.imageResId != null) {

                    Image(
                        painter = painterResource(
                            vehicle.imageResId
                        ),
                        contentDescription = vehicle.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )

                } else {

                    Icon(
                        imageVector = if (
                            vehicle.bluetoothSupported
                        ) {

                            Icons.Default.LocalShipping

                        } else {

                            Icons.Default.DirectionsCar
                        },
                        contentDescription = vehicle.name,
                        tint = PilotOrangeDark,
                        modifier = Modifier.size(110.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "${vehicle.year} ${vehicle.name}",
                color = PilotBlack,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = vehicle.type,
                color = PilotGray,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = PilotBorder)

            Spacer(modifier = Modifier.height(14.dp))

            VehicleInfo(
                "Powertrain",
                vehicle.powertrain
            )

            VehicleInfo(
                "Colour",
                vehicle.color
            )

            VehicleInfo(
                "Assigned driver",
                vehicle.assignedDriver
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (vehicle.bluetoothSupported) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = null,
                        tint = PilotOrangeDark,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "GATT Simulator Compatible",
                        color = PilotOrangeDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

            } else {

                Text(
                    text = "Demonstration Vehicle",
                    color = PilotGray,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PilotBlack,
                    contentColor = PilotWhite
                )
            ) {

                Text("Manage Vehicle")

                Spacer(modifier = Modifier.weight(1f))

                Icon(
                    imageVector =
                        Icons.Default.ChevronRight,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
private fun VehicleInfo(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {

        Text(
            text = label,
            color = PilotGray,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            color = PilotBlack,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
