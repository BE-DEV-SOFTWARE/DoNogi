package com.bereydev.donogi.data.repository

import android.content.Context
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompletePrediction
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.model.PlaceTypes
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class GooglePlacesRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val coroutineDispatcher: CoroutineDispatcherHolder,
){
    private val placesClient: PlacesClient = Places.createClient(context)

    suspend fun getAddressPredictions(
        sessionToken: AutocompleteSessionToken = AutocompleteSessionToken.newInstance(),
        inputString: String,
        location: LatLng? = null
    ) = suspendCoroutine<List<AutocompletePrediction>> {
        placesClient.findAutocompletePredictions(
            FindAutocompletePredictionsRequest.builder()
                .setOrigin(location)
                // Call either setLocationBias() OR setLocationRestriction().
                // .setLocationBias(bounds)
                // .setLocationRestriction(bounds)
                .setCountries("PL")
                .setTypesFilter(listOf(PlaceTypes.ADDRESS))
                .setSessionToken(sessionToken)
                .setQuery(inputString)
                .build()
        ).addOnCompleteListener { completedTask ->
            if (completedTask.exception != null) {
                Timber.e(completedTask.exception?.stackTraceToString().orEmpty())
                it.resume(listOf())
            } else {
                it.resume(completedTask.result.autocompletePredictions)
            }
        }
    }

    suspend fun getLatLngFromPlaceId(
        sessionToken: AutocompleteSessionToken = AutocompleteSessionToken.newInstance(),
        placeId: String
    ) = suspendCoroutine {
        placesClient.fetchPlace(
            FetchPlaceRequest.builder(
                placeId,
                listOf(Place.Field.LAT_LNG)
            ).setSessionToken(sessionToken).build()
        ).addOnCompleteListener { completedTask ->
            if (completedTask.exception != null) {
                Timber.e(completedTask.exception?.stackTraceToString().orEmpty())
                it.resume(null)
            } else {
                it.resume(completedTask.result.place.latLng)
            }
        }
    }
}
