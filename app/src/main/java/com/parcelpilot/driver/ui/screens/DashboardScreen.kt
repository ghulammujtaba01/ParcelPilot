package com.parcelpilot.driver.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.R
import com.parcelpilot.driver.model.Driver
import com.parcelpilot.driver.ui.components.DriverAvatar
import com.parcelpilot.driver.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen(
    driver: Driver,
    pendingCount: Int = 0,
    deliveredCount: Int = 0,
    failedCount: Int = 0,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {

    val total =
        pendingCount + deliveredCount + failedCount

    val progress =
        if (total == 0) 0f
        else deliveredCount.toFloat() / total

    var animateValues by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        animateValues = true
    }

    val shownDelivered by animateIntAsState(
        targetValue = if (animateValues) deliveredCount else 0,
        animationSpec = tween(550),
        label = "overviewDelivered"
    )

    val shownTotal by animateIntAsState(
        targetValue = if (animateValues) total else 0,
        animationSpec = tween(550),
        label = "overviewTotal"
    )

    val shownProgress by animateFloatAsState(
        targetValue = if (animateValues) progress else 0f,
        animationSpec = tween(650),
        label = "deliveryProgress"
    )

    val date = LocalDate.now().format(
        DateTimeFormatter.ofPattern(
            "EEEE, MMMM d",
            Locale.CANADA
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PilotBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(
                    R.drawable.parcelpilot_logo
                ),
                contentDescription = "ParcelPilot",
                modifier = Modifier.size(42.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "parcel",
                fontSize = 25.sp,
                fontWeight = FontWeight.Black,
                color = PilotBlack
            )

            Text(
                text = "pilot.",
                fontSize = 25.sp,
                fontWeight = FontWeight.Black,
                color = PilotOrangeDark
            )

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier.clickable {
                    onNavigate("profile")
                }
            ) {

                DriverAvatar(
                    driver = driver,
                    size = 46.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = date.uppercase(),
            color = PilotGray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Welcome, ${driver.fullName.substringBefore(" ")}!",
            color = PilotBlack,
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${driver.id} • ${driver.role}",
            color = PilotGray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    PilotOrangeLight,
                    RoundedCornerShape(12.dp)
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "OPERATIONS CENTRE",
                    color = PilotOrangeDark,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = driver.location,
                    color = PilotBlack,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "DRIVER",
                color = PilotOrangeDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .pilotEntrance(60),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotBlack
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Text(
                    text = "DELIVERY OVERVIEW",
                    color = PilotWhite.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "$shownDelivered of $shownTotal",
                    color = PilotWhite,
                    fontSize = 35.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Packages successfully delivered",
                    color = PilotWhite.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                LinearProgressIndicator(
                    progress = { shownProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = PilotOrange,
                    trackColor = PilotCharcoal
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${(shownProgress * 100).toInt()}% completed",
                    color = PilotOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            StatisticCard(
                title = "Pending",
                value = pendingCount,
                valueColor = PilotOrangeDark,
                modifier = Modifier.weight(1f)
            )

            StatisticCard(
                title = "Delivered",
                value = deliveredCount,
                valueColor = PilotGreen,
                modifier = Modifier.weight(1f)
            )

            StatisticCard(
                title = "Failed",
                value = failedCount,
                valueColor = PilotRed,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Quick actions",
            color = PilotBlack,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Manage your daily delivery operations",
            color = PilotGray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        DashboardAction(
            number = "01",
            title = "Add Packages",
            subtitle = "Scan QR codes and load parcels",
            onClick = {
                onNavigate("packages")
            }
        )

        DashboardAction(
            number = "02",
            title = "Deliver Package",
            subtitle = "Capture proof of delivery",
            onClick = {
                onNavigate("deliver")
            }
        )

        DashboardAction(
            number = "03",
            title = "Delivery History",
            subtitle = "View completed deliveries",
            onClick = {
                onNavigate("history")
            }
        )

        DashboardAction(
            number = "04",
            title = "Vehicle Fleet",
            subtitle = "Manage vehicles and Bluetooth",
            onClick = {
                onNavigate("fleet")
            }
        )

        DashboardAction(
            number = "05",
            title = "My Delivery Route",
            subtitle = "View addresses and navigation",
            onClick = {
                onNavigate("route")
            }
        )

        DashboardAction(
            number = "06",
            title = "Shift Management",
            subtitle = "Manage working hours",
            onClick = {
                onNavigate("shift")
            }
        )

        DashboardAction(
            number = "07",
            title = "Performance Analytics",
            subtitle = "View delivery statistics",
            onClick = {
                onNavigate("analytics")
            }
        )

        DashboardAction(
            number = "08",
            title = "Driver Profile",
            subtitle = "Personal details and digital ID",
            onClick = {
                onNavigate("profile")
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PilotRed
            )
        ) {

            Text(
                text = "Sign Out",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "PARCELPILOT OPERATIONS",
            color = PilotGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Version 1.0.0 • Canada",
            color = PilotGray,
            fontSize = 11.sp,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun StatisticCard(
    title: String,
    value: Int,
    valueColor: Color,
    modifier: Modifier = Modifier
) {

    var started by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        started = true
    }

    val animatedValue by animateIntAsState(
        targetValue = if (started) value else 0,
        animationSpec = tween(550),
        label = "statistic-$title"
    )

    Card(
        modifier = modifier.pilotEntrance(120),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PilotWhite
        )
    ) {

        Column(
            modifier = Modifier.padding(15.dp)
        ) {

            Text(
                text = animatedValue.toString(),
                color = valueColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                color = PilotGray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun DashboardAction(
    number: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val pressed by
    interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "actionPress-$number"
    )

    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .pilotEntrance(
                160 + (number.toIntOrNull() ?: 1) * 45
            )
            .scale(pressScale),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PilotWhite
        )
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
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

                Text(
                    text = number,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = PilotOrangeDark
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    color = PilotBlack,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    color = PilotGray,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "›",
                fontSize = 27.sp,
                color = PilotOrangeDark
            )
        }
    }
}

private fun Modifier.pilotEntrance(
    delayMillis: Int
): Modifier = composed {

    val entrance = remember {
        Animatable(0f)
    }

    LaunchedEffect(Unit) {

        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 330,
                delayMillis = delayMillis,
                easing = FastOutSlowInEasing
            )
        )
    }

    graphicsLayer {

        alpha = entrance.value

        translationY =
            14.dp.toPx() * (1f - entrance.value)
    }
}
