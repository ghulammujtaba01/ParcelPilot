package com.parcelpilot.driver.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.ui.theme.*
import com.parcelpilot.driver.utils.DailyDeliveryStats

@Composable
fun WeeklyDeliveryChart(
    stats: List<DailyDeliveryStats>
) {

    val maxValue = stats.maxOfOrNull {
        it.delivered + it.failed
    }?.coerceAtLeast(1) ?: 1

    val successfulDeliveries =
        stats.sumOf { it.delivered }

    var started by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        started = true
    }

    val animatedSuccessful by animateIntAsState(
        targetValue =
            if (started) successfulDeliveries else 0,
        animationSpec = tween(850),
        label = "weeklySuccessful"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = PilotWhite
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = "Delivery Activity",
                color = PilotBlack,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Last seven days",
                color = PilotGray,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {

                ChartLegend(
                    color = PilotOrange,
                    label = "Delivered"
                )

                ChartLegend(
                    color = PilotRed,
                    label = "Failed"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(6.dp),
                verticalAlignment =
                    Alignment.Bottom
            ) {

                stats.forEachIndexed { index, item ->

                    key(index, item.day) {

                        AnimatedDeliveryBar(
                            item = item,
                            maxValue = maxValue,
                            index = index,
                            started = started,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(
                color = PilotBorder
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text =
                    "$animatedSuccessful successful deliveries in the last 7 days",
                color = PilotOrangeDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AnimatedDeliveryBar(
    item: DailyDeliveryStats,
    maxValue: Int,
    index: Int,
    started: Boolean,
    modifier: Modifier = Modifier
) {

    val total =
        item.delivered + item.failed

    val targetDelivered =
        140f * item.delivered / maxValue

    val targetFailed =
        140f * item.failed / maxValue

    val deliveredHeight by animateFloatAsState(
        targetValue =
            if (started) targetDelivered else 0f,
        animationSpec = tween(
            durationMillis = 700,
            delayMillis = index * 75,
            easing = FastOutSlowInEasing
        ),
        label = "deliveredBar-$index"
    )

    val failedHeight by animateFloatAsState(
        targetValue =
            if (started) targetFailed else 0f,
        animationSpec = tween(
            durationMillis = 700,
            delayMillis = index * 75,
            easing = FastOutSlowInEasing
        ),
        label = "failedBar-$index"
    )

    val animatedTotal by animateIntAsState(
        targetValue =
            if (started) total else 0,
        animationSpec = tween(
            durationMillis = 700,
            delayMillis = index * 75
        ),
        label = "barTotal-$index"
    )

    Column(
        modifier = modifier,
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Text(
            text = animatedTotal.toString(),
            color = PilotBlack,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(7.dp))

        Box(
            modifier = Modifier
                .width(25.dp)
                .height(140.dp),
            contentAlignment =
                Alignment.BottomCenter
        ) {

            if (total == 0 &&
                deliveredHeight < 0.1f &&
                failedHeight < 0.1f
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            PilotBorder,
                            RoundedCornerShape(4.dp)
                        )
                )

            } else {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(5.dp))
                ) {

                    if (failedHeight > 0f) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(failedHeight.dp)
                                .background(PilotRed)
                        )
                    }

                    if (deliveredHeight > 0f) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(deliveredHeight.dp)
                                .background(PilotOrange)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = item.day,
            color = PilotGray,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun ChartLegend(
    color: Color,
    label: String
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    color,
                    RoundedCornerShape(3.dp)
                )
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = label,
            color = PilotGray,
            fontSize = 11.sp
        )
    }
}
