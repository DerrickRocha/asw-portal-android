package com.agilesouthwest.asw_portal.data.repositories

import com.agilesouthwest.asw_portal.data.AppPreferencesStore
import com.agilesouthwest.asw_portal.data.models.Tenant
import com.agilesouthwest.asw_portal.data.network.getJson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import kotlin.time.Duration.Companion.seconds

interface TenantsRepository {
    suspend fun getTenants(): List<Tenant>

    suspend fun saveTenantId(tenantId: Int)
    suspend fun addNewTenant(
        companyName: String,
        subdomain: String,
        customDomain: String,
        notificationEmail: String
    ): AddNewTenantResult
}

class TenantsRepositoryImplementation(
    private val client: OkHttpClient,
    private val appPreferencesStore: AppPreferencesStore,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : TenantsRepository {

    override suspend fun getTenants(): List<Tenant> = withContext(dispatcher) {
        try {
            client.getJson<List<Tenant>>("/tenants/all")
        } catch (_: Exception) {
            throw GetTenantsException("Error Loading Tenants")
        }
    }

    override suspend fun saveTenantId(tenantId: Int) = withContext(dispatcher) {
        appPreferencesStore.saveTenantId(tenantId)
    }

    override suspend fun addNewTenant(
        companyName: String,
        subdomain: String,
        customDomain: String,
        notificationEmail: String
    ): AddNewTenantResult = withContext(dispatcher) {
        delay(2.seconds)
        AddNewTenantResult.Success
    }
}

sealed interface AddNewTenantResult {
    data object Success: AddNewTenantResult
    data class Error(val message: String): AddNewTenantResult
}
data class GetTenantsException(val errorString: String): Exception()