package com.bereydev.donogi.utils.maps

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.bereydev.donogi.R.string
import com.bereydev.donogi.data.domain.model.Coordinates
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale
import javax.inject.Inject

class GeocoderAddressProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val geocoder = Geocoder(context, Locale.getDefault())

    @OptIn(DelicateCoroutinesApi::class)
    fun getAddress(coordinates: Coordinates): Flow<Address> = callbackFlow {
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                // declare here the geocodeListener, as it requires Android API 33
                geocoder.getFromLocation(coordinates.lat, coordinates.lng, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        this@callbackFlow.trySend(addresses[0])
                        close()
                    }
                    override fun onError(errorMessage: String?) {
                        cancel(CancellationException("Geocoder Error", Exception(errorMessage)))
                    }
                })
            } else {
                // For Android SDK < 33, the addresses list will be still obtained from the getFromLocation() method
                geocoder.getFromLocation(coordinates.lat, coordinates.lng, 1)?.get(0)?.let { address ->
                    this.trySend(address)
                    close()
                } ?: run {
                    cancel(CancellationException("Geocoder Error", Exception("Loaction null")))
                }
            }
        } catch (e: Throwable) {
            cancel(CancellationException("Geocoder Error", e))
        }

        awaitClose {
            if(this.isClosedForSend) close()
        }
    }

    fun prettifyAddress(address: Address) : String {
        return if(address.subLocality == null) {
            context.getString(
                 string.address_street_with_city,
                "${address.thoroughfare} ${address.subThoroughfare}", address.locality
            )
        } else {
            context.getString(
                string.address_street_with_district_and_city,
                "${address.thoroughfare} ${address.subThoroughfare}", address.subLocality, address.locality)
        }
    }
}
