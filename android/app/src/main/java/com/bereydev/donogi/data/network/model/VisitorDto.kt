package com.bereydev.donogi.data.network.model

import com.google.gson.annotations.SerializedName

data class VisitorDto(
    @SerializedName("role")
    val role: RoleDto,
    @SerializedName("language")
    val language: String,
    @SerializedName("deviceId")
    val deviceId: String,
    @SerializedName("osVersion")
    val osVersion: String,
)
