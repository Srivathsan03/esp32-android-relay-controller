package com.sri.relay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sri.relay.data.DeviceClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SwitchViewModel : ViewModel() {
    private val api = DeviceClient.api
    private val _state = MutableStateFlow(SwitchUiState())
    val state: StateFlow<SwitchUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() = run { api.getStatus() }

    fun set(on: Boolean) = run { api.updateState(if (on) "on" else "off") }

    private fun run(call: suspend () -> String) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            try {
                val result = call().trim()
                _state.update { it.copy(isOn = result == "on", loading = false) }
            } catch (e: Exception) {
                e.printStackTrace()
                _state.update { it.copy(loading = false, error = "Device unreachable") }
            }
        }
    }
}