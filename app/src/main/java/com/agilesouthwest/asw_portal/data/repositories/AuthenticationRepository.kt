package com.agilesouthwest.asw_portal.data.repositories

import com.agilesouthwest.asw_portal.data.network.HttpStatusException
import com.agilesouthwest.asw_portal.data.authentication.LoginRequest
import com.agilesouthwest.asw_portal.data.authentication.RefreshedTokens
import com.agilesouthwest.asw_portal.data.authentication.TokenStore
import com.agilesouthwest.asw_portal.data.authentication.Tokens
import com.agilesouthwest.asw_portal.data.network.postJson
import com.agilesouthwest.asw_portal.ui.viewmodels.LoginError
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

interface AuthenticationRepository {

    val isLoggedIn: Flow<Boolean>

    suspend fun login(username: String, password: String): LoginResult

    suspend fun refreshToken(refreshToken: String): RefreshedTokens?
}

class AuthenticationRepositoryImplementation(
    private val client: OkHttpClient,
    private val store: TokenStore,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuthenticationRepository {

    override val isLoggedIn: Flow<Boolean>
        get() = store.tokens.map { it != null }
            .distinctUntilChanged()
            .flowOn(dispatcher)


    override suspend fun login(username: String, password: String): LoginResult =
        withContext(dispatcher) {
            try {
                val response = client.postJson<LoginRequest, LoginResponse>(
                    "/auth/login",
                    LoginRequest(username, password)
                )
                store.saveTokens(Tokens(response.accessToken, response.idToken, response.refreshToken))
                LoginResult.Success(response)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                LoginResult.Failure(LoginError.Network)
            } catch (e: HttpStatusException) {
                LoginResult.Failure(
                    if (e.code == 401) LoginError.InvalidCredentials else LoginError.Unknown
                )
            }
        }

    override suspend fun refreshToken(refreshToken: String): RefreshedTokens? = withContext(dispatcher){
        try {
            client.postJson<RefreshRequest, RefreshedTokens>("/auth/refresh", RefreshRequest(refreshToken))
        }
        catch (_: HttpStatusException) {
            return@withContext null
        }
    }
}

sealed interface LoginResult {
    data class Success(val result: LoginResponse) : LoginResult
    data class Failure(val error: LoginError) : LoginResult
}

@Serializable
data class LoginResponse(val accessToken: String, val idToken: String, val refreshToken: String)