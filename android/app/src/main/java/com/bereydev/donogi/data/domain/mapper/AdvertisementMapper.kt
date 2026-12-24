package com.bereydev.donogi.data.domain.mapper

import com.bereydev.donogi.common.findEnumByNameOrNull
import com.bereydev.donogi.data.domain.model.AdType
import com.bereydev.donogi.data.domain.model.Advertisement
import com.bereydev.donogi.data.domain.model.Advertisement.Author
import com.bereydev.donogi.data.domain.model.AdvertisementPaginationResponse
import com.bereydev.donogi.data.domain.model.AdvertisementRequest
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.Coordinates
import com.bereydev.donogi.data.domain.model.Gender
import com.bereydev.donogi.data.domain.model.NotifiedAdvertisement
import com.bereydev.donogi.data.domain.model.PetColor
import com.bereydev.donogi.data.domain.model.PetSize
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.data.domain.model.Status
import com.bereydev.donogi.data.network.model.AdvertisementDto
import com.bereydev.donogi.data.network.model.AdvertisementPaginationResponseDto
import com.bereydev.donogi.data.network.model.AdvertisementRequestDto
import com.bereydev.donogi.data.network.model.CoordinatesDto
import com.bereydev.donogi.data.network.model.NotifiedAdvertisementDto
import javax.inject.Inject

class AdvertisementMapper @Inject constructor() {

    fun mapToAdvertisementPaginationResponse(
        advertisementPaginationResponseDto: AdvertisementPaginationResponseDto
    ) = AdvertisementPaginationResponse(
        hasNextPage = advertisementPaginationResponseDto.hasNextPage,
        data = advertisementPaginationResponseDto.data.map { mapToAdvertisement(it) }
    )

    fun mapToAdvertisement(advertisementDto: AdvertisementDto, isPerfectMatch: Boolean = false) : Advertisement {
        return with(advertisementDto) {
            Advertisement(
                id = id ?: "",
                gender = gender?.let { findEnumByNameOrNull<Gender>(it) } ?: Gender.Unknown,
                breed = breed?.let { breedString ->
                    Breed.supportedDogBreeds.firstOrNull {
                        breedString == it.value
                    } ?: run {
                        Breed.supportedCatBreeds.firstOrNull {
                            breedString == it.value
                        }
                    }
                },
                petType = petType?.let { findEnumByNameOrNull<PetType>(it) } ?: PetType.Dog,
                pictures = pictures ?: emptyList(),
                petColors = colors?.mapNotNull { findEnumByNameOrNull<PetColor>(it) },
                petSize = petSize?.let { findEnumByNameOrNull<PetSize>(it) } ?: PetSize.Medium,
                coordinates = Coordinates(coordinates.lat, coordinates.lng),
                adType = adType?.let { findEnumByNameOrNull<AdType>(it) }?: AdType.FoundAPet,
                date = date?: "",
                creationDate = creationDate,
                status = status?.let { findEnumByNameOrNull<Status>(it) } ?: Status.Lost,
                isVerified = isVerified ?: false,
                updatedDate = updatedDate,
                description = description ?: "",
                archived = archived ?: false,
                archivedDate = archivedDate,
                address = address,
                deletedDate = deletedDate,
                author = author?.let { Author(it.username, it.id) },
                isPerfectMatch = isPerfectMatch
            )
        }
    }

    fun mapToAdvertisementRequestDto(advertisementRequest: AdvertisementRequest) : AdvertisementRequestDto {
        return with(advertisementRequest) {
            AdvertisementRequestDto(
                gender = gender?.value,
                breed = if(breed == Breed.noBreed) null else breed?.value,
                petType = petType?.value,
                colors = petColors?.map { it.value },
                petSize = petSize?.value,
                coordinates = CoordinatesDto(coordinates.lat, coordinates.lng),
                date = date.toString(),
                description = description ?: "",
                isResearch = isResearch,
                adType = adType?.value,
                address = address
            )
        }
    }

    fun mapToAdvertisement(notifiedAdvertisementDto: NotifiedAdvertisementDto, isPerfectMatch: Boolean = false) : NotifiedAdvertisement {
        return with(notifiedAdvertisementDto) {
            NotifiedAdvertisement(
                id = id,
                advertisement = with(notifiedAdvertisementDto.advertisement) {
                    Advertisement(
                        id = id ?: "",
                        gender = gender?.let { findEnumByNameOrNull<Gender>(it) } ?: Gender.Unknown,
                        breed = breed?.let { breedString ->
                            Breed.supportedDogBreeds.firstOrNull {
                                breedString == it.value
                            } ?: run {
                                Breed.supportedCatBreeds.firstOrNull {
                                    breedString == it.value
                                }
                            }
                        },
                        petType = petType?.let { findEnumByNameOrNull<PetType>(it) } ?: PetType.Dog,
                        pictures = pictures ?: emptyList(),
                        petColors = colors?.mapNotNull { findEnumByNameOrNull<PetColor>(it) },
                        petSize = petSize?.let { findEnumByNameOrNull<PetSize>(it) } ?: PetSize.Medium,
                        coordinates = Coordinates(coordinates.lat, coordinates.lng),
                        adType = adType?.let { findEnumByNameOrNull<AdType>(it) } ?: AdType.FoundAPet,
                        date = date ?: "",
                        creationDate = creationDate,
                        status = status?.let { findEnumByNameOrNull<Status>(it) } ?: Status.Lost,
                        isVerified = isVerified ?: false,
                        updatedDate = updatedDate,
                        description = description ?: "",
                        archived = archived ?: false,
                        archivedDate = archivedDate,
                        address = address,
                        deletedDate = deletedDate,
                        author = author?.let { Author(it.username, it.id) },
                        isPerfectMatch = isPerfectMatch
                    )
                },
                isRead = isRead
            )
        }
    }
}
