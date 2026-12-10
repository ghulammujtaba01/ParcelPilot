package com.parcelpilot.driver.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.model.Driver
import com.parcelpilot.driver.model.DriverShift
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.components.PdfExportButton
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.DateTimeUtils
import com.parcelpilot.driver.utils.PdfReportUtils
import com.parcelpilot.driver.viewmodel.ShiftViewModel
import java.util.Locale

@Composable
fun ShiftScreen(
    driver: Driver,
    parcels: List<Parcel>,
    viewModel: ShiftViewModel,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val currentShift by
    viewModel.currentShift.collectAsState()

    val shifts by
    viewModel.shifts.collectAsState()

    val currentTime by
    viewModel.currentTime.collectAsState()

    val message by
    viewModel.message.collectAsState()

    var confirmEndShift by remember {

        mutableStateOf(false)
    }

    var selectedShift by remember {

        mutableStateOf<DriverShift?>(null)
    }

    val snackbarHost = remember {

        SnackbarHostState()
    }

    LaunchedEffect(message) {

        if (message.isNotBlank()) {

            snackbarHost.showSnackbar(message)

            viewModel.clearMessage()
        }
    }

    val active = currentShift

    val onBreak =
        active?.breakStartedAt != null

    val status = when {

        active == null -> "OFF DUTY"

        onBreak -> "ON BREAK"

        else -> "ON DUTY"
    }

    val statusColor = when {

        active == null -> PilotGray

        onBreak -> PilotYellow

        else -> PilotGreen
    }

    val workingDuration =
        active?.getWorkingDuration(
            currentTime
        ) ?: 0L

    val breakDuration =
        active?.getBreakDuration(
            currentTime
        ) ?: 0L

    val totalDuration =
        active?.getTotalDuration(
            currentTime
        ) ?: 0L

    val completedShifts = shifts.filter {

        it.endedAt != null
    }

    val totalWorkingMillis =
        completedShifts.sumOf {

            it.getWorkingDuration()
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
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(horizontal = 20.dp)
        ) {

            ScreenHeader(
                title = "Shift Management",
                subtitle = "Manage working hours and breaks",
                onBack = onBack
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PilotBlack
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(
                                    statusColor,
                                    RoundedCornerShape(10.dp)
                                )
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        Text(
                            text = status,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 2.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(22.dp)
                    )

                    Icon(
                        imageVector =
                            Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = PilotOrange,
                        modifier = Modifier.size(45.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = formatLiveTimer(
                            workingDuration
                        ),
                        fontSize = 43.sp,
                        fontWeight = FontWeight.Black,
                        color = PilotWhite
                    )

                    Text(
                        text = "Working time",
                        color = PilotWhite.copy(
                            alpha = 0.6f
                        ),
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    HorizontalDivider(
                        color = PilotWhite.copy(
                            alpha = 0.15f
                        )
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = formatLiveTimer(
                                    totalDuration
                                ),
                                color = PilotWhite,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Total shift",
                                color = PilotWhite.copy(
                                    alpha = 0.6f
                                ),
                                fontSize = 11.sp
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = formatLiveTimer(
                                    breakDuration
                                ),
                                color = PilotOrange,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Break time",
                                color = PilotWhite.copy(
                                    alpha = 0.6f
                                ),
                                fontSize = 11.sp
                            )
                        }
                    }

                    if (active != null) {

                        Spacer(
                            modifier =
                                Modifier.height(18.dp)
                        )

                        Text(
                            text = "Clocked in at ${
                                DateTimeUtils.formatTime(
                                    active.startedAt
                                )
                            }",
                            color = PilotWhite.copy(
                                alpha = 0.6f
                            ),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            if (active == null) {

                ShiftActionButton(
                    title = "Clock In",
                    color = PilotGreen,
                    icon = Icons.Default.PlayArrow,
                    onClick = {

                        viewModel.startShift()
                    }
                )

            } else {

                ShiftActionButton(
                    title = if (onBreak) {

                        "Resume Shift"

                    } else {

                        "Start Break"
                    },
                    color = PilotOrangeDark,
                    icon = if (onBreak) {

                        Icons.Default.PlayArrow

                    } else {

                        Icons.Default.Pause
                    },
                    onClick = {

                        if (onBreak) {

                            viewModel.resumeShift()

                        } else {

                            viewModel.startBreak()
                        }
                    }
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                ShiftActionButton(
                    title = "Clock Out",
                    color = PilotRed,
                    icon = Icons.Default.Stop,
                    onClick = {

                        confirmEndShift = true
                    }
                )
            }

            Spacer(
                modifier = Modifier.height(26.dp)
            )

            Text(
                text = "Working Summary",
                color = PilotBlack,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                ShiftSummaryCard(
                    title = "Completed shifts",
                    value =
                        completedShifts.size.toString(),
                    modifier = Modifier.weight(1f)
                )

                ShiftSummaryCard(
                    title = "Total working time",
                    value =
                        DateTimeUtils.formatDuration(
                            totalWorkingMillis
                        ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(
                modifier = Modifier.height(26.dp)
            )

            Text(
                text = "Shift History",
                color = PilotBlack,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                text = driver.fullName,
                color = PilotGray,
                fontSize = 13.sp
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            if (completedShifts.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PilotWhite
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = PilotGray,
                            modifier = Modifier.size(45.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(
                            text = "No completed shifts",
                            color = PilotBlack,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Your completed shifts will appear here.",
                            color = PilotGray,
                            fontSize = 12.sp
                        )
                    }
                }

            } else {

                completedShifts.forEach { shift ->

                    ShiftHistoryCard(
                        shift = shift,
                        onClick = {

                            selectedShift = shift
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "PARCELPILOT • WORKFORCE MANAGEMENT",
                color = PilotGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )
        }
    }

    if (confirmEndShift) {

        AlertDialog(
            onDismissRequest = {

                confirmEndShift = false
            },
            title = {

                Text("End your shift?")
            },
            text = {

                Text(
                    "Your working hours and delivery summary " +
                            "will be saved to your shift history."
                )
            },
            confirmButton = {

                Button(
                    onClick = {

                        viewModel.endShift(parcels)

                        confirmEndShift = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PilotRed
                    )
                ) {

                    Text("Clock Out")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        confirmEndShift = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }

    selectedShift?.let { shift ->

        AlertDialog(
            onDismissRequest = {

                selectedShift = null
            },
            title = {

                Text(
                    text = "Shift Report",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(
                            rememberScrollState()
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                PilotGreen.copy(alpha = 0.1f)
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = PilotGreen
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text(
                                text = "Shift Successfully Completed",
                                color = PilotGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    ShiftReportRow(
                        "Driver",
                        driver.fullName
                    )

                    ShiftReportRow(
                        "Employee ID",
                        driver.id
                    )

                    ShiftReportRow(
                        "Date",
                        DateTimeUtils.formatDate(
                            shift.startedAt
                        )
                    )

                    ShiftReportRow(
                        "Clock in",
                        DateTimeUtils.formatTime(
                            shift.startedAt
                        )
                    )

                    ShiftReportRow(
                        "Clock out",
                        DateTimeUtils.formatTime(
                            shift.endedAt
                        )
                    )

                    ShiftReportRow(
                        "Working time",
                        DateTimeUtils.formatDuration(
                            shift.getWorkingDuration()
                        )
                    )

                    ShiftReportRow(
                        "Break time",
                        DateTimeUtils.formatDuration(
                            shift.totalBreakMillis
                        )
                    )

                    ShiftReportRow(
                        "Completed deliveries",
                        shift.completedDeliveries.toString()
                    )

                    ShiftReportRow(
                        "Failed deliveries",
                        shift.failedDeliveries.toString()
                    )

                    HorizontalDivider(
                        color = PilotBorder
                    )

                    Text(
                        text = "Shift Documentation",
                        color = PilotBlack,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Generate a branded PDF report containing your working hours, breaks and delivery summary.",
                        color = PilotGray,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    if (shift.endedAt != null) {

                        PdfExportButton(
                            title = "Export Shift Report",
                            createPdf = {

                                PdfReportUtils.createShiftReport(
                                    context = context,
                                    driver = driver,
                                    shift = shift
                                )
                            }
                        )
                    }

                    Text(
                        text = "PDF document • Share securely",
                        color = PilotGray,
                        fontSize = 10.sp,
                        modifier = Modifier.align(
                            Alignment.CenterHorizontally
                        )
                    )
                }
            },
            confirmButton = {

                Button(
                    onClick = {

                        selectedShift = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PilotOrangeDark,
                        contentColor = PilotWhite
                    )
                ) {

                    Text("Close")
                }
            }
        )
    }
}

private fun formatLiveTimer(
    millis: Long
): String {

    val totalSeconds =
        millis.coerceAtLeast(0L) / 1000

    val hours = totalSeconds / 3600

    val minutes =
        (totalSeconds % 3600) / 60

    val seconds = totalSeconds % 60

    return String.format(
        Locale.CANADA,
        "%02d:%02d:%02d",
        hours,
        minutes,
        seconds
    )
}

@Composable
private fun ShiftActionButton(
    title: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = PilotWhite
        )
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null
        )

        Spacer(
            modifier = Modifier.width(10.dp)
        )

        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ShiftSummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PilotWhite
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = value,
                color = PilotOrangeDark,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                text = title,
                color = PilotGray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun ShiftHistoryCard(
    shift: DriverShift,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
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
                        Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PilotGreen
                )

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = DateTimeUtils.formatDate(
                            shift.startedAt
                        ),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PilotBlack
                    )

                    Text(
                        text = "Completed shift",
                        fontSize = 11.sp,
                        color = PilotGreen
                    )
                }

                Text(
                    text = DateTimeUtils.formatDuration(
                        shift.getWorkingDuration()
                    ),
                    color = PilotOrangeDark,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            HorizontalDivider(
                color = PilotBorder
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "${
                    DateTimeUtils.formatTime(
                        shift.startedAt
                    )
                } - ${
                    DateTimeUtils.formatTime(
                        shift.endedAt
                    )
                }",
                color = PilotGray,
                fontSize = 13.sp
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "${shift.completedDeliveries} delivered • " +
                        "${shift.failedDeliveries} failed",
                color = PilotBlack,
                fontSize = 12.sp
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = PilotOrangeDark
                )
            ) {

                Text(
                    text = "View Shift Report",
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ShiftReportRow(
    label: String,
    value: String
) {

    Column {

        Text(
            text = label,
            color = PilotGray,
            fontSize = 12.sp
        )

        Text(
            text = value,
            color = PilotBlack,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}
