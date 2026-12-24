package com.bereydev.donogi.data.network.model

import com.google.gson.annotations.SerializedName

data class CreateUserRequestDto(
    @SerializedName("language")
    val language: String, // PL or EN
    @SerializedName("deviceId")
    val deviceId: String,
    @SerializedName("osVersion")
    val osVersion: String
)

data class UpdateUserDto(
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("password")
    val password: String? = null,
    @SerializedName("language")
    val language: String? = null
)

data class UpdateUserLanguageDto(
    @SerializedName("language")
    val language: String? = null
)


data class UserDto(
    @SerializedName("banned")
    val banned: Boolean? = null,
    @SerializedName("createdAt")
    val createdDate: String? = null,
    @SerializedName("deletedAt")
    val deletedDate: String? = null,
    @SerializedName("deviceId")
    val deviceId: String? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("id")
    val id: String,
    @SerializedName("role")
    val role: String? = null,
    @SerializedName("language")
    val language: String? = null,
    @SerializedName("lastLoginDate")
    val lastLoginDate: String? = null,
    @SerializedName("osVersion")
    val osVersion: String? = null,
    @SerializedName("provider")
    val provider: String? = null,
    @SerializedName("socialId")
    val socialId: String? = null,
    @SerializedName("statusInfo")
    val statusInfo: String? = null,
    @SerializedName("updatedAt")
    val updatedDate: String? = null,
    @SerializedName("username")
    val username: String? = null
)

data class UserLanguageDto(
    @SerializedName("language")
    val language: String
)
