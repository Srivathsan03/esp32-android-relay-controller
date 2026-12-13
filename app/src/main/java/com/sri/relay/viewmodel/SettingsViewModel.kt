package com.sri.relay.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sri.relay.data.DeviceClient
import com.sri.relay.data.NetworkUtils
import com.sri.relay.data.WifiConfigRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class SettingsUiState(
    val ssid: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    fun updateSsid(ssid: String) {
        _state.update { it.copy(ssid = ssid, errorMessage = null, successMessage = null) }
    }

    fun updatePassword(password: String) {
        _state.update { it.copy(password = password, errorMessage = null, successMessage = null) }
    }

    fun configureWifi(ssid: String = _state.value.ssid, password: String = _state.value.password) {
        val trimmedSsid = ssid.trim()
        if (trimmedSsid.isEmpty()) {
            _state.update { it.copy(errorMessage = "SSID cannot be empty") }
            return
        }
        if (trimmedSsid.length > 32) {
            _state.update { it.copy(errorMessage = "SSID must be 32 characters or less") }
            return
        }
        if (password.length !in 8..63) {
            _state.update { it.copy(errorMessage = "Password must be between 8 and 63 characters long") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            var binding: NetworkUtils.NetworkBinding? = null
            try {
                // Request connection to 'Sri-ESP32-Setup' AP and bind process socket traffic
                binding = NetworkUtils.connectAndBindToEsp32Ap(getApplication())

                if (binding == null) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Could not connect to 'Sri-ESP32-Setup'. Please verify ESP32 is powered on or connect manually in Wi-Fi settings."
                        )
                    }
                    return@launch
                }

                DeviceClient.provisioningApi
                    .configureWifi(
                        WifiConfigRequest(trimmedSsid, password)
                    )

                _state.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Wi-Fi configured successfully!"
                    )
                }
            } catch (e: HttpException) {
                e.printStackTrace()
                val serverError = try {
                    e.response()?.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }
                val displayMsg = serverError?.takeIf { it.isNotBlank() } ?: "HTTP ${e.code()} Bad Request"
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = displayMsg
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Failed to configure Wi-Fi"
                    )
                }
            } finally {
                binding?.release()
            }
        }
    }
}
