package com.agilesouthwest.asw_portal.data.repositories

import kotlinx.serialization.Serializable

@Serializable
data class AddNewTenantRequest(
    val name: String,
    val subdomain: String,
    val customDomain: String,
    val notificationEmail: String
) {
}