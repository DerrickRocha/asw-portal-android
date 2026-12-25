package com.agilesouthwest.asw_portal.data.network

import com.agilesouthwest.asw_portal.data.repositories.AuthenticationRepository
import com.agilesouthwest.asw_portal.data.authentication.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class TokenAuthenticator(
    private val repository: AuthenticationRepository,
    private val tokenStore: TokenStore,
): Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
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
            val current = tokenStore.cachedIdToken()
            if (current != null && current != sentToken) {
                return request.withToken(current)
            }

            // 6. We need a refresh token
            val refreshToken = runBlocking { tokenStore.refreshToken() } ?: return null

            // 7. Try to refresh
            val refreshed = try {
                runBlocking { repository.refreshToken(refreshToken) }
            } catch (e: IOException) {
                return null            // offline or timeout: fail this request, keep the session
            }

            // 8. Refresh token rejected: the session is over
            /*if (refreshed == null) {
                runBlocking { tokenStore.clearTokens() }   // isLoggedIn flips, app returns to login
                return null
            }*/

            // 9. Save and retry with the new token
            runBlocking { tokenStore.saveRefreshedTokens(refreshed) }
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