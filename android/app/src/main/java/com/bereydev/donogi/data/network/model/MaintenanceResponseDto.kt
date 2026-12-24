package com.bereydev.donogi.data.network.model

import com.google.gson.annotations.SerializedName

data class MaintenanceResponseDto(
    @SerializedName("minimalAndroidAppVersion")
    val minimalAndroidAppVersion: Double,
    @SerializedName("maintenanceInProgress")
    val maintenanceInProgress: Boolean
)
