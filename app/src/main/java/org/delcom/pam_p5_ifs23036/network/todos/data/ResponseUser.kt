package org.delcom.pam_p5_ifs23036.network.todos.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseUser (
    val status: String,
    val message: String? = null,
    val data: ResponseUserData? = null
)

@Serializable
data class ResponseUserData(
    val id: String,
    val name: String,
    val username: String,
    val about: String? = null,
    val photoPath: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
