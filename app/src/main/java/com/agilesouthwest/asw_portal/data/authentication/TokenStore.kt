package com.agilesouthwest.asw_portal.data.authentication

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.agilesouthwest.asw_portal.data.LoginResponse
import com.agilesouthwest.asw_portal.data.encryption.TokenCrypto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.GeneralSecurityException

class TokenStore(
    private val tokenCrypto: TokenCrypto,
    private val tokenDataStore: DataStore<Preferences>
) {
    private val accessKey = stringPreferencesKey("access")
    private val idKey = stringPreferencesKey("id")
    private val refreshKey = stringPreferencesKey("refresh")

    val tokens: Flow<LoginResponse?> = tokenDataStore.data
        .map {
            val accessToken = it[accessKey]
            val idToken = it[idKey]
            val refreshToken = it[refreshKey]
            if (accessToken == null || idToken == null || refreshToken == null) return@map null
            try {
                LoginResponse(accessToken, idToken, refreshToken)
            } catch (_: GeneralSecurityException) {
                null
            }
        }

    suspend fun saveTokens(response: LoginResponse){
        val access = tokenCrypto.encrypt(response.accessToken, "access")
        val id = tokenCrypto.encrypt(response.idToken, "id")
        val refresh = tokenCrypto.encrypt(response.refreshToken, "refresh")
        tokenDataStore.edit {
            it[accessKey] = access
            it[idKey] = id
            it[refreshKey] = refresh
        }
    }
}