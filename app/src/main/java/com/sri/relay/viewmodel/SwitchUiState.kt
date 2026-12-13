package com.sri.relay.viewmodel

data class SwitchUiState(
    val isOn: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
)