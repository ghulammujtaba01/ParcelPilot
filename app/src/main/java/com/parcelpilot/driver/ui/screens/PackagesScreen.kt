package com.parcelpilot.driver.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.model.ParcelStatus
import com.parcelpilot.driver.ui.components.PackageCard
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.components.AnimatedScannerIcon
import com.parcelpilot.driver.ui.components.DeliverySuccessDialog
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.rememberQRScanner
import com.parcelpilot.driver.viewmodel.ParcelViewModel

@Composable
fun PackagesScreen(
    viewModel: ParcelViewModel,
    onBack: () -> Unit
) {

    val parcels by
    viewModel.parcels.collectAsState()

    val busy by
    viewModel.busy.collectAsState()

    val message by
    viewModel.message.collectAsState()

    val duplicateContent by
    viewModel.duplicateContent.collectAsState()

    var search by rememberSaveable {
        mutableStateOf("")
    }

    var filter by rememberSaveable {
        mutableStateOf("Pending")
    }

    var selectedParcel by remember {
        mutableStateOf<Parcel?>(null)
    }

    var confirmDelete by remember {
        mutableStateOf(false)
    }

    var showSuccessDialog by rememberSaveable {
        mutableStateOf(false)
    }

    val snackbarHost = remember {
        SnackbarHostState()
    }

    val scanner = rememberQRScanner(
        onResult = { content ->

            viewModel.addParcel(content)
        }
    )

    LaunchedEffect(message) {

        if (message.isNotBlank()) {

            if (
                message ==
                "Package added successfully."
            ) {

                showSuccessDialog = true

                filter = "Pending"

                search = ""

                viewModel.clearMessage()

            } else {

                snackbarHost.showSnackbar(message)

                viewModel.clearMessage()
            }
        }
    }

    val pendingParcels =
        parcels.filter {

            it.status == ParcelStatus.PENDING ||

                    it.status ==
                    ParcelStatus.OUT_FOR_DELIVERY
        }

    val failedParcels =
        parcels.filter {

            it.status == ParcelStatus.FAILED
        }

    val filteredParcels =

        when (filter) {

            "Failed" -> failedParcels

            else -> pendingParcels

        }.filter { parcel ->

            parcel.recipientName.contains(
                search,
                ignoreCase = true
            ) ||

                    parcel.address.contains(
                        search,
                        ignoreCase = true
                    ) ||

                    parcel.id.toString()
                        .contains(search) ||

                    parcel.trackingId.contains(
                        search,
                        ignoreCase = true
                    )
        }

    Scaffold(
        containerColor = PilotBackground,
        snackbarHost = {

            SnackbarHost(snackbarHost)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {

            ScreenHeader(
                title = "My Packages",
                subtitle =
                    "Scan and manage your delivery inventory",
                onBack = onBack
            )

            Card(
                modifier =
                    Modifier.fillMaxWidth(),
                shape =
                    RoundedCornerShape(22.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = PilotBlack
                    )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(
                                text =
                                    "WAREHOUSE LOADING",
                                color = PilotOrange,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    "Scan a package",
                                color = PilotWhite,
                                fontSize = 23.sp,
                                fontWeight =
                                    FontWeight.Bold
                            )

                            Text(
                                text =
                                    "Add parcels to your delivery list.",
                                color =
                                    PilotWhite.copy(
                                        alpha = 0.6f
                                    ),
                                fontSize = 12.sp
                            )
                        }

                        AnimatedScannerIcon(
                            size = 52.dp
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )

                    Button(
                        onClick = scanner,
                        enabled = !busy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape =
                            RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    PilotOrange,
                                contentColor =
                                    PilotBlack
                            )
                    ) {

                        if (busy) {

                            CircularProgressIndicator(
                                modifier =
                                    Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = PilotBlack
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(10.dp)
                            )
                        }

                        Text(
                            text =
                                if (busy) {

                                    "Processing..."

                                } else {

                                    "Scan QR Code"
                                },
                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = busy,
                enter = fadeIn() +
                        expandVertically(),
                exit = fadeOut() +
                        shrinkVertically()
            ) {

                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    color = PilotOrange,
                    trackColor = PilotBorder
                )
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp),
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                InventoryStat(
                    title = "Pending",
                    count = pendingParcels.size,
                    modifier =
                        Modifier.weight(1f)
                )

                InventoryStat(
                    title = "Exceptions",
                    count = failedParcels.size,
                    modifier =
                        Modifier.weight(1f)
                )
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            OutlinedTextField(
                value = search,
                onValueChange = {

                    search = it
                },
                placeholder = {

                    Text(
                        "Search name or address"
                    )
                },
                leadingIcon = {

                    Icon(
                        imageVector =
                            Icons.Default.Search,
                        contentDescription =
                            "Search"
                    )
                },
                singleLine = true,
                shape =
                    RoundedCornerShape(14.dp),
                modifier =
                    Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                listOf(
                    "Pending",
                    "Failed"
                ).forEach { option ->

                    FilterChip(
                        selected =
                            filter == option,
                        onClick = {

                            filter = option
                        },
                        label = {

                            Text(option)
                        }
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            val animatedPackageCount by
            animateIntAsState(
                targetValue =
                    filteredParcels.size,
                animationSpec =
                    tween(450),
                label = "packageCount"
            )

            Text(
                text =
                    "$animatedPackageCount packages",
                fontWeight =
                    FontWeight.Bold,
                color = PilotBlack,
                fontSize = 15.sp
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            if (filteredParcels.isEmpty()) {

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
                        imageVector =
                            Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = PilotGray,
                        modifier =
                            Modifier.size(65.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    Text(
                        text = "No packages found",
                        fontSize = 19.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color = PilotBlack
                    )

                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            if (search.isNotBlank()) {

                                "Try a different search."

                            } else if (
                                filter == "Failed"
                            ) {

                                "No delivery exceptions recorded."

                            } else {

                                "Scan a package to begin your delivery workflow."
                            },
                        color = PilotGray,
                        fontSize = 13.sp,
                        textAlign =
                            TextAlign.Center
                    )
                }

            } else {

                LazyColumn(
                    modifier =
                        Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp),
                    contentPadding =
                        PaddingValues(
                            bottom = 20.dp
                        )
                ) {

                    items(
                        items = filteredParcels,
                        key = { it.id }
                    ) { parcel ->

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                        ) {

                            PackageCard(
                                parcel = parcel,
                                onClick = {

                                    selectedParcel =
                                        parcel

                                    confirmDelete =
                                        false
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSuccessDialog) {

        DeliverySuccessDialog(
            title = "Package Added!",
            message =
                "The package has been successfully scanned and added to your delivery inventory.",
            onDismiss = {

                showSuccessDialog = false
            }
        )
    }

    if (duplicateContent != null) {

        AlertDialog(
            onDismissRequest = {

                viewModel.cancelDuplicate()
            },
            title = {

                Text(
                    "Matching package found"
                )
            },
            text = {

                Text(
                    "A package with the same recipient " +
                            "and address already exists. " +
                            "Is this a separate physical parcel?"
                )
            },
            confirmButton = {

                Button(
                    onClick = {

                        viewModel.confirmDuplicate()
                    },
                    enabled = !busy
                ) {

                    Text("Add another")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        viewModel.cancelDuplicate()
                    },
                    enabled = !busy
                ) {

                    Text("Cancel")
                }
            }
        )
    }

    selectedParcel?.let { parcel ->

        AlertDialog(
            onDismissRequest = {

                selectedParcel = null

                confirmDelete = false
            },
            title = {

                Text(parcel.recipientName)
            },
            text = {

                Column {

                    Text(parcel.address)

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    Text(
                        text =
                            "Tracking ID: ${parcel.trackingId}",
                        fontSize = 12.sp
                    )

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text(
                        "Status: ${parcel.status}"
                    )

                    if (
                        parcel.failureReason
                            .isNotBlank()
                    ) {

                        Text(
                            "Reason: ${parcel.failureReason}"
                        )
                    }

                    AnimatedVisibility(
                        visible = confirmDelete,
                        enter = fadeIn() +
                                expandVertically(),
                        exit = fadeOut() +
                                shrinkVertically()
                    ) {

                        Text(
                            text =
                                "Remove this package permanently?",
                            color = PilotRed,
                            modifier =
                                Modifier.padding(
                                    top = 10.dp
                                )
                        )
                    }
                }
            },
            confirmButton = {

                when (parcel.status) {

                    ParcelStatus.FAILED -> {

                        Button(
                            onClick = {

                                viewModel.retryDelivery(
                                    parcel.id
                                )

                                selectedParcel = null
                            },
                            enabled = !busy
                        ) {

                            Text("Retry delivery")
                        }
                    }

                    ParcelStatus.PENDING -> {

                        TextButton(
                            onClick = {

                                if (confirmDelete) {

                                    viewModel.deleteParcel(
                                        parcel.id
                                    )

                                    selectedParcel =
                                        null

                                    confirmDelete =
                                        false

                                } else {

                                    confirmDelete =
                                        true
                                }
                            },
                            enabled = !busy
                        ) {

                            Text(
                                text =
                                    if (confirmDelete) {

                                        "Confirm removal"

                                    } else {

                                        "Remove package"
                                    },
                                color = PilotRed
                            )
                        }
                    }

                    else -> {}
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        selectedParcel = null

                        confirmDelete = false
                    }
                ) {

                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun InventoryStat(
    title: String,
    count: Int,
    modifier: Modifier = Modifier
) {

    var started by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        started = true
    }

    val animatedCount by
    animateIntAsState(
        targetValue =
            if (started) count else 0,
        animationSpec =
            tween(550),
        label = "inventory-$title"
    )

    val valueColor =
        if (title == "Exceptions") {

            PilotRed

        } else {

            PilotOrangeDark
        }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = PilotWhite
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text =
                    animatedCount.toString(),
                fontSize = 26.sp,
                color = valueColor,
                fontWeight =
                    FontWeight.Bold
            )

            Text(
                text = title,
                color = PilotGray,
                fontSize = 12.sp
            )
        }
    }
}
