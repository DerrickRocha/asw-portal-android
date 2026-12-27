package com.agilesouthwest.asw_portal.data.repositories

import kotlinx.serialization.Serializable

@Serializable
data class RefreshResponse(val authToken: String, val refreshToken: String) {
}