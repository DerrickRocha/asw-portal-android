package com.agilesouthwest.asw_portal

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.agilesouthwest.asw_portal.data.AppPreferencesStore
import com.agilesouthwest.asw_portal.data.authentication.Session
import com.agilesouthwest.asw_portal.data.repositories.AuthenticationRepository
import com.agilesouthwest.asw_portal.data.repositories.AuthenticationRepositoryImplementation
import com.agilesouthwest.asw_portal.data.authentication.TokenStore
import com.agilesouthwest.asw_portal.data.encryption.TokenCrypto
import com.agilesouthwest.asw_portal.data.network.TokenAuthenticator
import com.agilesouthwest.asw_portal.data.repositories.TenantsRepository
import com.agilesouthwest.asw_portal.data.repositories.TenantsRepositoryImplementation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.OkHttpClient.Builder
import okhttp3.Response

object Dependencies {

    private val Context.tokenDataStore by preferencesDataStore(name = "auth_tokens")
    private val Context.appPreferencesStore by preferencesDataStore(name = "app_preferences")

    lateinit var authenticationRepository: AuthenticationRepository
    lateinit var tenantsRepository: TenantsRepository

    fun init(context: Context) {

        val tokenCrypto = TokenCrypto(context)
        val store = TokenStore(tokenCrypto, context.tokenDataStore, CoroutineScope(SupervisorJob() + Dispatchers.IO))
        val appPreferencesStore = AppPreferencesStore(context.appPreferencesStore, CoroutineScope(SupervisorJob() + Dispatchers.IO))

        val aswClientPlain: OkHttpClient = Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val requestWithHeaders = original.newBuilder()
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(requestWithHeaders)
            }

            .build()

        authenticationRepository = AuthenticationRepositoryImplementation(aswClientPlain, store)

        val aswClientAuth = aswClientPlain.newBuilder()
            .addInterceptor(AuthInterceptor(store, appPreferencesStore))
            .authenticator(TokenAuthenticator(authenticationRepository, store))
            .build()

        tenantsRepository = TenantsRepositoryImplementation(aswClientAuth, appPreferencesStore)
    }

    class AuthInterceptor(
        private val tokenStore: TokenStore,
        private val appPreferencesStore: AppPreferencesStore
    ): Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()

            // 1. Only talk to our own API, and only over HTTPS
            if (!request.url.isHttps) {
                return chain.proceed(request)
            }

            // 2. Respect a header the caller already set
            if (request.header("Authorization") != null) {
                return chain.proceed(request)
            }

            val token = tokenStore.cachedIdToken()
                ?: (runBlocking { tokenStore.awaitLoaded() } as? Session.LoggedIn)
                    ?.tokens?.accessToken

            // No session: send the request as-is (the server will answer 401)
            if (token == null) return chain.proceed(request)

            val tenantId = appPreferencesStore.tenantId

            val requestBuilder = request.newBuilder()

            return chain.proceed(
                requestBuilder
                    .header("Authorization", "Bearer $token")
                    .header("X-Tenant-Id", "$tenantId")
                    .build()
            )

        }

    }

}
