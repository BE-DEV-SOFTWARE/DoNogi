package com.bereydev.donogi.ui.add

import android.location.Address
import android.net.Uri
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
import com.bereydev.donogi.data.repository.AdvertisementsRepository
import com.bereydev.donogi.data.repository.UserRepository
import com.bereydev.donogi.utils.PicturesProvider
import com.bereydev.donogi.utils.maps.GeocoderAddressProvider
import com.bereydev.donogi.utils.maps.LocationService
import com.bereydev.donogi.utils.suspendRunCatching
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import timber.log.Timber
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AddAdViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val advertisementsRepository: AdvertisementsRepository,
    private val picturesProvider: PicturesProvider,
    private val geocoderAddressProvider: GeocoderAddressProvider,
    private val locationService: LocationService
) : ViewModel() {

    private val _state = MutableStateFlow(AddAdState())
    val state: StateFlow<AddAdState> = _state.asStateFlow()

    private var userFetched: Boolean = false

    fun onEvent(event: AddAdEvent) {
        when (event) {
            is AddAdEvent.OnAdTypeClick -> handleAdTypeClick(event.adType)
            is AddAdEvent.OnAddPictures -> handleAddPictures(event.pictures)
            is AddAdEvent.OnPictureDeleteClick -> handleOnPictureDelete(event.picture)
            is AddAdEvent.OnPetSaveClick -> handlePetSaveClick(event.petType, event.gender)
            is AddAdEvent.OnPetColorsSaveClick -> handlePetColorsChose(event.petColors)
            is AddAdEvent.OnPetSizeSaveClick -> handlePetSizeSaveClick(event.petSize)
            is AddAdEvent.OnBreedSelect -> handleBreedSelect(event.breedValue)
            is AddAdEvent.OnSelectedLocationChange -> handleSelectedLocationChange(event.location)
            AddAdEvent.OnLocationPermissionGranted -> handleOnLocationPermissionGranted()
            is AddAdEvent.OnDateClick -> handleDateClick(event.date)
            is AddAdEvent.OnDescriptionChange -> handleDescriptionChange(event.description)
            AddAdEvent.OnNearlyOnLastStep -> fetchUser()
            AddAdEvent.OnPublishAdClick -> handlePublishAdClick()
            AddAdEvent.ErrorMessageShown -> handleErrorMessageShown()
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
        val tempPictures = pictures.filter {
            !_state.value.pictures.contains(it)
        }
        if(tempPictures.isNotEmpty()) {
            _state.update {
                it.copy(pictures = _state.value.pictures.plus(tempPictures).takeLast(5))
            }
        }
    }

    private fun handleOnPictureDelete(picture: Uri) {
        _state.update {
            it.copy(pictures = _state.value.pictures.toMutableList().apply {
                remove(picture)
            })
        }
    }

    private fun handlePetSaveClick(petType: PetType, gender: Gender) {
        if(petType != _state.value.petType) {
            _state.update {
                it.copy(
                    petType = petType,
                    gender = gender,
                    breed = Breed.noBreed
                )
            }
        } else {
            _state.update {
                it.copy(gender = gender)
            }
        }
    }

    private fun handlePetColorsChose(petColors: List<PetColor>) {
        _state.update {
            it.copy(petColors = petColors)
        }
    }

    private fun handlePetSizeSaveClick(petSize: PetSize?) {
        _state.update {
            it.copy(petSize = petSize)
        }
    }

    private fun handleBreedSelect(breedValue: String) {
        when(_state.value.petType) {
            PetType.Dog -> Breed.supportedDogBreeds
            PetType.Cat -> Breed.supportedCatBreeds
            else -> emptyList()
        }.find { it.value == breedValue }?.let { breed ->
            _state.update {
                it.copy(
                    breed = breed
                )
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
                        addressFromCoordinates = addressFromCoordinates,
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
            if(description.isNotBlank()) {
                it.copy(description = description)
            } else {
                it.copy(description = null)
            }
        }
    }

    private fun fetchUser() {
        if(!userFetched) {
            viewModelScope.launch {
                _state.update {
                    it.copy(
                        isLoading = true,
                    )
                }
                suspendRunCatching {
                    val user = userRepository.fetchUser()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isUserLoggedIn = user.isUser()
                        )
                    }
                    userFetched = true
                }.onFailure { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    private fun handlePublishAdClick() {
        if(_state.value.coordinates != null) { //TODO: validate needed fields here
            _state.update {
                it.copy(postingAdInProgress = true)
            }
            viewModelScope.launch {
                suspendRunCatching {
                    with(_state.value) {
                        val currentUser = userRepository.fetchUser()
                        val result = advertisementsRepository.addAdvertisement(
                            currentUser.id,
                            AdvertisementRequest(
                                gender = gender,
                                breed = if (breed == Breed.noBreed) null else breed,
                                petType = petType,
                                petColors = petColors,
                                petSize = petSize,
                                coordinates = coordinates ?: Coordinates(0.0, 0.0),
                                date = date,
                                description = description,
                                isResearch = isResearch,
                                adType = adType,
                                address = addressFromCoordinates?.let { geocoderAddressProvider.prettifyAddress(it) }
                            )
                        )
                        if(state.value.pictures.isNotEmpty()) {
                            val uploadingPicturesResult = advertisementsRepository.uploadAdvertisementPictures(
                                result.id, getPicturesMultipart(_state.value.pictures)
                            )
                            _state.update {
                                it.copy(
                                    postedAd = uploadingPicturesResult
                                )
                            }
                        }
                        _state.update {
                            it.copy(
                                postingAdInProgress = false
                            )
                        }
                    }
                }.onFailure { throwable ->
                    _state.update {
                        it.copy(
                            postingAdInProgress = false,
                            errorMessage = throwable.message
                        )
                    }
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

data class AddAdState(
    val isLoading: Boolean = false,
    val isAddressLoading: Boolean = false,
    val petType: PetType = PetType.Dog,
    val gender: Gender = Gender.Unknown,
    val breed: Breed = Breed.noBreed,
    val petSize: PetSize? = null,
    val petColors: List<PetColor> = emptyList(),
    val coordinates: Coordinates? = null,
    val addressFromCoordinates: Address? = null,
    val userLocation: LatLng? = null,
    val date: LocalDate = LocalDate.now(),
    val description: String? = null,
    val isResearch: Boolean = false,
    val adType: AdType? = null,
    val pictures: List<Uri> = emptyList(),
    val isUserLoggedIn: Boolean = false,
    val postingAdInProgress: Boolean = false,
    val postedAd: Advertisement? = null,
    val errorMessage: String? = null
) {
    val pageCount: Int = 5

    val petProfileMandatoryFieldsFilled: Boolean = adType != null
            && pictures.isNotEmpty()
            && petSize != null
            && petColors.isNotEmpty()
            && coordinates != null
            && addressFromCoordinates != null
}

sealed class AddAdEvent {
    data class OnAdTypeClick(val adType: AdType) : AddAdEvent()
    data class OnAddPictures(val pictures: List<Uri>) : AddAdEvent()
    data class OnPictureDeleteClick(val picture: Uri) : AddAdEvent()
    data class OnPetSaveClick(val petType: PetType, val gender: Gender) : AddAdEvent()
    data class OnPetColorsSaveClick(val petColors: List<PetColor>) : AddAdEvent()
    data class OnPetSizeSaveClick(val petSize: PetSize?) : AddAdEvent()
    data class OnBreedSelect(val breedValue: String) : AddAdEvent()
    data class OnSelectedLocationChange(val location: LatLng?) : AddAdEvent()
    data object OnLocationPermissionGranted : AddAdEvent()
    data class OnDateClick(val date: LocalDate) : AddAdEvent()
    data class OnDescriptionChange(val description: String) : AddAdEvent()
    data object OnNearlyOnLastStep : AddAdEvent()
    data object OnPublishAdClick : AddAdEvent()
    data object ErrorMessageShown : AddAdEvent()
}

const val MAX_PHOTOS_NO = 5
