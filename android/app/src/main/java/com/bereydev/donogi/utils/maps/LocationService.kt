package com.bereydev.donogi.utils.maps

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import timber.log.Timber
import javax.inject.Inject

class LocationService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationClient: FusedLocationProviderClient
) {
    @SuppressLint("MissingPermission")
    fun requestLocationUpdates(): Flow<LatLng?> = callbackFlow {

        if (!context.hasLocationPermission()) {
            Timber.d("LocationService !context.hasLocationPermission()")
            trySend(null)
            cancel()
        }

        val request = LocationRequest.Builder(10000L)
            .setIntervalMillis(2000L)
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY )
            .build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.locations.lastOrNull()?.let {
                    trySend(LatLng(it.latitude, it.longitude))
                }
            }
        }
        locationClient.requestLocationUpdates(
            request,
            locationCallback,
            Looper.getMainLooper()
        )

        awaitClose {
            locationClient.removeLocationUpdates(locationCallback)
        }
    }
}

fun Context.hasLocationPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}

fun LatLng.inLocationLimits(supportedArea: SupportedArea): Boolean {
    val lat = this.latitude
    val lon = this.longitude

    // Check if the selected coordinates are within the supported area
    return (supportedArea.bottomLeft.latitude <= lat && lat <= supportedArea.topLeft.latitude
            && supportedArea.bottomLeft.longitude <= lon && lon <= supportedArea.bottomRight.longitude)
}

object LocationConstants {
    val locationPermissions = listOf(
        //Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    val defaultLatLng = LatLng(52.22870117350367, 20.998463484654103)

    val selectedLocationZoom = 17f
    val notSelectedLocationZoom = 13f

    val warsawSupportedArea = SupportedArea(
        topRight = LatLng(52.3731,21.2747),
        bottomRight = LatLng(52.0951,21.2747),
        topLeft = LatLng(52.3731,20.8421),
        bottomLeft = LatLng(52.0951,20.8421)
    )
}

data class SupportedArea(
    val topRight: LatLng,
    val bottomRight: LatLng,
    val topLeft: LatLng,
    val bottomLeft: LatLng
)
