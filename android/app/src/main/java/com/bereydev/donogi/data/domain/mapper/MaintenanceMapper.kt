package com.bereydev.donogi.data.domain.mapper

import com.bereydev.donogi.data.domain.model.MaintenanceResponse
import com.bereydev.donogi.data.network.model.MaintenanceResponseDto

fun MaintenanceResponseDto.toDomain() = MaintenanceResponse(
    minimalAndroidAppVersion = minimalAndroidAppVersion,
    maintenanceInProgress = maintenanceInProgress
)
