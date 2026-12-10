package com.parcelpilot.driver.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.R
import com.parcelpilot.driver.ui.theme.*

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {

                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    tint = PilotOrangeDark
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Image(
                painter = painterResource(
                    R.drawable.parcelpilot_logo
                ),
                contentDescription = "ParcelPilot",
                modifier = Modifier.size(35.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "parcel",
                color = PilotBlack,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "pilot.",
                color = PilotOrangeDark,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            fontSize = 29.sp,
            color = PilotBlack,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = PilotGray
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}
