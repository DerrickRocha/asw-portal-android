package com.agilesouthwest.asw_portal

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.agilesouthwest.asw_portal.data.AuthenticationRepository
import com.agilesouthwest.asw_portal.data.AuthenticationRepositoryImplementation
import com.agilesouthwest.asw_portal.data.authentication.TokenStore
import com.agilesouthwest.asw_portal.data.encryption.TokenCrypto
import com.agilesouthwest.asw_portal.data.network.BaseUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.OkHttpClient.Builder
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

object Dependencies {

    private val Context.tokenDataStore by preferencesDataStore(name = "auth_tokens")

    private var store: TokenStore? = null

    private val aswClient: OkHttpClient = Builder()
        .addInterceptor { chain ->
            val original = chain.request()
            val requestWithHeaders = original.newBuilder()
                .header("Accept", "application/json")
                .header("X-Tenant-Id", "2")
                .build()
            chain.proceed(requestWithHeaders)
        }
        .authenticator { _, response ->
            authenticate(response)
        }
        .build()

    val authenticationRepository: AuthenticationRepository by lazy {
        AuthenticationRepositoryImplementation(aswClient, store!!)
    }
    fun init(context: Context) {
        val tokenCrypto = TokenCrypto(context)
        store = TokenStore(tokenCrypto, context.tokenDataStore, CoroutineScope(SupervisorJob() + Dispatchers.IO))
    }

    private val lock = Any()

    fun authenticate(response: Response): Request? {
        val request = response.request

        // 1. Only handle our own API
        if (request.url.host != BaseUrl) return null

        // 2. No token was sent, so there is nothing to refresh (e.g. a bad-password 401)
        val sentToken = request.header("Authorization")
            ?.removePrefix("Bearer ")
            ?: return null

        // 3. Give up if we've already retried this request
        if (responseCount(response) >= 2) return null

        // 4. One refresh at a time
        synchronized(lock) {
            // 5. Someone else may have refreshed while we waited for the lock
            val current = store?.cachedIdToken()
            if (current != null && current != sentToken) {
                return request.withToken(current)
            }

            // 6. We need a refresh token
            val refreshToken = runBlocking { store?.refreshToken() } ?: return null

            // 7. Try to refresh
            val refreshed = try {
                runBlocking { authenticationRepository.refreshToken(refreshToken) }
            } catch (e: IOException) {
                return null            // offline or timeout: fail this request, keep the session
            }

            // 8. Refresh token rejected: the session is over
            /*if (refreshed == null) {
                runBlocking { store?.clearTokens() }   // isLoggedIn flips, app returns to login
                return null
            }*/

            // 9. Save and retry with the new token
            runBlocking { store?.saveRefreshedTokens(refreshed) }
            return request.withToken(refreshed.idToken)
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

}
