package com.bereydev.donogi.ui.common.screens.map

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.data.domain.model.Coordinates
import com.bereydev.donogi.data.models.SearchedPlace
import com.bereydev.donogi.data.repository.GooglePlacesRepository
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.navigation.ROUTE_ARGUMENT_MAP_LATITUDE
import com.bereydev.donogi.navigation.ROUTE_ARGUMENT_MAP_LONGITUDE
import com.bereydev.donogi.utils.maps.GeocoderAddressProvider
import com.bereydev.donogi.utils.maps.LocationConstants
import com.bereydev.donogi.utils.maps.LocationService
import com.bereydev.donogi.utils.maps.inLocationLimits
import com.bereydev.donogi.utils.suspendRunCatching
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val locationService: LocationService,
    private val geocoderAddressProvider: GeocoderAddressProvider,
    private val googlePlacesRepository: GooglePlacesRepository,
    private val coroutineDispatcherHolder: CoroutineDispatcherHolder
) : ViewModel() {

    private val _state = MutableStateFlow(MapState())
    val state: StateFlow<MapState> = _state.asStateFlow()

    private val eventChannel = Channel<MapViewModelEvent>()
    val events = eventChannel.receiveAsFlow()

    private var addressSearchJob : Job? = null

    init {
        val latitude: String? = savedStateHandle[ROUTE_ARGUMENT_MAP_LATITUDE]
        val longitude: String? = savedStateHandle[ROUTE_ARGUMENT_MAP_LONGITUDE]
        if (latitude != null && longitude != null) {
            _state.update {
                it.copy(
                    selectedLocation = LatLng(latitude.toDouble(), longitude.toDouble())
                )
            }
        }
    }

    fun onEvent(event: MapEvent) {
        when (event) {
            MapEvent.PermissionsGranted -> {
                _state.update {
                    it.copy(arePermissionsRevoked = false)
                }
                viewModelScope.launch {
                    locationService.requestLocationUpdates().collect { location ->
                        _state.update {
                            it.copy(userLocation = location)
                        }
                    }
                }
            }

            is MapEvent.OnLocationChanged -> {
                handleOnLocationChanged(event.location)
            }

            is MapEvent.OnLocationSelected -> {
                handleOnLocationSelected(event.location)
            }

            is MapEvent.OnPlaceSearchTextChange -> {
                handleOnPlaceSearchTextChange(event.text)
            }

            is MapEvent.OnPlaceSearchClick -> {
                handleOnPlaceSearchClick(event.searchedPlace)
            }

            is MapEvent.OnLocationSaveClick -> {
                handleOnLocationSaveClick(event.location)
            }
        }
    }

    private fun handleOnLocationChanged(location: LatLng) {
        if(location.inLocationLimits(LocationConstants.warsawSupportedArea)) {
            _state.update {
                it.copy(
                    newSelectedLocation = location,
                    isLocationInRange = true
                )
            }
        } else {
            _state.update {
                it.copy(
                    isLocationInRange = false,
                    chosenSearchedPlace = null,
                    newSelectedLocation = null,
                    isLoading = false
                )
            }
        }
    }

    private fun handleOnLocationSelected(location: LatLng) {
        _state.update {
            it.copy(isLoading = true)
        }
        if(location.inLocationLimits(LocationConstants.warsawSupportedArea)) {
            _state.update {
                it.copy(
                    newSelectedLocation = location,
                    isLocationInRange = true
                )
            }
            if (addressSearchJob?.isActive == true) addressSearchJob!!.cancel()
            addressSearchJob = viewModelScope.launch {
                suspendRunCatching {
                    val addressName =
                        geocoderAddressProvider.getAddress(Coordinates(location.latitude, location.longitude)).first()
                    val inputString = addressName.thoroughfare?.let {
                        "$it ${addressName.subThoroughfare} ${addressName.locality}"
                    }?: addressName.featureName?.let { "$it ${addressName.subLocality} ${addressName.locality}" }?: ""
                    val placePrediction = googlePlacesRepository.getAddressPredictions(
                        inputString = inputString
                    )
                    _state.update {
                        it.copy(
                            chosenSearchedPlace = placePrediction.first().let { firstPrediction ->
                                Timber.d(firstPrediction.getFullText(null).toString())
                                SearchedPlace(
                                    placeId = firstPrediction.placeId,
                                    placeName = firstPrediction.getFullText(null).toString()
                                )
                            },
                            newSelectedLocation = location,
                            isLoading = false
                        )
                    }
                }.onFailure { throwable ->
                    Timber.e(throwable)
                    _state.update {
                        it.copy(
                            isLoading = false,
                        )
                    }
                }
            }
        } else {
            _state.update {
                it.copy(
                    isLocationInRange = false,
                    chosenSearchedPlace = null,
                    newSelectedLocation = null,
                    isLoading = false
                )
            }
        }
    }

    private fun handleOnPlaceSearchTextChange(text: String) {
        if (text.length < 3) {
            _state.update {
                it.copy(
                    newSearchedLocation = null,
                    placesPredictions = emptyList()
                )
            }
            return
        }
        _state.update {
            it.copy(
                isAddressSearching = true,
                placesPredictions = emptyList()
            )
        }
        viewModelScope.launch {
            suspendRunCatching {
                val result = googlePlacesRepository.getAddressPredictions(inputString = text).map { autocompletePrediction ->
                    SearchedPlace(
                        placeId = autocompletePrediction.placeId,
                        placeName = autocompletePrediction.getFullText(null).toString()
                    )
                }
                _state.update {
                    it.copy(
                        placesPredictions = result,
                        isAddressSearching = false
                    )
                }
            }.onFailure { throwable ->
                Timber.e(throwable)
                _state.update {
                    it.copy(
                        isAddressSearching = false
                    )
                }
            }
        }
    }

    private fun handleOnPlaceSearchClick(searchedPlace: SearchedPlace?) { // TODO: work on when places api enabled
        if (searchedPlace != null) {
            viewModelScope.launch {
                suspendRunCatching {
                    val result = googlePlacesRepository.getLatLngFromPlaceId(placeId = searchedPlace.placeId)
                    _state.update {
                        it.copy(
                            chosenSearchedPlace = searchedPlace,
                            newSearchedLocation = result
                        )
                    }
                }.onFailure { throwable ->
                    Timber.e(throwable)
                }
            }
        } else {
            _state.update {
                it.copy(
                    chosenSearchedPlace = null,
                    newSelectedLocation = null
                )
            }
        }
    }

    private fun handleOnLocationSaveClick(location: LatLng) {
        _state.update {
            it.copy(isLoading = true)
        }
        if(location.inLocationLimits(LocationConstants.warsawSupportedArea)) {
            viewModelScope.launch {
                withContext(coroutineDispatcherHolder.Main.immediate) {
                    eventChannel.send(MapViewModelEvent.LocationSaved(location))
                }
            }
        } else {
            _state.update {
                it.copy(
                    isLocationInRange = false,
                    chosenSearchedPlace = null,
                    newSelectedLocation = null,
                    isLoading = false
                )
            }
        }
    }
}

data class MapState(
    val isLoading: Boolean = false,
    val isAddressSearching: Boolean = false,
    val isError: Boolean = false,
    val userLocation: LatLng? = null,
    val arePermissionsRevoked: Boolean = false,
    val placesPredictions: List<SearchedPlace> = emptyList(),
    val selectedLocation: LatLng? = null,
    val chosenSearchedPlace: SearchedPlace? = null,
    val newSelectedLocation: LatLng? = null,
    val newSearchedLocation: LatLng? = null,
    val isLocationInRange: Boolean = true
) {

    val supportedArea = listOf(
        LocationConstants.warsawSupportedArea.topLeft,
        LocationConstants.warsawSupportedArea.bottomLeft,
        LocationConstants.warsawSupportedArea.bottomRight,
        LocationConstants.warsawSupportedArea.topRight
    )
}

sealed interface MapEvent {
    data object PermissionsGranted : MapEvent
    data class OnLocationChanged(val location: LatLng) : MapEvent
    data class OnLocationSelected(val location: LatLng) : MapEvent
    data class OnPlaceSearchTextChange(val text: String) : MapEvent
    data class OnPlaceSearchClick(val searchedPlace: SearchedPlace?) : MapEvent
    data class OnLocationSaveClick(val location: LatLng) : MapEvent
}

sealed interface MapViewModelEvent {
    //data object WrongAddress : MapViewModelEvent
    data class LocationSaved(val location: LatLng) : MapViewModelEvent
}