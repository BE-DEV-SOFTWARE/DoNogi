package com.bereydev.donogi.ui.advertisement

import android.location.Address
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.domain.model.AdType
import com.bereydev.donogi.data.domain.model.Advertisement
import com.bereydev.donogi.data.domain.model.AdvertisementRequest
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.Coordinates
import com.bereydev.donogi.data.domain.model.Gender
import com.bereydev.donogi.data.domain.model.PetColor
import com.bereydev.donogi.data.domain.model.PetSize
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.data.domain.model.User
import com.bereydev.donogi.data.repository.AdvertisementsRepository
import com.bereydev.donogi.navigation.ROUTE_ARGUMENT_EDIT_ADVERTISEMENT_ID
import com.bereydev.donogi.utils.PicturesProvider
import com.bereydev.donogi.utils.maps.GeocoderAddressProvider
import com.bereydev.donogi.utils.maps.LocationService
import com.bereydev.donogi.utils.suspendRunCatching
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import timber.log.Timber
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject

@HiltViewModel
class EditAdvertisementViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val advertisementsRepository: AdvertisementsRepository,
    private val picturesProvider: PicturesProvider,
    private val geocoderAddressProvider: GeocoderAddressProvider,
    private val locationService: LocationService
) : ViewModel() {

    private val _state = MutableStateFlow(EditAdState())
    val state: StateFlow<EditAdState> = _state.asStateFlow()

    private val eventChannel = Channel<EditAdvertisementViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    private val adId: String = checkNotNull(savedStateHandle[ROUTE_ARGUMENT_EDIT_ADVERTISEMENT_ID])
    private var picturesChanged = false

    private var locationChanged = false

    init {
        _state.update {
            it.copy(
                isLoading = true,
                isAddressLoading = true
            )
        }
        viewModelScope.launch {
            suspendRunCatching {
                val advertisement = advertisementsRepository.getAdvertisement(adId)
                _state.update {
                    it.copy(
                        isLoading = false,
                        petType = advertisement.petType,
                        gender = advertisement.gender,
                        breed = when (_state.value.petType) {
                            PetType.Dog -> Breed.supportedDogBreeds
                            PetType.Cat -> Breed.supportedCatBreeds
                            else -> emptyList()
                        }.firstOrNull { breed ->
                            breed.value == advertisement.breed?.value
                        } ?: Breed.noBreed,
                        petSize = advertisement.petSize,
                        petColors = advertisement.petColors ?: emptyList(),
                        coordinates = advertisement.coordinates,
                        date = ZonedDateTime.parse(advertisement.date).toLocalDate(),
                        description = advertisement.description,
                        adType = advertisement.adType,
                        pictures = advertisement.pictures.map { Uri.parse(it) },
                    )
                }
                if(!locationChanged) {
                    handleSelectedLocationChange(LatLng(advertisement.coordinates.lat, advertisement.coordinates.lng))
                }
            }.onFailure { throwable ->
                Timber.e(throwable)
                _state.update {
                    it.copy(
                        isLoading = false,
                        isError = true
                    )
                }
            }
        }
    }

    fun onEvent(event: EditAdEvent) {
        when (event) {
            is EditAdEvent.OnAdTypeClick -> handleAdTypeClick(event.adType)
            is EditAdEvent.OnAddPictures -> handleAddPictures(event.pictures)
            is EditAdEvent.OnPetSaveClick -> handlePetSaveClick(event.petType, event.gender)
            is EditAdEvent.OnPetColorsSaveClick -> handlePetColorsChose(event.petColors)
            is EditAdEvent.OnPetSizeSaveClick -> handlePetSizeSaveClick(event.petSize)
            is EditAdEvent.OnBreedSelect -> handleBreedSelect(event.breedValue)
            is EditAdEvent.OnDateClick -> handleDateClick(event.date)
            is EditAdEvent.OnDescriptionChange -> handleDescriptionChange(event.description)
            is EditAdEvent.OnSelectedLocationChange -> handleSelectedLocationChange(event.location)
            EditAdEvent.OnLocationPermissionGranted -> handleOnLocationPermissionGranted()
            EditAdEvent.OnSaveAdClick -> handleSaveAdClick()
            EditAdEvent.ErrorMessageShown -> handleErrorMessageShown()
        }
    }

    private fun handleAdTypeClick(adType: AdType) {
        _state.update {
            it.copy(
                adType = adType
            )
        }
    }

    private fun handleAddPictures(pictures: List<Uri>) {
        _state.update {
            it.copy(
                pictures = pictures
            )
        }
        picturesChanged = true
    }

    private fun handlePetSaveClick(petType: PetType?, gender: Gender?) {
        petType?.let { petTypeNN ->
            _state.update {
                it.copy(
                    petType = petTypeNN
                )
            }
        }
        gender?.let { genderNN ->
            _state.update {
                it.copy(gender = genderNN)
            }
        }
    }

    private fun handlePetColorsChose(petColors: List<PetColor>) {
        _state.update {
            it.copy(
                petColors = petColors
            )
        }
    }

    private fun handlePetSizeSaveClick(petSize: PetSize?) {
        _state.update {
            it.copy(
                petSize = petSize
            )
        }
    }

    private fun handleBreedSelect(breedValue: String) {
        when(_state.value.petType) {
            PetType.Dog -> Breed.supportedDogBreeds
            PetType.Cat -> Breed.supportedCatBreeds
            else -> emptyList()
        }.find { it.value == breedValue }?.let { breed ->
            _state.update {
                it.copy(breed = breed)
            }
        }
    }

    private fun handleSelectedLocationChange(location: LatLng?) {
        location?.let {
            _state.update {
                it.copy(
                    coordinates = Coordinates(location.latitude, location.longitude),
                    isAddressLoading = true
                )
            }
        }
        viewModelScope.launch {
            try {
                val addressFromCoordinates = _state.value.coordinates?.let {
                    geocoderAddressProvider.getAddress(it).first()
                }
                _state.update {
                    it.copy(
                        isAddressLoading = false,
                        advertisementAddress = addressFromCoordinates,
                        coordinates = addressFromCoordinates?.let {
                            Coordinates(it.latitude, it.longitude)
                        }
                    )
                }
            } catch (e: CancellationException) {
                Timber.d("cancelationExeption - ${e.message}")
                _state.update {
                    it.copy(
                        isAddressLoading = false
                    )
                }
            }
        }
    }

    private fun handleOnLocationPermissionGranted() {
        viewModelScope.launch {
            locationService.requestLocationUpdates().first().let { location ->
                _state.update {
                    it.copy(userLocation = location)
                }
            }
        }
    }

    private fun handleDateClick(date: LocalDate) {
        _state.update {
            it.copy(date = date)
        }
    }

    private fun handleDescriptionChange(description: String) {
        _state.update {
            it.copy(
                description = description.ifBlank { null }
            )
        }
    }

    private fun handleSaveAdClick() {
        _state.update {
            it.copy(postingAdInProgress = true)
        }
        viewModelScope.launch {
            suspendRunCatching {
                with(state.value) {
                    val result = advertisementsRepository.updateAdvertisement(
                        adId, AdvertisementRequest(
                            gender = gender,
                            breed = breed,
                            petType = petType,
                            petColors = petColors,
                            petSize = petSize,
                            coordinates = coordinates ?: Coordinates(0.0, 0.0),
                            date = date,
                            description = description,
                            isResearch = isResearch,
                            adType = adType,
                            address = advertisementAddress?.let { geocoderAddressProvider.prettifyAddress(it) }
                        )
                    )
                    if(state.value.pictures.isNotEmpty() && picturesChanged) {
                        val uploadingPicturesResult = advertisementsRepository.uploadAdvertisementPictures(
                            result.id,
                            getPicturesMultipart(state.value.pictures)
                        )
                        _state.update {
                            it.copy(
                                updatedAd = uploadingPicturesResult
                            )
                        }
                    }
                    withContext(Dispatchers.Main.immediate) {
                        eventChannel.send(EditAdvertisementViewModelEvent.AdvertisementUpdated)
                    }
                    _state.update {
                        it.copy(
                            postingAdInProgress = false
                        )
                    }
                }
            }.onFailure { throwable ->
                Timber.e(throwable)
                _state.update {
                    it.copy(
                        postingAdInProgress = false,
                        errorMessage = throwable.message
                    )
                }
            }
        }
    }

    private suspend fun getPicturesMultipart(imagesUris: List<Uri>): List<MultipartBody.Part> {
        return imagesUris.mapNotNull { imageUri ->
            picturesProvider.getPictureWithFileName(imageUri)?.let { pictureWithName ->
                MultipartBody.Part.createFormData(
                    "file",
                    pictureWithName.first,
                    pictureWithName.second.toRequestBody("image/jpeg".toMediaTypeOrNull())
                )
            }
        }
    }

    private fun handleErrorMessageShown() {
        _state.update {
            it.copy(
                errorMessage = null
            )
        }
    }
}

data class EditAdState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val isAddressLoading: Boolean = false,
    val currentUser: User? = null,
    val petType: PetType = PetType.Dog,
    val gender: Gender = Gender.Unknown,
    val breed: Breed = Breed.noBreed,
    val petSize: PetSize? = null,
    val petColors: List<PetColor> = emptyList(),
    val coordinates: Coordinates? = null,
    val date: LocalDate? = null,
    val description: String? = null,
    val isResearch: Boolean = false,
    val adType: AdType? = null,
    val pictures: List<Uri> = emptyList(),
    val postingAdInProgress: Boolean = false,
    val updatedAd: Advertisement? = null,
    val advertisementAddress: Address? = null,
    val userLocation: LatLng? = null
) {
    val petProfileMandatoryFieldsFilled: Boolean = adType != null
            && pictures.isNotEmpty()
            && petSize != null
            && petColors.isNotEmpty()
            && coordinates != null
            && advertisementAddress != null
}

sealed class EditAdEvent { data class OnAdTypeClick(val adType: AdType) : EditAdEvent()
    data class OnAddPictures(val pictures: List<Uri>) : EditAdEvent()
    data class OnPetSaveClick(val petType: PetType?, val gender: Gender?) : EditAdEvent()
    data class OnPetColorsSaveClick(val petColors: List<PetColor>) : EditAdEvent()
    data class OnPetSizeSaveClick(val petSize: PetSize?) : EditAdEvent()
    data class OnBreedSelect(val breedValue: String) : EditAdEvent()
    data class OnDateClick(val date: LocalDate) : EditAdEvent()
    data class OnDescriptionChange(val description: String) : EditAdEvent()
    data class OnSelectedLocationChange(val location: LatLng?) : EditAdEvent()
    data object OnLocationPermissionGranted : EditAdEvent()
    data object OnSaveAdClick : EditAdEvent()
    data object ErrorMessageShown : EditAdEvent()
}

sealed interface EditAdvertisementViewModelEvent {
    data object AdvertisementUpdated: EditAdvertisementViewModelEvent
}