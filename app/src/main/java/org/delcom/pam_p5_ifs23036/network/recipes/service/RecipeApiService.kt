package org.delcom.pam_p5_ifs23036.network.recipes.service

import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23036.network.data.*
import retrofit2.Response
import retrofit2.http.*

interface RecipeApiService {
    @GET("recipes")
    suspend fun getRecipes(
        @Header("Authorization") token: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("search") search: String? = null,
        @Query("category") category: String? = null
    ): Response<ResponseRecipes>

    @GET("recipes/{id}")
    suspend fun getRecipeById(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<ResponseRecipe>

    @POST("recipes")
    suspend fun createRecipe(
        @Header("Authorization") token: String,
        @Body request: RequestRecipe
    ): Response<ResponseRecipe>

    @PUT("recipes/{id}")
    suspend fun updateRecipe(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body request: RequestRecipe
    ): Response<ResponseMessage<String>>

    @DELETE("recipes/{id}")
    suspend fun deleteRecipe(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): Response<ResponseMessage<String>>

    @Multipart
    @PUT("recipes/{id}/image")
    suspend fun updateRecipeImage(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Part image: MultipartBody.Part
    ): Response<ResponseRecipe>

    @GET("recipes/stats/{userId}")
    suspend fun getRecipeStats(
        @Header("Authorization") token: String,
        @Path("userId") userId: String
    ): Response<ResponseRecipeStats>
}
