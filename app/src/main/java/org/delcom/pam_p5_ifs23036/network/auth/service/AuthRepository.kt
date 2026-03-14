package org.delcom.pam_p5_ifs23036.network.auth.service

import android.util.Base64
import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23036.helper.SuspendHelper
import org.delcom.pam_p5_ifs23036.network.data.*
import org.json.JSONObject

class AuthRepository(
    private val apiService: AuthApiService
) : IAuthRepository {

    override fun getUserIdFromToken(authToken: String): String {
        return try {
            if (authToken.startsWith("mock-token-")) {
                return authToken.substringAfter("mock-token-")
            }

            val parts = authToken.split(".")
            if (parts.size == 3) {
                val payload = String(Base64.decode(parts[1], Base64.URL_SAFE))
                val json = JSONObject(payload)
                if (json.has("id")) {
                    json.getString("id")
                } else if (json.has("userId")) {
                    json.getString("userId")
                } else {
                    ""
                }
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    override suspend fun postRegister(request: RequestAuthRegister) = SuspendHelper.safeApiCall { apiService.postRegister(request) }
    override suspend fun postLogin(request: RequestAuthLogin) = SuspendHelper.safeApiCall { apiService.postLogin(request) }
    override suspend fun postLogout(request: RequestAuthLogout) = SuspendHelper.safeApiCall { apiService.postLogout(request) }
    override suspend fun postRefreshToken(request: RequestAuthRefreshToken) = SuspendHelper.safeApiCall { apiService.postRefreshToken(request) }

    override suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUserData?> {
        val userId = getUserIdFromToken(authToken)
        return SuspendHelper.safeApiCall { apiService.getUserMe("Bearer $authToken", userId) }
    }

    override suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?> {
        val userId = getUserIdFromToken(authToken)
        return SuspendHelper.safeApiCall { apiService.putUserMe("Bearer $authToken", userId, request) }
    }

    override suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?> {
        val userId = getUserIdFromToken(authToken)
        val body = mapOf("password" to request.new)
        return SuspendHelper.safeApiCall { apiService.putUserMePassword("Bearer $authToken", userId, body) }
    }

    override suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?> {
        val userId = getUserIdFromToken(authToken)
        return SuspendHelper.safeApiCall { apiService.putUserMePhoto("Bearer $authToken", userId, file) }
    }
}
