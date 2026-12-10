package com.parcelpilot.driver.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.parcelpilot.driver.data.DriverRepository
import com.parcelpilot.driver.data.remote.AuthService
import com.parcelpilot.driver.model.Driver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    var currentDriver by mutableStateOf<Driver?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf("")
        private set

    fun login(
        username: String,
        password: String
    ) {

        if (isLoading) return

        errorMessage = ""
        isLoading = true

        viewModelScope.launch {

            try {

                val authenticated = AuthService.login(
                    username,
                    password
                )

                if (authenticated) {

                    val driver =
                        DriverRepository.getDriver(username)

                    if (driver != null) {

                        currentDriver = driver

                    } else {

                        errorMessage =
                            "Driver profile not found."
                    }

                } else {

                    errorMessage =
                        "Invalid username or password."
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                errorMessage =
                    "Unable to connect to ParcelPilot server."

            } finally {

                isLoading = false
            }
        }
    }

    fun logout() {

        currentDriver = null
        errorMessage = ""
        isLoading = false
    }
}
