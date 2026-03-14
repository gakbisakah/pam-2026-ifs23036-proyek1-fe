package org.delcom.pam_p5_ifs23036.network.recipes.data

import kotlinx.serialization.Serializable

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
data class ResponseRecipeStats(
    val status: String,
    val data: RecipeStatsData
)

@Serializable
data class RecipeStatsData(
    val total: Long? = 0,
    val categoryStats: Map<String, Long> = emptyMap()
)
