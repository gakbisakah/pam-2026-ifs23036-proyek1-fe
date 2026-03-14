package org.delcom.pam_p5_ifs23036.network.recipes.service

import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23036.network.data.*
import retrofit2.Response

interface IRecipeRepository {
    suspend fun getRecipes(token: String, page: Int, limit: Int, search: String? = null, category: String? = null): Response<ResponseRecipes>
    suspend fun getRecipeById(token: String, id: String): Response<ResponseRecipe>
    suspend fun createRecipe(token: String, request: RequestRecipe): Response<ResponseRecipe>
    suspend fun updateRecipe(token: String, id: String, request: RequestRecipe): Response<ResponseMessage<String>>
    suspend fun deleteRecipe(token: String, id: String): Response<ResponseMessage<String>>
    suspend fun updateRecipeImage(token: String, id: String, image: MultipartBody.Part): Response<ResponseRecipe>
    suspend fun getRecipeStats(token: String, userId: String): Response<ResponseRecipeStats>
}
