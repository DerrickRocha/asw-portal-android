package com.agilesouthwest.asw_portal.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agilesouthwest.asw_portal.Dependencies
import com.agilesouthwest.asw_portal.data.models.Tenant
import com.agilesouthwest.asw_portal.data.repositories.GetTenantsException
import com.agilesouthwest.asw_portal.data.repositories.TenantsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TenantsScreenViewModel(
    private val repository: TenantsRepository = Dependencies.tenantsRepository
): ViewModel() {

    private val _tenantsState = MutableStateFlow<TenantsScreenState>(TenantsScreenState.Tenants(emptyList()))
    val tenantsState: StateFlow<TenantsScreenState> = _tenantsState.asStateFlow()

    init {
        loadTenants()
    }

    private fun loadTenants() {
        viewModelScope.launch {
            _tenantsState.update { TenantsScreenState.Loading }
            try {
                val tenants = repository.getTenants()
                _tenantsState.update { TenantsScreenState.Tenants(tenants) }
            } catch (exception: GetTenantsException) {
                _tenantsState.update { TenantsScreenState.Error(exception.message?: "Error loading Tenants. Please try again.") }
            }
        }
    }

    fun retry() {
        loadTenants()
    }

}

sealed interface TenantsScreenState {
    data object Loading: TenantsScreenState
    data class Tenants(val tenants: List<Tenant>): TenantsScreenState
    data class Error(val message: String): TenantsScreenState
}
