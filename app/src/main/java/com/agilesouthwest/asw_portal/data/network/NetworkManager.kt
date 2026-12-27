package com.agilesouthwest.asw_portal.data.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

val jsonMediaType = "application/json; charset=utf-8".toMediaType()

inline fun <reified Req, reified Res> OkHttpClient.postJson(url: String, body: Req): Res {

    val requestBody = json.encodeToString(body).toRequestBody(jsonMediaType)
    val request = Request.Builder().url(BaseUrl + url).post(requestBody).build()

    return json.decodeFromString(responseString(request))
}

inline fun <reified Res> OkHttpClient.getJson(url: String): Res {
    val request = Request.Builder().url(BaseUrl + url).get().build()
    return json.decodeFromString(responseString(request))
}

fun OkHttpClient.responseString(request: Request): String = newCall(request).execute().use { response ->
    if (!response.isSuccessful) throw HttpStatusException(response.code, response.message)
    val text = response.body.string()
    text
}

class HttpStatusException(val code: Int, val errorBody: String?) : Exception("HTTP $code")