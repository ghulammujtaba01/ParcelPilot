package com.parcelpilot.driver.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.R
import com.parcelpilot.driver.model.Driver
import com.parcelpilot.driver.ui.components.DriverAvatar
import com.parcelpilot.driver.ui.theme.*

@Composable
fun ProfileScreen(
    driver: Driver,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PilotBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(onClick = onBack) {

            Text(
                text = "‹ Back to Dashboard",
                color = PilotOrangeDark,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "My Profile",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = PilotBlack
        )

        Text(
            text = "Driver account and identification",
            color = PilotGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            DriverAvatar(
                driver = driver,
                size = 115.dp
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = driver.fullName,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PilotBlack
            )

            Text(
                text = driver.role,
                fontSize = 15.sp,
                color = PilotOrangeDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = driver.id,
                color = PilotGray,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Digital Driver ID",
            color = PilotBlack,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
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
                        color = PilotWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "pilot.",
                        color = PilotOrange,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    DriverAvatar(
                        driver = driver,
                        size = 75.dp
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = driver.fullName,
                            color = PilotWhite,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = driver.role,
                            color = PilotOrange,
                            fontSize = 12.sp
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = driver.id,
                            color = PilotWhite.copy(
                                alpha = 0.7f
                            ),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                HorizontalDivider(
                    color = PilotWhite.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "DEPARTMENT",
                    color = PilotWhite.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )

                Text(
                    text = "Fleet Operations",
                    color = PilotWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "DEMO EMPLOYEE IDENTIFICATION",
                    color = PilotOrange,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(
                            PilotOrange,
                            RoundedCornerShape(20.dp)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Account information",
            color = PilotBlack,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotWhite
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                ProfileInformation(
                    label = "Full name",
                    value = driver.fullName
                )

                ProfileInformation(
                    label = "Username",
                    value = driver.username
                )

                ProfileInformation(
                    label = "Employee ID",
                    value = driver.id
                )

                ProfileInformation(
                    label = "Role",
                    value = driver.role
                )

                ProfileInformation(
                    label = "Email address",
                    value = driver.email
                )

                ProfileInformation(
                    label = "Operations location",
                    value = driver.location
                )

                ProfileInformation(
                    label = "Assigned vehicle",
                    value = driver.vehicleId
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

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
    }
}

@Composable
private fun ProfileInformation(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {

        Text(
            text = label,
            color = PilotGray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = value,
            color = PilotBlack,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )
    }

    HorizontalDivider(color = PilotBorder)
}
