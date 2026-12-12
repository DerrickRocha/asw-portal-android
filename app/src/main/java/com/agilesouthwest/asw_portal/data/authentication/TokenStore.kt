package com.agilesouthwest.asw_portal.data.authentication

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.agilesouthwest.asw_portal.data.LoginResponse
import com.agilesouthwest.asw_portal.data.encryption.TokenCrypto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.security.GeneralSecurityException
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class TokenStore(
    private val tokenCrypto: TokenCrypto,
    private val tokenDataStore: DataStore<Preferences>,
    private val scope: CoroutineScope
) {
    private val accessKey = stringPreferencesKey("access")
    private val idKey = stringPreferencesKey("id")
    private val refreshKey = stringPreferencesKey("refresh")

    private val _session = MutableStateFlow<Session>(Session.Loading)
    val session: StateFlow<Session> = _session.asStateFlow()
    private val mutex = Mutex()

    fun cachedIdToken(): String? =
        (_session.value as? Session.LoggedIn)?.tokens?.idToken

    suspend fun refreshToken(): String? =
        (awaitLoaded() as? Session.LoggedIn)?.tokens?.refreshToken

    suspend fun awaitLoaded(): Session = _session.first { it !is Session.Loading }

    val tokens: Flow<Tokens?> = tokenDataStore.data
        .map {
            val encryptedAccessToken = it[accessKey]
            val encryptedIdToken = it[idKey]
            val encryptedRefreshToken = it[refreshKey]
            if (encryptedAccessToken == null || encryptedIdToken == null || encryptedRefreshToken == null) return@map null
            try {
                val accessToken = tokenCrypto.decrypt(encryptedAccessToken, "access")
                val idToken = tokenCrypto.decrypt(encryptedIdToken, "id")
                val refreshToken = tokenCrypto.decrypt(encryptedRefreshToken, "refresh")
                Tokens(accessToken, idToken, refreshToken)
            } catch (_: GeneralSecurityException) {
                null
            }
        }

    init {
        scope.launch {
            mutex.withLock { _session.value = readFromDisk() }
        }
    }

    private suspend fun readFromDisk(): Session {
        val prefs = try {
            tokenDataStore.data.first()
        } catch (e: IOException) {
            return Session.LoggedOut
        }
        val access = prefs[accessKey]
        val refresh = prefs[refreshKey]
        val idToken = prefs[idKey]
        if (access == null || refresh == null || idToken == null) return Session.LoggedOut
        return try {
            Session.LoggedIn(
                Tokens(tokenCrypto.decrypt(access, "access"), tokenCrypto.decrypt(idToken, "id"), tokenCrypto.decrypt(refresh, "refresh"))
            )
        } catch (e: GeneralSecurityException) {
            tokenDataStore.edit { it.clear() }            // key invalidated or data corrupt
            Session.LoggedOut
        }
    }

    suspend fun saveTokens(tokens: Tokens){
        val access = tokenCrypto.encrypt(tokens.accessToken, "access")
        val id = tokenCrypto.encrypt(tokens.idToken, "id")
        val refresh = tokenCrypto.encrypt(tokens.refreshToken, "refresh")
        tokenDataStore.edit {
            it[accessKey] = access
            it[idKey] = id
            it[refreshKey] = refresh
        }
        _session.value = Session.LoggedIn(tokens)    // only after the write succeeded
    }

    suspend fun clearTokens() {
        tokenDataStore.edit {
            it.clear()
        }
    }

    suspend fun saveRefreshedTokens(refreshed: Tokens) {
        val access = tokenCrypto.encrypt(refreshed.accessToken, "access")
        val id = tokenCrypto.encrypt(refreshed.idToken, "id")
        tokenDataStore.edit {
            it[accessKey] = access
            it[idKey] = id
        }
    }
}

sealed interface Session {
    data object Loading : Session
    data object LoggedOut : Session
    data class LoggedIn(val tokens: Tokens) : Session
}

data class Tokens(val accessToken: String, val idToken: String, val refreshToken: String)