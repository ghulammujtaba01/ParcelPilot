package com.parcelpilot.driver.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.model.Driver
import com.parcelpilot.driver.ui.theme.*

@Composable
fun DriverAvatar(
    driver: Driver,
    size: Dp = 60.dp
) {

    val initials = driver.fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") {
            it.first().uppercase()
        }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(PilotOrangeLight)
            .border(
                width = 2.dp,
                color = PilotOrange,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {

        if (driver.photoResId != null) {

            Image(
                painter = painterResource(
                    driver.photoResId
                ),
                contentDescription = driver.fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

        } else {

            Text(
                text = initials,
                color = PilotOrangeDark,
                fontSize = (size.value * 0.32f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
