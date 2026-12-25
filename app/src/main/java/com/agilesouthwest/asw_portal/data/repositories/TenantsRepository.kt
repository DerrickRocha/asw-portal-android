package com.agilesouthwest.asw_portal.data.repositories

import com.agilesouthwest.asw_portal.data.models.Tenant
import com.agilesouthwest.asw_portal.data.network.getJson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient

interface TenantsRepository {
    suspend fun getTenants(): List<Tenant>
}


class TenantsRepositoryImplementation(
    private val client: OkHttpClient,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : TenantsRepository {

    override suspend fun getTenants(): List<Tenant> = withContext(dispatcher) {
        try {
            val tenants = client.getJson<List<Tenant>>("/tenants/all")
            tenants
        } catch (exception: Exception) {
            throw exception
        }

    }

}