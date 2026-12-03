package com.agilesouthwest.asw_portal.data

import com.agilesouthwest.asw_portal.data.postJson
import com.agilesouthwest.asw_portal.ui.viewmodels.LoginError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody


interface AuthenticationRepository {
    suspend fun isLoggedIn(): Boolean
    suspend fun login(username: String, password: String): LoginResult
}

class AuthenticationRepositoryImplementation(
    private val client: OkHttpClient,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : AuthenticationRepository {
    val JSON = "application/json".toMediaType()

    override suspend fun isLoggedIn(): Boolean = withContext(Dispatchers.IO) {
        false
    }

    override suspend fun login(username: String, password: String): LoginResult =
        withContext(dispatcher) {
            try {
                val response = client.postJson< LoginRequest, LoginResponse>("https://api-development.agilesouthwest.com/auth/login",
                    LoginRequest(username, password))
                LoginResult.Success(response)
            } catch (exception: Exception) {
                LoginResult.Failure(LoginError.Network)
            }
            LoginResult.Failure(LoginError.Unknown)
        }
}

sealed interface LoginResult {
    data class Success(val result: LoginResponse) : LoginResult
    data class Failure(val error: LoginError) : LoginResult
}

data class LoginResponse(val accessToken: String, val authToken: String, val refreshToken: String)


