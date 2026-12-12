package com.agilesouthwest.asw_portal.data

import com.agilesouthwest.asw_portal.data.network.BaseUrl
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

    val responseString = newCall(request).execute().use { response ->
        val text = response.body.string()
        if (!response.isSuccessful) throw HttpStatusException(response.code, text)
        text
    }
    return json.decodeFromString(responseString)
}

class HttpStatusException(val code: Int, val errorBody: String?) : Exception("HTTP $code")