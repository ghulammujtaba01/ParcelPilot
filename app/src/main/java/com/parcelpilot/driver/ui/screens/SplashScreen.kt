package com.parcelpilot.driver.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.R
import com.parcelpilot.driver.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {

    val logoScale = remember {
        Animatable(0.45f)
    }

    val logoAlpha = remember {
        Animatable(0f)
    }

    val brandAlpha = remember {
        Animatable(0f)
    }

    val brandOffset = remember {
        Animatable(24f)
    }

    val footerAlpha = remember {
        Animatable(0f)
    }

    val glowAlpha = remember {
        Animatable(0f)
    }

    val screenAlpha = remember {
        Animatable(1f)
    }

    val progress = remember {
        Animatable(0f)
    }

    val currentOnFinished by
    rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {

        coroutineScope {

            launch {

                logoScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio =
                            Spring.DampingRatioMediumBouncy,
                        stiffness =
                            Spring.StiffnessLow
                    )
                )
            }

            launch {

                logoAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(650)
                )
            }

            launch {

                glowAlpha.animateTo(
                    targetValue = 0.22f,
                    animationSpec = tween(1200)
                )
            }

            launch {

                delay(350)

                brandAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(650)
                )
            }

            launch {

                delay(350)

                brandOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(650)
                )
            }

            launch {

                delay(800)

                footerAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(650)
                )
            }

            launch {

                delay(850)

                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(1450)
                )
            }
        }

        delay(180)

        screenAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(350)
        )

        currentOnFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PilotBlack)
            .safeDrawingPadding()
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(screenAlpha.value)
        ) {

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-65).dp)
                    .size(300.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PilotOrange.copy(
                                    alpha = glowAlpha.value
                                ),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-25).dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Image(
                    painter = painterResource(
                        R.drawable.parcelpilot_logo
                    ),
                    contentDescription =
                        "ParcelPilot Logo",
                    modifier = Modifier
                        .size(150.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                )

                Spacer(
                    modifier = Modifier.height(22.dp)
                )

                Column(
                    modifier = Modifier
                        .offset(
                            y = brandOffset.value.dp
                        )
                        .alpha(brandAlpha.value),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Row {

                        Text(
                            text = "parcel",
                            color = PilotWhite,
                            fontSize = 44.sp,
                            fontWeight =
                                FontWeight.Black
                        )

                        Text(
                            text = "pilot.",
                            color = PilotOrange,
                            fontSize = 44.sp,
                            fontWeight =
                                FontWeight.Black
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Every parcel. Every mile.",
                        color = PilotWhite.copy(
                            alpha = 0.7f
                        ),
                        fontSize = 15.sp
                    )

                    Spacer(
                        modifier = Modifier.height(38.dp)
                    )

                    LinearProgressIndicator(
                        progress = {
                            progress.value
                        },
                        modifier = Modifier
                            .width(135.dp)
                            .height(4.dp),
                        color = PilotOrange,
                        trackColor =
                            PilotWhite.copy(alpha = 0.12f)
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text =
                            "INITIALIZING PARCELPILOT",
                        color = PilotWhite.copy(
                            alpha = 0.5f
                        ),
                        fontSize = 9.sp,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 35.dp)
                    .alpha(footerAlpha.value),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = "SMART LAST-MILE DELIVERY",
                    color = PilotOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text =
                        "Fleet & Logistics Management",
                    color = PilotWhite.copy(
                        alpha = 0.6f
                    ),
                    fontSize = 12.sp
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "Version 1.0.0",
                    color = PilotWhite.copy(
                        alpha = 0.4f
                    ),
                    fontSize = 11.sp
                )
            }
        }
    }
}
