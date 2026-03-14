package org.delcom.pam_p5_ifs23036.network.recipes.service

import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23036.network.data.*
import retrofit2.Response

class RecipeRepository(private val apiService: RecipeApiService) : IRecipeRepository {
    override suspend fun getRecipes(token: String, page: Int, limit: Int, search: String?, category: String?): Response<ResponseRecipes> {
        return apiService.getRecipes("Bearer $token", page, limit, search, category)
    }

    override suspend fun getRecipeById(token: String, id: String): Response<ResponseRecipe> {
        return apiService.getRecipeById("Bearer $token", id)
    }

    override suspend fun createRecipe(token: String, request: RequestRecipe): Response<ResponseRecipe> {
        return apiService.createRecipe("Bearer $token", request)
    }

    override suspend fun updateRecipe(token: String, id: String, request: RequestRecipe): Response<ResponseMessage<String>> {
        return apiService.updateRecipe("Bearer $token", id, request)
    }

    override suspend fun deleteRecipe(token: String, id: String): Response<ResponseMessage<String>> {
        return apiService.deleteRecipe("Bearer $token", id)
    }

    override suspend fun updateRecipeImage(token: String, id: String, image: MultipartBody.Part): Response<ResponseRecipe> {
        return apiService.updateRecipeImage("Bearer $token", id, image)
    }

    override suspend fun getRecipeStats(token: String, userId: String): Response<ResponseRecipeStats> {
        return apiService.getRecipeStats("Bearer $token", userId)
    }
}
