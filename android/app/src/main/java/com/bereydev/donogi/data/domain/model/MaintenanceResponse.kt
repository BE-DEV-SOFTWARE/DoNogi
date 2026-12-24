package com.bereydev.donogi.data.domain.model

data class MaintenanceResponse(
    val minimalAndroidAppVersion: Double,
    val maintenanceInProgress: Boolean
)