package com.bereydev.donogi.data.repository

import com.bereydev.donogi.data.domain.mapper.AdvertisementMapper
import com.bereydev.donogi.data.domain.model.NotifiedAdvertisement
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.di.AppModule
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import kotlinx.coroutines.withContext
import javax.inject.Inject

class NotifiedAdsRepository @Inject constructor(
    @AppModule.FullDoNogiApi private val api: DoNogiApi,
    private val advertisementMapper: AdvertisementMapper,
    private val dispatcherHolder: CoroutineDispatcherHolder
) {

    suspend fun getNotifiedAdvertisements(): List<NotifiedAdvertisement> {
        return withContext(dispatcherHolder.IO) {
            api.getNotifiedAds().checkError().map {
                advertisementMapper.mapToAdvertisement(it)
            }
        }
    }
}
