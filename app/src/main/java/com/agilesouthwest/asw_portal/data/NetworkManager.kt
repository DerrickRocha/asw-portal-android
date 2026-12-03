package com.agilesouthwest.asw_portal.data

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

val jsonMediaType = "application/json; charset=utf-8".toMediaType()

public suspend inline fun <reified Req, reified Res> OkHttpClient.postJson(url: String, body: Req): Res {
    /*val requestBody = json.encodeToString(body).toRequestBody(jsonMediaType)
    val request = Request.Builder()
        .url(url)
        .post(requestBody)
        .build()
    return newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
            throw IOException("HTTP ${response.code}: ${response.message}")
        }
        val responseString = response.body.string()
        json.decodeFromString(responseString)
    }*/

    val requestBody = json.encodeToString(body).toRequestBody(jsonMediaType)
    val request = Request.Builder().url(url).post(requestBody).build()

    val responseString = newCall(request).execute().use { response ->
        val text = response.body.string()
        if (!response.isSuccessful) throw HttpStatusException(response.code, text)
        text
    }
    return json.decodeFromString(responseString)
}

class HttpStatusException(val code: Int, val errorBody: String?) :
    Exception("HTTP $code")