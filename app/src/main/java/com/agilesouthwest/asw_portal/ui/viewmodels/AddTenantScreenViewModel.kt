package com.agilesouthwest.asw_portal.ui.viewmodels

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class AddTenantScreenViewModel(

): ViewModel() {

    val nameState = TextFieldState()
    val subdomainState = TextFieldState()
    val customDomainState = TextFieldState()
    val notificationEmailState = TextFieldState()

    private val _events = MutableSharedFlow<Boolean>()
    val events = _events.asSharedFlow()

    private val _addTenantScreenState = MutableStateFlow(AddTenantScreenState())
    val addTenantScreenState: StateFlow<AddTenantScreenState> = _addTenantScreenState.asStateFlow()

    fun onAddTenantClicked() {
        if (addTenantScreenState.value.isLoading) return
        viewModelScope.launch {
            _addTenantScreenState.update { it.copy(isLoading = true) }
            delay(2.seconds)
            _addTenantScreenState.update { it.copy(isLoading = false) }
            _events.emit(true)
        }
    }
}

data class AddTenantScreenState(val isLoading: Boolean = false, val error: String? = null)