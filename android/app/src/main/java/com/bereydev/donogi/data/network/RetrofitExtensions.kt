package com.bereydev.donogi.data.network

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import retrofit2.Response

fun <T> Response<T>.checkError(): T {
    checkSuccess()
    return body() ?: throw DataLoadingException("Response body was null")
}

/** For the endpoints that answer without a body */
fun Response<*>.checkSuccess() {
    errorOrNull()?.let { throw it }
}

fun Response<*>.errorOrNull(): Throwable? {
    if (isSuccessful) return null
    val message = errorMessage() ?: "Response was not successful: ${code()}"
    return when (code()) {
        401 -> AuthException(message)
        400 -> BadRequestException(message)
        else -> DataLoadingException(message)
    }
}

private fun Response<*>.errorMessage(): String? {
    val detail = try {
        Gson().fromJson(errorBody()?.charStream(), ErrorResponse::class.java)?.detail
    } catch (e: JsonParseException) {
        null
    }
    // A text for the errors written by the API, a list for the invalid fields
    return detail?.takeIf { it.isJsonPrimitive }?.asString
}

data class ErrorResponse(
    val detail: JsonElement? = null
)
