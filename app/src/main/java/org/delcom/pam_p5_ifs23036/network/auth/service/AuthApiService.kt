package org.delcom.pam_p5_ifs23036.network.auth.service

import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23036.network.data.*
import retrofit2.http.*

interface AuthApiService {
    @POST("auth/register")
    suspend fun postRegister(@Body request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>

    @POST("auth/login")
    suspend fun postLogin(@Body request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>

    @POST("auth/logout")
    suspend fun postLogout(@Body request: RequestAuthLogout): ResponseMessage<String?>

    @POST("auth/refresh-token")
    suspend fun postRefreshToken(@Body request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    @GET("profile/{userId}")
    suspend fun getUserMe(
        @Header("Authorization") authToken: String,
        @Path("userId") userId: String
    ): ResponseMessage<ResponseUserData?>

    @PUT("profile/{userId}")
    suspend fun putUserMe(
        @Header("Authorization") authToken: String,
        @Path("userId") userId: String,
        @Body request: RequestUserChange,
    ): ResponseMessage<String?>

    @PATCH("profile/{userId}/password")
    suspend fun putUserMePassword(
        @Header("Authorization") authToken: String,
        @Path("userId") userId: String,
        @Body request: Map<String, String>,
    ): ResponseMessage<String?>

    @Multipart
    @PUT("profile/{userId}/photo")
    suspend fun putUserMePhoto(
        @Header("Authorization") authToken: String,
        @Path("userId") userId: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<String?>
}
