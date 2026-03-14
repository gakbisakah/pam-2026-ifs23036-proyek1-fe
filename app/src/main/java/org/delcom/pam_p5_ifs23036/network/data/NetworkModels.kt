package org.delcom.pam_p5_ifs23036.network.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseMessage<T>(
    val status: String,
    val message: String,
    val data: T? = null
)

@Serializable
data class ResponseUserData(
    val id: String = "",
    val name: String? = "",
    val username: String? = "",
    val role: String? = "USER",
    val about: String? = "",
    val photoPath: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

// Auth Models
@Serializable
data class RequestAuthRegister(
    val name: String,
    val username: String,
    val password: String,
    val role: String = "USER"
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
data class RequestAuthLogout(
    val authToken: String
)

@Serializable
data class RequestAuthRefreshToken(
    val authToken: String,
    val refreshToken: String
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

@Serializable
data class ResponseAuthRegister(
    val userId: String
)

// Recipe Models
@Serializable
data class RequestRecipe(
    val title: String,
    val description: String? = null,
    val ingredients: String,
    val instructions: String,
    val category: String = "Lainnya",
    val userId: String
)

@Serializable
data class ResponseRecipes(
    val status: String,
    val data: List<ResponseRecipeData>
)

@Serializable
data class ResponseRecipe(
    val status: String,
    val data: ResponseRecipeData
)

@Serializable
data class ResponseRecipeData(
    val id: String = "",
    val userId: String = "",
    val title: String? = null,
    val description: String? = null,
    val ingredients: String? = null,
    val instructions: String? = null,
    val category: String? = "Lainnya",
    val imagePath: String? = null,
    val createdAt: String? = "",
    val updatedAt: String? = ""
)

@Serializable
data class RecipeStatsData(
    val total: Long? = 0,
    val categoryStats: Map<String, Long> = emptyMap()
)

@Serializable
data class ResponseRecipeStats(
    val status: String,
    val data: RecipeStatsData
)

// Todo Models (Legacy Support)
@Serializable
data class ResponseTodoData(
    val id: String = "",
    val userId: String = "",
    val title: String? = null,
    val description: String? = null,
    val isDone: Boolean = false,
    val urgency: String? = "Low",
    val coverPath: String? = null,
    val createdAt: String? = "",
    var updatedAt: String? = ""
)

@Serializable
data class ResponseTodos(
    val todos: List<ResponseTodoData>
)

@Serializable
data class ResponseTodo(
    val todo: ResponseTodoData
)

@Serializable
data class ResponseTodoAdd(
    val todoId: String
)

@Serializable
data class ResponseTodoStats(
    val total: Long? = 0,
    val completed: Long? = 0,
    val pending: Long? = 0
)

@Serializable
data class RequestTodo(
    val title: String,
    val description: String? = null,
    val isDone: Boolean = false,
    val urgency: String = "Low",
    val userId: String? = null
)
