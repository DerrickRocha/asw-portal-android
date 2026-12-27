package com.agilesouthwest.asw_portal.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agilesouthwest.asw_portal.Dependencies
import com.agilesouthwest.asw_portal.data.models.Tenant
import com.agilesouthwest.asw_portal.data.repositories.TenantsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TenantsScreenViewModel(
    private val repository: TenantsRepository = Dependencies.tenantsRepository
): ViewModel() {

    private val _tenantsState = MutableStateFlow(TenantsState())
    val tenantsState: StateFlow<TenantsState> = _tenantsState.asStateFlow()

    init {
        loadTenants()
    }

    private fun loadTenants() {
        viewModelScope.launch {
            _tenantsState.update { it.copy(loading = true) }
            val tenants = repository.getTenants()
            _tenantsState.update { it.copy(tenantsList = tenants) }
        }
    }

    fun onTenantClicked(tenant: Tenant) {

    }

}

data class TenantsState(val loading: Boolean = false, val tenantsList: List<Tenant> = emptyList(), val error: TenantScreenError? = null)


interface TenantScreenError {

    data class LoadTenantsError(val errorMessage: String)
}
