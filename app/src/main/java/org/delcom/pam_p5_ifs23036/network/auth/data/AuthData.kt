package org.delcom.pam_p5_ifs23036.network.auth.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseUserData(
    val id: String,
    val name: String,
    val username: String,
    val role: String,
    val about: String? = null,
    val photoPath: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class RequestAuthRegister(
    val name: String,
    val username: String,
    val password: String
)

@Serializable
data class RequestAuthLogin(
    val username: String,
    val password: String
)

@Serializable
data class ResponseAuthLogin(
    val authToken: String,
    val refreshToken: String,
    val user: ResponseUserData? = null
)

@Serializable
data class RequestUserChange(
    val name: String,
    val username: String,
    val about: String?
)

@Serializable
data class RequestUserChangePassword(
    val old: String,
    val new: String
)
