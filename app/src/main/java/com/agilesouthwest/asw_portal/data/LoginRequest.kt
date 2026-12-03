package com.agilesouthwest.asw_portal.data

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String) {
}