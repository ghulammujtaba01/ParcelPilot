package com.parcelpilot.driver.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.ui.components.PackageCard
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.components.AnimatedScannerIcon
import com.parcelpilot.driver.ui.components.AnimatedSuccessIcon
import com.parcelpilot.driver.ui.components.DeliverySuccessDialog
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.ImageUtils
import com.parcelpilot.driver.utils.rememberQRScanner
import com.parcelpilot.driver.viewmodel.ParcelViewModel
import kotlinx.coroutines.launch

@Composable
fun DeliverScreen(
    viewModel: ParcelViewModel,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    val parcel by
    viewModel.selectedParcel.collectAsState()

    val matches by
    viewModel.matchingParcels.collectAsState()

    val message by
    viewModel.message.collectAsState()

    val busy by
    viewModel.busy.collectAsState()

    var notes by rememberSaveable {
        mutableStateOf("")
    }

    var location by rememberSaveable {
        mutableStateOf("Front door")
    }

    var showFailureDialog by remember {
        mutableStateOf(false)
    }

    var showSuccessDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var failureReason by rememberSaveable {
        mutableStateOf("Customer unavailable")
    }

    var captureParcelId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var captureLocation by rememberSaveable {
        mutableStateOf("")
    }

    var captureNotes by rememberSaveable {
        mutableStateOf("")
    }

    val snackbarHost = remember {
        SnackbarHostState()
    }

    val scanner = rememberQRScanner(
        onResult = { content ->

            notes = ""

            location = "Front door"

            viewModel.findParcelForDelivery(content)
        }
    )

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->

            val packageId = captureParcelId

            if (
                bitmap != null &&
                packageId != null
            ) {

                try {

                    val encoded =
                        ImageUtils.bitmapToBase64(
                            bitmap
                        )

                    viewModel.completeDelivery(
                        parcelId = packageId,
                        photo = encoded,
                        location = captureLocation,
                        notes = captureNotes
                    )

                } catch (e: Exception) {

                    scope.launch {

                        snackbarHost.showSnackbar(
                            "Unable to save delivery photograph."
                        )
                    }
                }

            } else {

                scope.launch {

                    snackbarHost.showSnackbar(
                        "Photo cancelled. Package remains pending."
                    )
                }
            }

            captureParcelId = null
        }

    val launchCamera: () -> Unit = {

        try {

            cameraLauncher.launch(null)

        } catch (e: Exception) {

            captureParcelId = null

            scope.launch {

                snackbarHost.showSnackbar(
                    "Unable to open the camera."
                )
            }
        }
    }

    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (
                granted &&
                captureParcelId != null
            ) {

                launchCamera()

            } else {

                captureParcelId = null

                scope.launch {

                    snackbarHost.showSnackbar(
                        "Camera permission is required for delivery proof."
                    )
                }
            }
        }

    LaunchedEffect(message) {

        if (message.isNotBlank()) {

            if (
                message ==
                "Delivery completed successfully!"
            ) {

                showSuccessDialog = true

                notes = ""

                location = "Front door"

                viewModel.clearMessage()

            } else {

                snackbarHost.showSnackbar(message)

                viewModel.clearMessage()
            }
        }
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
                .imePadding()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(horizontal = 20.dp)
        ) {

            ScreenHeader(
                title = "Deliver Package",
                subtitle =
                    "Verify parcel and capture proof of delivery",
                onBack = {

                    viewModel.clearSelection()

                    onBack()
                }
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PilotBlack
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    AnimatedScannerIcon(
                        size = 65.dp
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Text(
                        text = "Verify package",
                        color = PilotWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Scan the QR code before delivery.",
                        color = PilotWhite.copy(
                            alpha = 0.7f
                        ),
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Button(
                        onClick = scanner,
                        enabled =
                            !busy &&
                                    captureParcelId == null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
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

                        Text(
                            text =
                                "Scan Package QR Code",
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
                        .padding(top = 14.dp),
                    color = PilotOrange,
                    trackColor = PilotBorder
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            if (matches.isNotEmpty()) {

                Text(
                    text =
                        "Select the correct package",
                    color = PilotBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                matches.forEach { match ->

                    PackageCard(
                        parcel = match,
                        onClick = {

                            if (!busy) {

                                viewModel.selectParcel(
                                    match
                                )
                            }
                        }
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )
                }
            }

            parcel?.let { item ->

                key(item.id) {

                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),
                        shape =
                            RoundedCornerShape(14.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    PilotGreen.copy(
                                        alpha = 0.1f
                                    )
                            )
                    ) {

                        Row(
                            modifier =
                                Modifier.padding(15.dp),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            AnimatedSuccessIcon(
                                size = 38.dp
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )

                            Column {

                                Text(
                                    text =
                                        "PACKAGE VERIFIED",
                                    color = PilotGreen,
                                    fontSize = 13.sp,
                                    fontWeight =
                                        FontWeight.Bold
                                )

                                Text(
                                    text =
                                        "Ready for delivery confirmation.",
                                    color = PilotGray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )

                    PackageCard(
                        parcel = item,
                        onClick = {}
                    )

                    Spacer(
                        modifier =
                            Modifier.height(24.dp)
                    )

                    Text(
                        text = "Delivery location",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = PilotBlack
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    listOf(
                        "Front door",
                        "Back door",
                        "Reception",
                        "Mailroom",
                        "Handed to recipient",
                        "Other"
                    ).forEach { option ->

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected =
                                    location == option,
                                onClick = {

                                    location = option
                                },
                                enabled = !busy
                            )

                            Text(option)
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = {

                            notes = it
                        },
                        label = {

                            Text(
                                "Delivery notes (optional)"
                            )
                        },
                        enabled = !busy,
                        modifier =
                            Modifier.fillMaxWidth(),
                        minLines = 2,
                        shape =
                            RoundedCornerShape(14.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )

                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),
                        shape =
                            RoundedCornerShape(16.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    PilotWhite
                            )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(18.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint =
                                        PilotOrangeDark
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(10.dp)
                                )

                                Text(
                                    text =
                                        "Proof of delivery",
                                    color = PilotBlack,
                                    fontSize = 17.sp,
                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            Text(
                                text =
                                    "A photograph is required to complete this delivery.",
                                color = PilotGray,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )

                    Button(
                        onClick = {

                            captureParcelId = item.id

                            captureLocation = location

                            captureNotes = notes

                            val granted =
                                ContextCompat
                                    .checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) ==
                                        PackageManager.PERMISSION_GRANTED

                            if (granted) {

                                launchCamera()

                            } else {

                                cameraPermissionLauncher
                                    .launch(
                                        Manifest.permission.CAMERA
                                    )
                            }
                        },
                        enabled =
                            !busy &&
                                    captureParcelId == null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape =
                            RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    PilotGreen,
                                contentColor =
                                    PilotWhite
                            )
                    ) {

                        if (busy) {

                            CircularProgressIndicator(
                                modifier =
                                    Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = PilotWhite
                            )

                        } else {

                            Icon(
                                imageVector =
                                    Icons.Default.CameraAlt,
                                contentDescription = null
                            )
                        }

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text(
                            text =
                                if (busy) {

                                    "Processing..."

                                } else {

                                    "Mark as Delivered"
                                },
                            fontWeight =
                                FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    OutlinedButton(
                        onClick = {

                            showFailureDialog = true
                        },
                        enabled =
                            !busy &&
                                    captureParcelId == null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape =
                            RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults
                                .outlinedButtonColors(
                                    contentColor =
                                        PilotRed
                                )
                    ) {

                        Text("Unable to Deliver")
                    }
                }
            }

            if (
                parcel == null &&
                matches.isEmpty()
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = PilotGray,
                        modifier =
                            Modifier.size(60.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    Text(
                        text = "Ready for delivery",
                        color = PilotBlack,
                        fontSize = 20.sp,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Text(
                        text =
                            "Scan a parcel to continue.",
                        color = PilotGray,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )
        }
    }

    if (showSuccessDialog) {

        DeliverySuccessDialog(
            title = "Delivery Successful!",
            message =
                "The package has been delivered and photographic proof has been saved to your delivery history.",
            onDismiss = {

                showSuccessDialog = false
            }
        )
    }

    if (
        showFailureDialog &&
        parcel != null
    ) {

        AlertDialog(
            onDismissRequest = {

                showFailureDialog = false
            },
            title = {

                Text("Delivery exception")
            },
            text = {

                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    )
                ) {

                    Text(
                        "Select the reason for the failed delivery."
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    listOf(
                        "Customer unavailable",
                        "Incorrect address",
                        "Unable to access building",
                        "Unsafe delivery location",
                        "Package damaged",
                        "Severe weather",
                        "Other"
                    ).forEach { reason ->

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected =
                                    failureReason == reason,
                                onClick = {

                                    failureReason = reason
                                }
                            )

                            Text(
                                text = reason,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {

                Button(
                    onClick = {

                        parcel?.let {

                            viewModel.failDelivery(
                                parcelId = it.id,
                                reason = failureReason,
                                notes = notes
                            )
                        }

                        showFailureDialog = false
                    },
                    enabled = !busy,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = PilotRed
                        )
                ) {

                    Text("Record exception")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        showFailureDialog = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}
