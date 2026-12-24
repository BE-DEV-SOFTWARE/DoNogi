package com.bereydev.donogi.utils.maps

import android.location.Address
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.bereydev.donogi.R

@Composable
fun Address.getPrettyAddress(): String {
    return if(this.subLocality == null) {
        stringResource(
            id = if(this.thoroughfare != null) {
                R.string.address_street_with_city
            } else R.string.address_feature_with_city,
            "${this.thoroughfare?: this.featureName} ${this.subThoroughfare?:""}", this.locality
        )
    } else {
        stringResource(
            id = if(this.thoroughfare != null) {
                R.string.address_street_with_district_and_city
            } else R.string.address_feature_with_district_and_city,
            "${this.thoroughfare?: this.featureName} ${this.subThoroughfare?:""}", this.subLocality, this.locality)
    }
}

@Composable
fun Address.getPrettyAddressStreetName(): String {
    return  stringResource(
        id = R.string.address_street,
        "${this.thoroughfare} ${this.subThoroughfare}"
    )
}
