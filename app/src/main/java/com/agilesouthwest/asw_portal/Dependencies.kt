package com.agilesouthwest.asw_portal

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.agilesouthwest.asw_portal.data.AuthenticationRepository
import com.agilesouthwest.asw_portal.data.AuthenticationRepositoryImplementation
import com.agilesouthwest.asw_portal.data.authentication.TokenStore
import com.agilesouthwest.asw_portal.data.encryption.TokenCrypto
import okhttp3.OkHttpClient.Builder

object Dependencies {

    private val Context.tokenDataStore by preferencesDataStore(name = "auth_tokens")

    private var store: TokenStore? = null

    private val aswClient = Builder()
        .addInterceptor { chain ->
            val original = chain.request()

            val requestWithHeaders = original.newBuilder()
                .header("Accept", "application/json")
                .header("X-Tenant-Id", "2")
                .build()

            chain.proceed(requestWithHeaders)
        }
        .build()

    val authenticationRepository: AuthenticationRepository by lazy {
        AuthenticationRepositoryImplementation(aswClient, store!!)
    }
    fun init(context: Context) {
        val tokenCrypto = TokenCrypto(context)
        store = TokenStore(tokenCrypto, context.tokenDataStore)
    }



}
