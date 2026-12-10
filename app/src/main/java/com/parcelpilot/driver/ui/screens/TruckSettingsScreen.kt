package com.parcelpilot.driver.ui.screens

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.bluetooth.BluetoothPermissions
import com.parcelpilot.driver.model.Vehicle
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.viewmodel.BluetoothViewModel

@Composable
fun TruckSettingsScreen(
    vehicle: Vehicle,
    viewModel: BluetoothViewModel,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val devices by viewModel.devices.collectAsState()

    val scanning by viewModel.isScanning.collectAsState()

    val connected by viewModel.isConnected.collectAsState()

    val battery by viewModel.batteryLevel.collectAsState()

    val power by viewModel.powerOn.collectAsState()

    val deviceName by
    viewModel.connectedDevice.collectAsState()

    val status by viewModel.status.collectAsState()

    val busy by viewModel.busy.collectAsState()

    var permissionMessage by remember {
        mutableStateOf("")
    }

    var showBatteryDialog by remember {
        mutableStateOf(false)
    }

    var newBatteryLevel by remember {
        mutableStateOf(50f)
    }

    val enableBluetoothLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {

            if (viewModel.isBluetoothEnabled()) {

                viewModel.startScan()

            } else {

                permissionMessage =
                    "Bluetooth must be enabled."
            }
        }

    val startBluetoothScan: () -> Unit = {

        if (viewModel.isBluetoothEnabled()) {

            permissionMessage = ""

            viewModel.startScan()

        } else {

            try {

                enableBluetoothLauncher.launch(
                    Intent(
                        BluetoothAdapter.ACTION_REQUEST_ENABLE
                    )
                )

            } catch (e: Exception) {

                permissionMessage =
                    "Enable Bluetooth in device settings."
            }
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {

            if (
                BluetoothPermissions.hasPermissions(
                    context
                )
            ) {

                startBluetoothScan()

            } else {

                permissionMessage =
                    "Bluetooth permissions denied. Enable them in Settings."
            }
        }

    val requestScan: () -> Unit = {

        if (
            BluetoothPermissions.hasPermissions(
                context
            )
        ) {

            startBluetoothScan()

        } else {

            permissionLauncher.launch(
                BluetoothPermissions.requiredPermissions()
            )
        }
    }

    DisposableEffect(Unit) {

        onDispose {

            viewModel.stopScan()
        }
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
            title = "Truck Settings",
            subtitle = "${vehicle.year} ${vehicle.name}",
            onBack = onBack
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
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

                    Icon(
                        imageVector = if (connected) {

                            Icons.Default.BluetoothConnected

                        } else {

                            Icons.Default.Bluetooth
                        },
                        contentDescription = null,
                        tint = PilotOrange,
                        modifier = Modifier.size(34.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {

                        Text(
                            text = if (connected) {

                                "Connected"

                            } else {

                                "Not Connected"
                            },
                            color = PilotWhite,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = deviceName.ifBlank {

                                "Bluetooth GATT simulator"
                            },
                            color = PilotWhite.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = status,
                    color = PilotOrange,
                    fontSize = 12.sp
                )

                if (busy) {

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = PilotOrange,
                        trackColor = PilotCharcoal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!vehicle.bluetoothSupported) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = PilotWhite
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Demonstration Vehicle",
                        color = PilotBlack,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        "This vehicle is included for fleet demonstration. Actual Toyota vehicle controls are not supported.",
                        color = PilotGray
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text("Fleet ID: ${vehicle.id}")

                    Text("Powertrain: ${vehicle.powertrain}")

                    Text("Driver: ${vehicle.assignedDriver}")
                }
            }

            return@Column
        }

        if (permissionMessage.isNotBlank()) {

            Text(
                text = permissionMessage,
                color = PilotRed,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        val batteryValue = battery

        val batteryColor = when {

            batteryValue == null -> PilotGray

            batteryValue <= 20 -> PilotRed

            batteryValue <= 40 -> PilotYellow

            else -> PilotGreen
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotWhite
            )
        ) {

            Column(
                modifier = Modifier.padding(22.dp)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "BATTERY LEVEL",
                        color = PilotGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Icon(
                        imageVector =
                            Icons.Default.BatteryChargingFull,
                        contentDescription = null,
                        tint = batteryColor,
                        modifier = Modifier.size(35.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = batteryValue?.let {

                        "$it%"

                    } ?: "—%",
                    color = batteryColor,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(15.dp))

                LinearProgressIndicator(
                    progress = {

                        (batteryValue ?: 0) / 100f
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp),
                    color = batteryColor,
                    trackColor = PilotBorder
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when {

                        batteryValue == null ->
                            "Connect a truck to read battery level."

                        batteryValue <= 20 ->
                            "Low battery — charging recommended."

                        else ->
                            "Battery reading received from simulator."
                    },
                    color = batteryColor,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = {

                        newBatteryLevel =
                            (batteryValue ?: 50).toFloat()

                        showBatteryDialog = true
                    },
                    enabled =
                        connected && !busy &&
                                batteryValue != null,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Set Simulated Battery Level")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotWhite
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.PowerSettingsNew,
                    contentDescription = null,
                    tint = if (power == true) {

                        PilotGreen

                    } else {

                        PilotGray
                    },
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Vehicle Power",
                        color = PilotBlack,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Text(
                        text = when (power) {

                            true -> "System ON"

                            false -> "System OFF"

                            null -> "Not available"
                        },
                        color = PilotGray,
                        fontSize = 12.sp
                    )
                }

                Switch(
                    checked = power == true,
                    enabled =
                        connected && !busy && power != null,
                    onCheckedChange = {

                        viewModel.setPower(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PilotWhite,
                        checkedTrackColor = PilotGreen
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (connected) {

            Button(
                onClick = {

                    viewModel.refresh()
                },
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Refresh Vehicle Data")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {

                    viewModel.disconnect()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PilotRed
                )
            ) {

                Text("Disconnect Truck")
            }

        } else {

            Button(
                onClick = {

                    if (scanning) {

                        viewModel.stopScan()

                    } else {

                        requestScan()
                    }
                },
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PilotOrangeDark
                )
            ) {

                if (scanning) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = PilotWhite
                    )

                    Spacer(modifier = Modifier.width(10.dp))
                }

                Text(
                    text = if (scanning) {

                        "Stop Scanning"

                    } else {

                        "Scan for Trucks"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Nearby compatible trucks",
                color = PilotBlack,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (devices.isEmpty()) {

                Text(
                    text = "No trucks discovered yet.",
                    color = PilotGray,
                    fontSize = 13.sp
                )
            }

            devices.forEach { device ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = PilotWhite
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = device.name,
                            color = PilotBlack,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = device.address,
                            color = PilotGray,
                            fontSize = 12.sp
                        )

                        Text(
                            text = "Signal: ${device.rssi} dBm",
                            color = PilotGray,
                            fontSize = 12.sp
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Button(
                            onClick = {

                                viewModel.connect(device)
                            },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text("Connect Truck")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "ACADEMIC VEHICLE SIMULATION • Bluetooth Low Energy",
            color = PilotGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showBatteryDialog) {

        AlertDialog(
            onDismissRequest = {

                showBatteryDialog = false
            },
            title = {

                Text("Simulated Battery Level")
            },
            text = {

                Column {

                    Text(
                        text = "${newBatteryLevel.toInt()}%",
                        fontSize = 30.sp,
                        color = PilotOrangeDark,
                        fontWeight = FontWeight.Bold
                    )

                    Slider(
                        value = newBatteryLevel,
                        onValueChange = {

                            newBatteryLevel = it
                        },
                        valueRange = 0f..100f,
                        steps = 99
                    )

                    Text(
                        "Update the battery characteristic on the simulated truck."
                    )
                }
            },
            confirmButton = {

                Button(
                    onClick = {

                        viewModel.setBatteryLevel(
                            newBatteryLevel.toInt()
                        )

                        showBatteryDialog = false
                    }
                ) {

                    Text("Update")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        showBatteryDialog = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}
