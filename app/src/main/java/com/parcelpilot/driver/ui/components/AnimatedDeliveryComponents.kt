package com.parcelpilot.driver.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.ui.theme.*

@Composable
fun AnimatedScannerIcon(
    size: Dp = 64.dp
) {

    val transition = rememberInfiniteTransition(
        label = "scannerAnimation"
    )

    val scanPosition by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1400,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scannerPulse"
    )

    Box(
        modifier = Modifier
            .size(size)
            .scale(pulse)
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {

        Icon(
            imageVector = Icons.Default.QrCodeScanner,
            contentDescription = "QR scanner",
            tint = PilotOrange,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(
                    y = (size - 6.dp) * scanPosition
                )
                .fillMaxWidth(0.85f)
                .height(2.dp)
                .background(
                    PilotOrange,
                    RoundedCornerShape(4.dp)
                )
        )
    }
}

@Composable
fun AnimatedSuccessIcon(
    size: Dp = 70.dp
) {

    val scale = remember {
        Animatable(0.2f)
    }

    val opacity = remember {
        Animatable(0f)
    }

    LaunchedEffect(Unit) {

        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio =
                    Spring.DampingRatioMediumBouncy,
                stiffness =
                    Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(Unit) {

        opacity.animateTo(
            targetValue = 1f,
            animationSpec = tween(250)
        )
    }

    Icon(
        imageVector = Icons.Default.CheckCircle,
        contentDescription = "Success",
        tint = PilotGreen,
        modifier = Modifier
            .size(size)
            .graphicsLayer {

                scaleX = scale.value
                scaleY = scale.value
                alpha = opacity.value
            }
    )
}

@Composable
fun DeliverySuccessDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {

            AnimatedSuccessIcon(
                size = 85.dp
            )
        },
        title = {

            Text(
                text = title,
                color = PilotGreen,
                fontWeight = FontWeight.Bold
            )
        },
        text = {

            Text(
                text = message,
                color = PilotGray,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        },
        confirmButton = {

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PilotGreen,
                    contentColor = PilotWhite
                )
            ) {

                Text(
                    text = "Continue",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        containerColor = PilotWhite,
        shape = RoundedCornerShape(24.dp)
    )
}
