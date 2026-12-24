package com.bereydev.donogi.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import com.bereydev.donogi.data.domain.model.AdType
import com.bereydev.donogi.data.domain.model.Advertisement
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.Coordinates
import com.bereydev.donogi.data.domain.model.Filters
import com.bereydev.donogi.data.domain.model.PetColor
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.network.DataLoadingException
import com.bereydev.donogi.data.repository.AdvertisementsRepository
import com.bereydev.donogi.data.repository.AuthRepository
import com.bereydev.donogi.utils.TimeFormatter
import com.bereydev.donogi.utils.maps.GeocoderAddressProvider
import com.bereydev.donogi.utils.maps.LocationService
import com.bereydev.donogi.utils.suspendRunCatching
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val advertisementsRepository: AdvertisementsRepository,
    private val authRepository: AuthRepository,
    private val timeFormatter: TimeFormatter,
    private val geocoderAddressProvider: GeocoderAddressProvider,
    private val locationService: LocationService
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private var filtersSavedBeforeFiltersSheetClose: Boolean = false

    private var lastRefreshTime: MutableStateFlow<Long> = MutableStateFlow(System.currentTimeMillis())
    private val _lastRefreshTime = lastRefreshTime

    private var locationRequestJob: Job? = null

    // The reason of mapping from lastRefreshTime is to force this to refresh
    // Actually query doesn't have any dependance on last refresh time.
    val advertisements = _lastRefreshTime.flatMapLatest { _ ->
        try {
            advertisementsRepository.getAdvertisements(
                breed = _state.value.savedFilters.selectedBreed.value,
                colors = _state.value.savedFilters.selectedColors.map { it.value },
                petSize = _state.value.savedFilters.selectedSize,
                coordinates = _state.value.savedFilters.selectedLocation,
                adType = _state.value.savedFilters.selectedAdType.value,
                petType = _state.value.savedFilters.selectedPetType?.value,
                gender = _state.value.savedFilters.selectedGender
            ).distinctUntilChanged()
                .map { pagedAdvertisements ->
                    _state.update {
                        it.copy(isRefreshing = false)
                    }
                    pagedAdvertisements.map { advertisementItem ->
                        if(advertisementItem is Advertisement) {
                            advertisementItem.copy(
                                creationDate = timeFormatter.getReadableComponentPublishTime(
                                    advertisementItem.creationDate.orEmpty()
                                )
                            )
                        } else advertisementItem
                    }
                }
        } catch (e: DataLoadingException) {
            _state.update {
                it.copy(
                    isRefreshing = false,
                    isError = true
                )
            }
            Timber.e("${e.message}")
            flow {}
        } catch (e: AuthException) {
            _state.update {
                it.copy(
                    isRefreshing = false,
                    isAuthError = true
                )
            }
            Timber.e("${e.message}")
            flow {}
        }
    }.cachedIn(viewModelScope)

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.Init -> init()
            HomeEvent.Refresh -> refresh()
            is HomeEvent.OnLostMyPetClick -> handleLostMyPetClick(event.clickedFromHome)
            is HomeEvent.OnFoundAPetClick -> handleFoundAPetClick(event.clickedFromHome)
            is HomeEvent.OnFilterGenderClick -> handleFilterGenderClick(event.gender)
            is HomeEvent.OnFilterSizeClick -> handleFilterSizeClick(event.size)
            is HomeEvent.OnFilterPetColorsChose -> handleFilterColorClick(event.color)
            is HomeEvent.OnFilterTypeClick -> handleFilterTypeClick(event.type)
            is HomeEvent.OnFilterBreedClick -> handleFilterBreedClick(event.breedValue)
            is HomeEvent.OnFilterLocationChange -> handleFilterLocationClick(event.location)
            HomeEvent.ShowFilterSheet -> handleOnShowFilterSheet()
            HomeEvent.CloseFilterSheet -> handleOnCloseFilterSheet()
            HomeEvent.OnClearAllFiltersClick -> handleOnClearAllFiltersClick()
            HomeEvent.OnSaveFiltersClick -> handleOnSaveFiltersClick()
        }
    }

    private fun init() {
        _state.update {
            it.copy(
                isAuthError = false,
                isError = false
            )
        }
        viewModelScope.launch {
            suspendRunCatching {
                authRepository.loginAnonymousSuper()
                refresh(showIsRefreshing = false)
            }.onFailure {
                if(it is AuthException) {
                    Timber.e("$it")
                    _state.update { it.copy(isAuthError = true) }
                } else {
                    Timber.e("$it")
                    _state.update { it.copy(isError = true) }
                }
            }
        }
    }

    private fun refresh(showIsRefreshing: Boolean = true) {
        if(showIsRefreshing) {
            _state.update {
                it.copy(isRefreshing = true)
            }
        }
        lastRefreshTime.value = System.currentTimeMillis()
    }

    private fun handleLostMyPetClick(clickedFromHome: Boolean) {
        _state.update {
            it.copy(
                savedFilters = state.value.savedFilters.copy(
                    selectedAdType = AdType.FoundAPet
                )
            )
        }
        if(clickedFromHome) {
            saveFiltersAndRefresh()
        }
    }

    private fun handleFoundAPetClick(clickedFromHome: Boolean) {
        _state.update {
            it.copy(
                savedFilters = state.value.savedFilters.copy(
                    selectedAdType = AdType.LostMyPet
                )
            )
        }
        if(clickedFromHome) {
            saveFiltersAndRefresh()
        }
    }

    private fun handleFilterGenderClick(gender: String) {
        _state.update {
            it.copy(
                savedFilters = state.value.savedFilters.copy(
                    selectedGender = gender
                )
            )
        }
    }

    private fun handleFilterSizeClick(size: String) {
        _state.update {
            it.copy(
                savedFilters = state.value.savedFilters.copy(
                    selectedSize = size
                )
            )
        }
    }

    private fun handleFilterColorClick(petColor: PetColor) {
        val currentSelectedColors = state.value.savedFilters.selectedColors.toMutableList()
        if (currentSelectedColors.contains(petColor)) {
            currentSelectedColors.remove(petColor)
        } else {
            currentSelectedColors.add(petColor)
        }
        _state.update {
            it.copy(
                savedFilters = state.value.savedFilters.copy(
                    selectedColors = currentSelectedColors
                )
            )
        }
    }

    private fun handleFilterTypeClick(type: PetType) {
        if(type != _state.value.savedFilters.selectedPetType) {
            _state.update {
                it.copy(
                    savedFilters = state.value.savedFilters.copy(
                        selectedPetType = type,
                        selectedBreed = Breed.noBreed
                    )
                )
            }
        }
    }

    private fun handleFilterBreedClick(breedValue: String) {
        when (_state.value.savedFilters.selectedPetType) {
            PetType.Dog -> Breed.supportedDogBreeds
            PetType.Cat -> Breed.supportedCatBreeds
            else -> emptyList()
        }.find { it.value == breedValue }?.let { breed ->
            _state.update {
                it.copy(
                    savedFilters = state.value.savedFilters.copy(
                        selectedBreed = breed
                    )
                )
            }
        }
    }

    private fun handleFilterLocationClick(location: LatLng) {
        _state.update {
            it.copy(
                savedFilters = state.value.savedFilters.copy(
                    selectedLocation = Coordinates(location.latitude, location.longitude)
                )
            )
        }
        viewModelScope.launch {
            suspendRunCatching {
                val addressFromCoordinates =
                    geocoderAddressProvider.getAddress(Coordinates(location.latitude, location.longitude)).first()
                _state.update {
                    it.copy(
                        savedFilters = state.value.savedFilters.copy(
                            selectedLocation = addressFromCoordinates.let {
                                Coordinates(it.latitude, it.longitude)
                            },
                            selectedAddress = addressFromCoordinates
                        )
                    )
                }
            }.onFailure { error ->
                Timber.e("Failed to update location ${error.message}")
                _state.update {
                    it.copy(
                        isError = true
                    )
                }
            }
        }
    }

    private fun handleOnClearAllFiltersClick() {
        val filtersBeforeClearing = _state.value.savedFilters
        _state.update {
            it.copy(
                filterSheetShown = false,
                savedFilters = Filters.default()
            )
        }
        if (filtersBeforeClearing != Filters.default()) {
            refresh()
        }
    }

    private fun handleOnSaveFiltersClick() {
        filtersSavedBeforeFiltersSheetClose = true
        _state.update { it.copy(temporaryFilters = state.value.savedFilters) }
        refresh()
        Timber.d("Call backend filters here")
    }

    private fun handleOnShowFilterSheet() {
        locationRequestJob?.cancel()
        locationRequestJob = viewModelScope.launch {
            locationService.requestLocationUpdates().collect { location ->
                _state.update {
                    it.copy(userLocation = location)
                }
            }
        }
        _state.update { it.copy(filterSheetShown = true) }
    }

    private fun handleOnCloseFilterSheet() {
        locationRequestJob?.cancel()
        if (!filtersSavedBeforeFiltersSheetClose && state.value.temporaryFilters != state.value.savedFilters) {
            _state.update { it.copy(savedFilters = state.value.temporaryFilters) }
        }
        filtersSavedBeforeFiltersSheetClose = false
        _state.update { it.copy(filterSheetShown = false) }
    }

    private fun saveFiltersAndRefresh() {
        _state.update { it.copy(temporaryFilters = state.value.savedFilters) }
        refresh()
    }
}

data class HomeState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isError: Boolean = false,
    val isAuthError: Boolean = false,
    val isPerfectMatchEmpty: Boolean = false,
    val filterSheetShown: Boolean = false,
    val savedFilters: Filters = Filters.default(),
    val temporaryFilters: Filters = Filters.default(),
    val userLocation: LatLng? = null
)

sealed class HomeEvent {
    data object Init : HomeEvent()
    data object Refresh : HomeEvent()
    data class OnLostMyPetClick(val clickedFromHome: Boolean = false) : HomeEvent()
    data class OnFoundAPetClick(val clickedFromHome: Boolean = false) : HomeEvent()
    data class OnFilterGenderClick(val gender: String) : HomeEvent()
    data class OnFilterSizeClick(val size: String) : HomeEvent()
    data class OnFilterPetColorsChose(val color: PetColor) : HomeEvent()
    data class OnFilterTypeClick(val type: PetType) : HomeEvent()
    data class OnFilterBreedClick(val breedValue: String) : HomeEvent()
    data class OnFilterLocationChange(val location: LatLng) : HomeEvent()
    data object ShowFilterSheet : HomeEvent()
    data object CloseFilterSheet : HomeEvent()
    data object OnClearAllFiltersClick : HomeEvent()
    data object OnSaveFiltersClick : HomeEvent()
}
