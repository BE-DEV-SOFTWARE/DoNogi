package com.bereydev.donogi.data.network.model

import com.google.gson.annotations.SerializedName

data class UpdateUserDto(
    @SerializedName("username")
    val username: String? = null,
    @SerializedName("language")
    val language: String? = null // PL or EN
)

data class UserDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("username")
    val username: String,
    @SerializedName("role")
    val role: String? = null,
    @SerializedName("language")
    val language: String? = null
)
