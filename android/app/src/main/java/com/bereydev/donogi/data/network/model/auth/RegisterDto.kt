package com.bereydev.donogi.data.network.model.auth

import com.bereydev.donogi.data.network.model.UserDto
import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("deviceId")
    val deviceId: String
)

data class RegisterResponse(
    @SerializedName("token")
    val token: String,
    @SerializedName("refreshToken")
    val refreshToken: String,
    @SerializedName("tokenExpires")
    val tokenExpires: Long,
    @SerializedName("user")
    val user: UserDto
)
