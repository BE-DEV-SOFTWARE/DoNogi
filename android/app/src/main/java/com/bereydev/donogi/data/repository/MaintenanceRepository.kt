package com.bereydev.donogi.data.repository

import com.bereydev.donogi.data.domain.mapper.toDomain
import com.bereydev.donogi.data.domain.model.MaintenanceResponse
import com.bereydev.donogi.data.network.DoNogiMaintenanceApi
import com.bereydev.donogi.data.network.checkError
import javax.inject.Inject

class MaintenanceRepository @Inject constructor(
    private val doNogiMaintenanceApi: DoNogiMaintenanceApi
) {

    suspend fun getMaintenanceData(): MaintenanceResponse =
        doNogiMaintenanceApi.checkMaintenanceStatus().checkError().toDomain()
}
