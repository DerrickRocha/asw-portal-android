package com.agilesouthwest.asw_portal.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agilesouthwest.asw_portal.data.models.Tenant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TenantsScreenViewModel(): ViewModel() {

    private val _tenantsState = MutableStateFlow(TenantsState())
    val tenantsState: StateFlow<TenantsState> = _tenantsState.asStateFlow()

    init {
        loadTenants()
    }

    private fun loadTenants() {
        viewModelScope.launch {
            _tenantsState.update { it.copy(loading = true) }
            val tenants = mutableListOf<Tenant>()
            repeat(5) {
                tenants.add(Tenant(1, "Smiling Moon Farm $it"))
            }
            _tenantsState.update { it.copy(tenantsList = tenants) }
        }
    }

    data class TenantsState(val loading: Boolean = false, val tenantsList: List<Tenant> = emptyList(), val error: TenantScreenError? = null)
}

interface TenantScreenError {

    data class LoadTenantsError(val errorMessage: String)
}
