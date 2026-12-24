package com.bereydev.donogi.data.network

import com.bereydev.donogi.data.network.model.MaintenanceResponseDto
import retrofit2.Response
import retrofit2.http.GET

interface DoNogiMaintenanceApi {

    @GET("test-maintenance.json")
    suspend fun checkMaintenanceStatus(): Response<MaintenanceResponseDto>

}
