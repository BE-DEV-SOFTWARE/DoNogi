package com.bereydev.donogi.data.network

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.Response

fun <T> Response<T>.checkError(): T {
    val error = errorOrNull()
    return if (error != null) {
        throw error
    } else {
        this.body()!!
    }
}

fun <T> Response<T>.errorOrNull(ignoreBody: Boolean = false): Throwable? {
    if(!this.isSuccessful) {
        val type = object : TypeToken<ErrorResponse>() {}.type
        val errorResponse: ErrorResponse? = Gson().fromJson(this.errorBody()?.charStream(), type)
        return when {
            errorResponse != null -> when (errorResponse.statusCode) {
                401 -> AuthException(errorResponse.message ?: "")
                400 -> BadRequestException(errorResponse.message ?: "")
                else -> DataLoadingException(
                    message = errorResponse.errors?.gender
                        ?: errorResponse.errors?.breed
                        ?: errorResponse.errors?.petType
                        ?: errorResponse.errors?.pictures
                        ?: errorResponse.errors?.petSize
                        ?: errorResponse.errors?.colors
                        ?: errorResponse.errors?.coordinates
                        ?: errorResponse.errors?.description
                        ?: errorResponse.errors?.address
                        ?: errorResponse.message
                        ?: "Parameter missing error"
                )
            }

            !this.isSuccessful ->
                DataLoadingException("Response was not successful: " + this.raw().code)

            !ignoreBody && this.raw().body == null ->
                DataLoadingException("Response body was null")

            else ->
                null
        }
    } else {
        return null
    }
}

data class ErrorResponse(
    val statusCode: Int,
    val message: String? = null,
    val errors: Error? = null
)

data class Error(
    val gender: String? = null,
    val breed: String? = null,
    val petType: String? = null,
    val pictures: String? = null,
    val petSize: String? = null,
    val colors: String? = null,
    val coordinates: String? = null,
    val description: String? = null,
    val address: String? = null
)
