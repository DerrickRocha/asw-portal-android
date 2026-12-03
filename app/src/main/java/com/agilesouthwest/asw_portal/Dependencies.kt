package com.agilesouthwest.asw_portal

import com.agilesouthwest.asw_portal.data.AuthenticationRepository
import com.agilesouthwest.asw_portal.data.AuthenticationRepositoryImplementation
import okhttp3.OkHttpClient
import okhttp3.OkHttpClient.Builder
import okhttp3.Request

object Dependencies {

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

    val authenticationRepository: AuthenticationRepository = AuthenticationRepositoryImplementation(aswClient)

}
