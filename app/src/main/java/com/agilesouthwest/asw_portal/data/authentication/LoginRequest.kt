package com.agilesouthwest.asw_portal.data.authentication

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String) {
}