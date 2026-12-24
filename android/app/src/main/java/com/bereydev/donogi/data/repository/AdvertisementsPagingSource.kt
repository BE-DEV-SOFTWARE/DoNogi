package com.bereydev.donogi.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.bereydev.donogi.data.domain.mapper.AdvertisementMapper
import com.bereydev.donogi.data.domain.model.Coordinates
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.network.DataLoadingException
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.di.AppModule
import com.bereydev.donogi.ui.home.uiModels.AdvertisementHeader
import com.bereydev.donogi.ui.home.uiModels.AdvertisementItem
import com.bereydev.donogi.ui.home.uiModels.AdvertisementNotPerfectMatchHeader
import com.bereydev.donogi.ui.home.uiModels.AdvertisementPerfectMatchHeader
import java.net.UnknownHostException

class AdvertisementsPagingSource(
    @AppModule.FullDoNogiApi private val doNogiApi: DoNogiApi,
    private val advertisementMapper: AdvertisementMapper,
    private val withFoundPets: Boolean = false,
    private val breed: String? = null,
    private val colors: List<String>? = null,
    private val petSize: String? = null,
    private val coordinates: Coordinates? = null,
    private val lostDate: String? = null,
    private val adType: String? = null,
    private val authorUsername: String? = null,
    private val petType: String? = null,
    private val gender: String? = null
): PagingSource<Int, AdvertisementItem>() {
    override fun getRefreshKey(state: PagingState<Int, AdvertisementItem>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, AdvertisementItem> {
        return try {
            val page = params.key ?: 1
            val response = doNogiApi.getAdvertisements(
                page = page,
                limit = AD_PAGE_LIMIT,
                withFoundPets = withFoundPets,
                breed = breed,
                colors = colors,
                petSize = petSize,
                lat = coordinates?.lat,
                lng = coordinates?.lng,
                lostDate = lostDate,
                adType = adType,
                authorUsername = authorUsername,
                petType = petType,
                gender = gender
            ).checkError()

            val mappedPerfectMatchedAdvertisements = response.perfectMatch?.map {
                advertisementMapper.mapToAdvertisement(it, true)
            }
            val mappedAdvertisements = response.data.map {
                advertisementMapper.mapToAdvertisement(it)
            }
            val result = when {
                mappedPerfectMatchedAdvertisements?.isNotEmpty() == true -> {
                    listOf(AdvertisementPerfectMatchHeader(false)) +
                            mappedPerfectMatchedAdvertisements +
                            listOf(AdvertisementNotPerfectMatchHeader) +
                            mappedAdvertisements
                }

                mappedPerfectMatchedAdvertisements == null -> listOf(AdvertisementHeader) + mappedAdvertisements
                else -> listOf(AdvertisementPerfectMatchHeader(true)) +
                        listOf(AdvertisementNotPerfectMatchHeader) +
                        mappedAdvertisements

            }
            LoadResult.Page(
                data = result,
                prevKey = if (page == 1) null else page.minus(1),
                nextKey = if (!response.hasNextPage) null else page.plus(1),
            )
        } catch (e: DataLoadingException) {
            LoadResult.Error(e)
        } catch (e: UnknownHostException) {
            LoadResult.Error(e)
        } catch (e: AuthException) {
            LoadResult.Error(e)
        }
    }

    companion object {
        const val AD_PAGE_LIMIT = 25
    }
}
