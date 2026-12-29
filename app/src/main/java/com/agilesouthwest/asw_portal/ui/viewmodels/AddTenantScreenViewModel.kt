package com.agilesouthwest.asw_portal.ui.viewmodels

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agilesouthwest.asw_portal.Dependencies
import com.agilesouthwest.asw_portal.data.repositories.AddNewTenantResult
import com.agilesouthwest.asw_portal.data.repositories.TenantsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds

class AddTenantScreenViewModel(
    private val repository: TenantsRepository = Dependencies.tenantsRepository
) : ViewModel() {

    val nameState = TextFieldState()
    val subdomainState = TextFieldState()
    val customDomainState = TextFieldState()
    val notificationEmailState = TextFieldState()

    private val _events = Channel<Unit>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _addTenantScreenState = MutableStateFlow(AddTenantScreenState())
    val addTenantScreenState: StateFlow<AddTenantScreenState> = _addTenantScreenState.asStateFlow()

    fun onAddTenantClicked() {
        if (addTenantScreenState.value.isLoading) return

        val companyName = nameState.text.toString()
        val subdomain = subdomainState.text.toString()
        val customDomain = customDomainState.text.toString()
        val notificationEmail = notificationEmailState.text.toString()

        _addTenantScreenState.value = AddTenantScreenState(isLoading = true)

        viewModelScope.launch {
            try {
                val result =
                    repository.addNewTenant(companyName, subdomain, customDomain, notificationEmail)

                when (result) {
                    AddNewTenantResult.Success -> {
                        _events.send(Unit)
                    }

                    is AddNewTenantResult.Error -> {
                        _addTenantScreenState.update { it.copy(error = result.message) }
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _addTenantScreenState.update { it.copy(error = "Error adding company. Please try again.") }
            } finally {
                _addTenantScreenState.update { it.copy(isLoading = false) }
            }
        }
    }
}

data class AddTenantScreenState(val isLoading: Boolean = false, val error: String? = null)