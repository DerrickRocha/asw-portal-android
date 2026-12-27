package com.agilesouthwest.asw_portal.data.repositories

import kotlinx.serialization.Serializable

@Serializable
data class RefreshRequest(val refreshToken: String) {
}