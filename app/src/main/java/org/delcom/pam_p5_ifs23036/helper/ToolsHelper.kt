package org.delcom.pam_p5_ifs23036.helper

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.delcom.pam_p5_ifs23036.BuildConfig
import java.io.File

object ToolsHelper {
    fun getRecipeImage(recipeId: String, t: String? = "0"): String{
        val timestamp = if (t.isNullOrBlank()) "0" else t
        return "${BuildConfig.BASE_URL}recipes/${recipeId}/image?t=$timestamp"
    }

    fun getUserImage(userId: String, t: String? = "0"): String{
        val timestamp = if (t.isNullOrBlank()) "0" else t
        return "${BuildConfig.BASE_URL}profile/${userId}/photo?t=$timestamp"
    }

    // Placeholder untuk mencegah error kompilasi pada file lama
    fun getTodoImage(todoId: String, t: String? = "0"): String{
        val timestamp = if (t.isNullOrBlank()) "0" else t
        return "${BuildConfig.BASE_URL}todos/${todoId}/image?t=$timestamp"
    }

    fun String.toRequestBodyText(): RequestBody {
        return this.toRequestBody("text/plain".toMediaTypeOrNull())
    }

    fun uriToMultipart(
        context: Context,
        uri: Uri,
        partName: String
    ): MultipartBody.Part {
        val file = uriToFile(context, uri)

        val requestFile = file
            .asRequestBody("image/*".toMediaTypeOrNull())

        return MultipartBody.Part.createFormData(
            partName,
            file.name,
            requestFile
        )
    }

    fun uriToFile(context: Context, uri: Uri): File {
        val contentResolver = context.contentResolver
        val type = contentResolver.getType(uri) ?: "image/jpeg"
        val extension = if (type == "image/png") ".png" else ".jpg"
        
        val file = File.createTempFile("upload", extension, context.cacheDir)

        contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        return file
    }
}
