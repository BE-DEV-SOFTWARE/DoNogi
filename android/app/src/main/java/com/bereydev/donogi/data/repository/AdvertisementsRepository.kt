package com.bereydev.donogi.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.bereydev.donogi.data.domain.mapper.AdvertisementMapper
import com.bereydev.donogi.data.domain.model.Advertisement
import com.bereydev.donogi.data.domain.model.AdvertisementRequest
import com.bereydev.donogi.data.domain.model.Coordinates
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.di.AppModule
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.ui.home.uiModels.AdvertisementItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import javax.inject.Inject

class AdvertisementsRepository @Inject constructor(
    @AppModule.FullDoNogiApi private val api: DoNogiApi,
    private val advertisementMapper: AdvertisementMapper,
    private val dispatcherHolder: CoroutineDispatcherHolder
) {

    suspend fun deleteAdvertisement(id: String) {
        return withContext(dispatcherHolder.IO) { api.deleteAdvertisement(id).checkError() }
    }

    fun getAdvertisements(
        withFoundPets: Boolean = false,
        breed: String? = null,
        colors: List<String>? = null,
        petSize: String? = null,
        coordinates: Coordinates? = null,
        lostDate: String? = null,
        adType: String? = null,
        authorUsername: String? = null,
        petType: String? = null,
        gender: String? = null
    ): Flow<PagingData<AdvertisementItem>> {
        return Pager(config = PagingConfig(
            pageSize = AdvertisementsPagingSource.AD_PAGE_LIMIT,
        ), pagingSourceFactory = {
            AdvertisementsPagingSource(
                doNogiApi = api,
                advertisementMapper = advertisementMapper,
                withFoundPets = withFoundPets,
                breed = breed,
                colors = colors,
                petSize = petSize,
                coordinates = coordinates,
                lostDate = lostDate,
                adType = adType,
                authorUsername = authorUsername,
                petType = petType,
                gender = gender
            )
        }).flow
    }

    suspend fun getMyAdvertisements(): List<Advertisement> {
        return withContext(dispatcherHolder.IO) {
            api.getMyAdvertisements().checkError().map {
                advertisementMapper.mapToAdvertisement(it)
            }
        }
    }

    suspend fun getAdvertisement(id: String): Advertisement {
        return withContext(dispatcherHolder.IO) {
            advertisementMapper.mapToAdvertisement(api.getAdvertisement(id).checkError())
        }
    }

    suspend fun addAdvertisement(authorId: String, advertisementRequest: AdvertisementRequest): Advertisement {
        return withContext(dispatcherHolder.IO) {
            advertisementMapper.mapToAdvertisement(
                api.addAdvertisement(
                    authorId, advertisementMapper.mapToAdvertisementRequestDto(advertisementRequest)
                ).checkError()
            )
        }
    }

    suspend fun uploadAdvertisementPictures(id: String, requestImages: List<MultipartBody.Part>): Advertisement {
        return withContext(dispatcherHolder.IO) {
            advertisementMapper.mapToAdvertisement(
                api.uploadAdvertisementPictures(
                    id, requestImages
                ).checkError()
            )
        }
    }

    suspend fun updateAdvertisement(id: String, advertisementRequest: AdvertisementRequest): Advertisement {
        return withContext(dispatcherHolder.IO) {
            advertisementMapper.mapToAdvertisement(
                api.updateAdvertisement(
                    id, advertisementMapper.mapToAdvertisementRequestDto(advertisementRequest)
                ).checkError()
            )
        }
    }

    suspend fun markAdvertisementFound(id: String): Advertisement {
        return withContext(dispatcherHolder.IO) {
            advertisementMapper.mapToAdvertisement(
                api.markAdvertisementFound(id).checkError()
            )
        }
    }
}
