package com.parcelpilot.driver.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.model.Driver
import com.parcelpilot.driver.model.DriverShift
import com.parcelpilot.driver.model.Parcel
import com.parcelpilot.driver.ui.components.DriverAvatar
import com.parcelpilot.driver.ui.components.ScreenHeader
import com.parcelpilot.driver.ui.components.WeeklyDeliveryChart
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.AnalyticsUtils
import com.parcelpilot.driver.utils.DateTimeUtils

@Composable
fun AnalyticsScreen(
    driver: Driver,
    parcels: List<Parcel>,
    shifts: List<DriverShift>,
    onBack: () -> Unit
) {

    var period by rememberSaveable {
        mutableStateOf("Last 7 Days")
    }

    val driverParcels = parcels.filter {
        it.driverId == driver.id
    }

    val driverShifts = shifts.filter {
        it.driverId == driver.id
    }

    val stats = AnalyticsUtils.calculateStats(
        parcels = driverParcels,
        shifts = driverShifts,
        period = period
    )

    val weeklyStats =
        AnalyticsUtils.getWeeklyStats(
            driverParcels
        )

    val attempted =
        stats.delivered + stats.failed

    var started by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        started = true
    }

    val animatedSuccessRate by animateFloatAsState(
        targetValue =
            if (started && attempted > 0) {

                stats.successRate.toFloat()
                    .coerceIn(0f, 100f)

            } else {

                0f
            },
        animationSpec = tween(
            durationMillis = 850,
            easing = FastOutSlowInEasing
        ),
        label = "successRate"
    )

    val animatedProductivity by animateFloatAsState(
        targetValue =
            if (started && stats.workingMillis > 0) {

                stats.deliveriesPerHour.toFloat()

            } else {

                0f
            },
        animationSpec = tween(
            durationMillis = 650,
            easing = FastOutSlowInEasing
        ),
        label = "productivity"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PilotBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        ScreenHeader(
            title = "Performance Analytics",
            subtitle = "Track your delivery performance",
            onBack = onBack
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .analyticsEntrance(0),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotWhite
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                DriverAvatar(
                    driver = driver,
                    size = 55.dp
                )

                Spacer(
                    modifier = Modifier.width(14.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = driver.fullName,
                        color = PilotBlack,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = driver.role,
                        color = PilotGray,
                        fontSize = 12.sp
                    )

                    Text(
                        text = driver.id,
                        color = PilotOrangeDark,
                        fontSize = 11.sp
                    )
                }

                Icon(
                    imageVector =
                        Icons.Default.Assessment,
                    contentDescription = null,
                    tint = PilotOrangeDark,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = "Reporting Period",
            color = PilotBlack,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(7.dp)
        ) {

            listOf(
                "Today",
                "Last 7 Days",
                "All Time"
            ).forEach { option ->

                FilterChip(
                    selected = period == option,
                    onClick = {

                        period = option
                    },
                    label = {

                        Text(
                            text = option,
                            fontSize = 11.sp
                        )
                    },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            selectedContainerColor =
                                PilotOrangeLight,
                            selectedLabelColor =
                                PilotOrangeDark
                        )
                )
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .analyticsEntrance(80),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotBlack
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text =
                                "DELIVERY SUCCESS RATE",
                            color = PilotOrange,
                            fontWeight =
                                FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )

                        Spacer(
                            modifier =
                                Modifier.height(14.dp)
                        )

                        Text(
                            text =
                                if (attempted == 0) {

                                    "—"

                                } else {

                                    AnalyticsUtils
                                        .formatPercentage(
                                            animatedSuccessRate
                                                .toDouble()
                                        )
                                },
                            color = PilotWhite,
                            fontWeight =
                                FontWeight.Black,
                            fontSize = 42.sp
                        )

                        Crossfade(
                            targetState = period,
                            animationSpec = tween(250),
                            label = "reportingPeriod"
                        ) { selectedPeriod ->

                            Text(
                                text =
                                    "$selectedPeriod • Delivery performance",
                                color = PilotWhite.copy(
                                    alpha = 0.6f
                                ),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.size(90.dp),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            progress = {

                                (
                                        animatedSuccessRate /
                                                100f
                                        ).coerceIn(0f, 1f)
                            },
                            modifier =
                                Modifier.fillMaxSize(),
                            color = PilotOrange,
                            trackColor = PilotCharcoal,
                            strokeWidth = 9.dp
                        )

                        Icon(
                            imageVector =
                                Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = PilotOrange,
                            modifier =
                                Modifier.size(35.dp)
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                HorizontalDivider(
                    color = PilotWhite.copy(
                        alpha = 0.15f
                    )
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                val resultText =
                    if (attempted == 0) {

                        "Complete deliveries to generate your performance rating."

                    } else {

                        "${stats.delivered} successful out of $attempted recorded delivery outcomes."
                    }

                Crossfade(
                    targetState = resultText,
                    animationSpec = tween(250),
                    label = "deliveryOutcome"
                ) { result ->

                    Text(
                        text = result,
                        color = PilotWhite.copy(
                            alpha = 0.75f
                        ),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(22.dp)
        )

        Text(
            text = "Parcel Overview",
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

            AnalyticsMetric(
                title = "Total packages",
                value =
                    stats.totalPackages.toString(),
                icon =
                    Icons.Default.Inventory2,
                color = PilotOrangeDark,
                modifier = Modifier.weight(1f),
                delayMillis = 120
            )

            AnalyticsMetric(
                title = "Delivered",
                value = stats.delivered.toString(),
                icon =
                    Icons.Default.CheckCircle,
                color = PilotGreen,
                modifier = Modifier.weight(1f),
                delayMillis = 180
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            AnalyticsMetric(
                title = "Pending",
                value = stats.pending.toString(),
                icon =
                    Icons.Default.PendingActions,
                color = PilotOrangeDark,
                modifier = Modifier.weight(1f),
                delayMillis = 220
            )

            AnalyticsMetric(
                title = "Failed",
                value = stats.failed.toString(),
                icon =
                    Icons.Default.ErrorOutline,
                color = PilotRed,
                modifier = Modifier.weight(1f),
                delayMillis = 280
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .analyticsEntrance(320)
        ) {

            WeeklyDeliveryChart(
                stats = weeklyStats
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text = "Workforce Productivity",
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

            AnalyticsMetric(
                title = "Working hours",
                value =
                    DateTimeUtils.formatDuration(
                        stats.workingMillis
                    ),
                icon =
                    Icons.Default.AccessTime,
                color = PilotOrangeDark,
                modifier = Modifier.weight(1f),
                delayMillis = 360
            )

            AnalyticsMetric(
                title = "Completed shifts",
                value =
                    stats.completedShifts.toString(),
                icon =
                    Icons.Default.CheckCircle,
                color = PilotGreen,
                modifier = Modifier.weight(1f),
                delayMillis = 420
            )
        }

        Spacer(
            modifier = Modifier.height(14.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .analyticsEntrance(460),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotOrangeLight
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
                        Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = PilotOrangeDark,
                    modifier = Modifier.size(40.dp)
                )

                Spacer(
                    modifier = Modifier.width(14.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text =
                            if (stats.workingMillis > 0) {

                                AnalyticsUtils
                                    .formatDecimal(
                                        animatedProductivity
                                            .toDouble()
                                    )

                            } else {

                                "—"
                            },
                        color = PilotOrangeDark,
                        fontWeight =
                            FontWeight.Black,
                        fontSize = 29.sp
                    )

                    Text(
                        text =
                            "Deliveries per working hour",
                        color = PilotBlack,
                        fontSize = 13.sp,
                        fontWeight =
                            FontWeight.Medium
                    )

                    Text(
                        text =
                            "Based on completed shifts",
                        color = PilotGray,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .analyticsEntrance(500),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotWhite
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Performance Insights",
                    color = PilotBlack,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                val insight = when {

                    attempted == 0 ->

                        "Your performance insights will appear once you complete deliveries."

                    stats.successRate >= 95 ->

                        "Excellent delivery performance. Continue following safe and accurate delivery procedures."

                    stats.successRate >= 80 ->

                        "Good delivery performance. Review delivery exceptions to identify improvement opportunities."

                    else ->

                        "Review unsuccessful deliveries and their recorded reasons."
                }

                Crossfade(
                    targetState = insight,
                    animationSpec = tween(300),
                    label = "performanceInsight"
                ) { currentInsight ->

                    Text(
                        text = currentInsight,
                        color = PilotGray,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        Text(
            text =
                "Delivery outcomes use completion dates. Pending parcels use loading dates. Working hours use completed shifts. The weekly chart always shows the last seven days.",
            color = PilotGray,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text =
                "PARCELPILOT • PERFORMANCE INTELLIGENCE",
            color = PilotGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )
    }
}

@Composable
private fun AnalyticsMetric(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    delayMillis: Int = 0
) {

    var started by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        started = true
    }

    val numericValue = value.toIntOrNull()

    val animatedValue by animateIntAsState(
        targetValue =
            if (started) {

                numericValue ?: 0

            } else {

                0
            },
        animationSpec = tween(
            durationMillis = 650,
            easing = FastOutSlowInEasing
        ),
        label = "analytics-$title"
    )

    Card(
        modifier = modifier
            .analyticsEntrance(delayMillis),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = PilotWhite
        )
    ) {

        Column(
            modifier = Modifier.padding(17.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        color.copy(alpha = 0.1f),
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            if (numericValue != null) {

                Text(
                    text = animatedValue.toString(),
                    color = color,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )

            } else {

                Crossfade(
                    targetState = value,
                    animationSpec = tween(250),
                    label = "metric-$title"
                ) { currentValue ->

                    Text(
                        text = currentValue,
                        color = color,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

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

private fun Modifier.analyticsEntrance(
    delayMillis: Int
): Modifier = composed {

    val entrance = remember {
        Animatable(0f)
    }

    LaunchedEffect(Unit) {

        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 400,
                delayMillis = delayMillis,
                easing = FastOutSlowInEasing
            )
        )
    }

    graphicsLayer {

        alpha = entrance.value

        translationY =
            18.dp.toPx() * (1f - entrance.value)
    }
}
