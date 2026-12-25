package com.agilesouthwest.asw_portal

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.agilesouthwest.asw_portal.data.repositories.AuthenticationRepository
import com.agilesouthwest.asw_portal.data.repositories.AuthenticationRepositoryImplementation
import com.agilesouthwest.asw_portal.data.authentication.TokenStore
import com.agilesouthwest.asw_portal.data.encryption.TokenCrypto
import com.agilesouthwest.asw_portal.data.repositories.TenantsRepository
import com.agilesouthwest.asw_portal.data.repositories.TenantsRepositoryImplementation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import okhttp3.OkHttpClient.Builder

object Dependencies {

    private val Context.tokenDataStore by preferencesDataStore(name = "auth_tokens")

    private val aswClient: OkHttpClient = Builder()
        .addInterceptor { chain ->
            val original = chain.request()
            val requestWithHeaders = original.newBuilder()
                .header("Accept", "application/json")
                .header("X-Tenant-Id", "2")
                .build()
            chain.proceed(requestWithHeaders)
        }
        .build()

    lateinit var authenticationRepository: AuthenticationRepository
    lateinit var tenantsRepository: TenantsRepository

    fun init(context: Context) {
        val tokenCrypto = TokenCrypto(context)
        val store = TokenStore(tokenCrypto, context.tokenDataStore, CoroutineScope(SupervisorJob() + Dispatchers.IO))
        authenticationRepository = AuthenticationRepositoryImplementation(aswClient, store)
        tenantsRepository = TenantsRepositoryImplementation(aswClient)
    }

}
