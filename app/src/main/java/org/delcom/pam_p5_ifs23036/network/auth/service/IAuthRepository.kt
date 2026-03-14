package org.delcom.pam_p5_ifs23036.network.auth.service

import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23036.network.data.*

interface IAuthRepository {
    fun getUserIdFromToken(authToken: String): String

    suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?>
    suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUserData?>
    suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?>
    suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?>
    suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?>
}
