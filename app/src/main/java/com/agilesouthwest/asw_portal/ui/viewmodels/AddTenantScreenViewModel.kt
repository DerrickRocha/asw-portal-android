package com.agilesouthwest.asw_portal.ui.viewmodels

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agilesouthwest.asw_portal.Dependencies
import com.agilesouthwest.asw_portal.data.repositories.AddNewTenantResult
import com.agilesouthwest.asw_portal.data.repositories.TenantsRepository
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
    private val repository: TenantsRepository = Dependencies.tenantsRepository
) : ViewModel() {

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
        _addTenantScreenState.update { it.copy(error = null) }

        viewModelScope.launch {
            _addTenantScreenState.update { it.copy(isLoading = true) }
            val companyName = nameState.text.toString()
            val subdomain = subdomainState.text.toString()
            val customDomain = customDomainState.text.toString()
            val notificationEmail = notificationEmailState.text.toString()

            val result = repository.addNewTenant(companyName, subdomain, customDomain, notificationEmail)

            _addTenantScreenState.update { it.copy(isLoading = false) }

            when(result) {
                AddNewTenantResult.Success -> {
                    _events.emit(true)
                }

                is AddNewTenantResult.Error -> {
                    _addTenantScreenState.update { it.copy(error = result.message) }
                }
            }

        }
    }
}

data class AddTenantScreenState(val isLoading: Boolean = false, val error: String? = null)