package com.parcelpilot.driver.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parcelpilot.driver.R
import com.parcelpilot.driver.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    message: String = "",
    isLoading: Boolean = false
) {

    var username by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var showPassword by remember {
        mutableStateOf(false)
    }

    var localError by remember {
        mutableStateOf("")
    }

    var validationAttempt by remember {
        mutableIntStateOf(0)
    }

    var hideServerError by remember {
        mutableStateOf(false)
    }

    val focusManager =
        LocalFocusManager.current

    val logoAlpha = remember {
        Animatable(0f)
    }

    val logoScale = remember {
        Animatable(0.75f)
    }

    val cardAlpha = remember {
        Animatable(0f)
    }

    val cardOffset = remember {
        Animatable(35f)
    }

    val footerAlpha = remember {
        Animatable(0f)
    }

    val shakeOffset = remember {
        Animatable(0f)
    }

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isPressed by
    interactionSource.collectIsPressedAsState()

    val buttonScale by animateFloatAsState(
        targetValue =
            if (isPressed) 0.96f else 1f,
        animationSpec = tween(130),
        label = "loginButtonScale"
    )

    LaunchedEffect(Unit) {

        launch {

            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(600)
            )
        }

        launch {

            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(650)
            )
        }

        launch {

            delay(220)

            cardAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(550)
            )
        }

        launch {

            delay(220)

            cardOffset.animateTo(
                targetValue = 0f,
                animationSpec = tween(550)
            )
        }

        launch {

            delay(550)

            footerAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(500)
            )
        }
    }

    LaunchedEffect(message, isLoading) {

        if (isLoading) {

            hideServerError = true

        } else {

            hideServerError = false
        }
    }

    val displayedError = localError.ifBlank {

        if (hideServerError) "" else message
    }

    LaunchedEffect(
        displayedError,
        validationAttempt
    ) {

        if (displayedError.isNotBlank()) {

            shakeOffset.snapTo(0f)

            listOf(
                -8f,
                8f,
                -6f,
                6f,
                -3f,
                3f,
                0f
            ).forEach { offset ->

                shakeOffset.animateTo(
                    targetValue = offset,
                    animationSpec = tween(50)
                )
            }

        } else {

            shakeOffset.snapTo(0f)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PilotBackground)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(26.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Column(
            modifier = Modifier
                .alpha(logoAlpha.value)
                .scale(logoScale.value),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(
                    R.drawable.parcelpilot_logo
                ),
                contentDescription =
                    "ParcelPilot Logo",
                modifier = Modifier.size(100.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Row {

                Text(
                    text = "parcel",
                    color = PilotBlack,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "pilot.",
                    color = PilotOrangeDark,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "Every parcel. Every mile.",
                color = PilotGray,
                fontSize = 14.sp
            )
        }

        Spacer(
            modifier = Modifier.height(35.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset(
                    x = shakeOffset.value.dp,
                    y = cardOffset.value.dp
                )
                .alpha(cardAlpha.value),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = PilotWhite
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(22.dp)
            ) {

                Text(
                    text = "DRIVER ACCESS",
                    color = PilotOrangeDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "Welcome back.",
                    color = PilotBlack,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                Text(
                    text =
                        "Sign in to start your delivery shift.",
                    color = PilotGray,
                    fontSize = 14.sp
                )

                Spacer(
                    modifier = Modifier.height(26.dp)
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = {

                        username = it

                        localError = ""

                        hideServerError = true
                    },
                    label = {

                        Text("Driver username")
                    },
                    placeholder = {

                        Text("Enter username")
                    },
                    leadingIcon = {

                        Icon(
                            imageVector =
                                Icons.Default.Person,
                            contentDescription = null,
                            tint = PilotGray
                        )
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    isError =
                        localError.isNotBlank() &&
                                username.isBlank(),
                    shape =
                        RoundedCornerShape(12.dp),
                    modifier =
                        Modifier.fillMaxWidth(),
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor =
                                PilotOrangeDark,
                            focusedLabelColor =
                                PilotOrangeDark,
                            cursorColor =
                                PilotOrangeDark
                        )
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {

                        password = it

                        localError = ""

                        hideServerError = true
                    },
                    label = {

                        Text("Password")
                    },
                    placeholder = {

                        Text("Enter password")
                    },
                    leadingIcon = {

                        Icon(
                            imageVector =
                                Icons.Default.Lock,
                            contentDescription = null,
                            tint = PilotGray
                        )
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    isError =
                        localError.isNotBlank() &&
                                password.isBlank(),
                    shape =
                        RoundedCornerShape(12.dp),
                    modifier =
                        Modifier.fillMaxWidth(),
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType =
                                KeyboardType.Password
                        ),
                    visualTransformation =
                        if (showPassword) {

                            VisualTransformation.None

                        } else {

                            PasswordVisualTransformation()
                        },
                    trailingIcon = {

                        IconButton(
                            onClick = {

                                showPassword =
                                    !showPassword
                            },
                            enabled = !isLoading
                        ) {

                            AnimatedContent(
                                targetState =
                                    showPassword,
                                label =
                                    "passwordVisibility"
                            ) { visible ->

                                Icon(
                                    imageVector =
                                        if (visible) {

                                            Icons.Default
                                                .VisibilityOff

                                        } else {

                                            Icons.Default
                                                .Visibility
                                        },
                                    contentDescription =
                                        if (visible) {

                                            "Hide password"

                                        } else {

                                            "Show password"
                                        },
                                    tint = PilotGray
                                )
                            }
                        }
                    },
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor =
                                PilotOrangeDark,
                            focusedLabelColor =
                                PilotOrangeDark,
                            cursorColor =
                                PilotOrangeDark
                        )
                )

                AnimatedVisibility(
                    visible =
                        displayedError.isNotBlank(),
                    enter =
                        fadeIn(tween(220)) +
                                expandVertically(),
                    exit =
                        fadeOut(tween(180)) +
                                shrinkVertically()
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .background(
                                PilotRed.copy(
                                    alpha = 0.08f
                                ),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(12.dp)
                    ) {

                        Text(
                            text = displayedError,
                            color = PilotRed,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                Button(
                    onClick = {

                        if (
                            username.isBlank() ||
                            password.isBlank()
                        ) {

                            localError =
                                "Please enter your username and password."

                            validationAttempt++

                        } else {

                            localError = ""

                            hideServerError = true

                            focusManager.clearFocus()

                            onLogin(
                                username.trim(),
                                password
                            )
                        }
                    },
                    enabled = !isLoading,
                    interactionSource =
                        interactionSource,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .scale(buttonScale),
                    shape =
                        RoundedCornerShape(12.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                PilotOrangeDark,
                            contentColor =
                                PilotWhite,
                            disabledContainerColor =
                                PilotOrangeDark.copy(
                                    alpha = 0.7f
                                ),
                            disabledContentColor =
                                PilotWhite
                        )
                ) {

                    AnimatedContent(
                        targetState = isLoading,
                        label = "loginLoading"
                    ) { loading ->

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.Center
                        ) {

                            if (loading) {

                                CircularProgressIndicator(
                                    modifier =
                                        Modifier.size(21.dp),
                                    color = PilotWhite,
                                    strokeWidth = 2.dp
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(10.dp)
                                )

                                Text(
                                    text =
                                        "Signing in...",
                                    fontSize = 15.sp,
                                    fontWeight =
                                        FontWeight.Bold
                                )

                            } else {

                                Text(
                                    text = "Sign In",
                                    fontSize = 16.sp,
                                    fontWeight =
                                        FontWeight.Bold
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(10.dp)
                                )

                                Icon(
                                    imageVector =
                                        Icons.Default
                                            .ArrowForward,
                                    contentDescription =
                                        null,
                                    modifier =
                                        Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                HorizontalDivider(
                    color = PilotBorder
                )

                Spacer(
                    modifier = Modifier.height(18.dp)
                )

                Text(
                    text =
                        "Authorized driver access only",
                    color = PilotGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier =
                        Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(
            modifier = Modifier.height(28.dp)
        )

        Column(
            modifier =
                Modifier.alpha(footerAlpha.value),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "PARCELPILOT OPERATIONS",
                color = PilotBlack,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Ottawa, Ontario • Canada",
                color = PilotGray,
                fontSize = 13.sp
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Text(
                text = "Version 1.0.0",
                color = PilotGray,
                fontSize = 11.sp
            )
        }
    }
}
