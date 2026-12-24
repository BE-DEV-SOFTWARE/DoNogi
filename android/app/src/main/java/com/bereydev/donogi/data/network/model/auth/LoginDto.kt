package com.bereydev.donogi.data.network.model.auth

import com.bereydev.donogi.data.network.model.UserDto
import com.google.gson.annotations.SerializedName

data class CodeRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("language")
    val language: String // PL or EN
)

data class CodeVerificationRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("code")
    val code: String,
    @SerializedName("language")
    val language: String // PL or EN
)

data class LoginResponse(
    @SerializedName("accessToken")
    val accessToken: String,
    @SerializedName("refreshToken")
    val refreshToken: String,
    @SerializedName("user")
    val user: UserDto
)
