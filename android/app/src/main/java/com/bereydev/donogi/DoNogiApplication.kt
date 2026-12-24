package com.bereydev.donogi

import android.app.Application
import com.google.android.libraries.places.api.Places
import com.stripe.android.PaymentConfiguration
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DoNogiApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        //TODO: Initialize with Locale here, and deinitialize and initialize everytime user changes app language
        Places.initializeWithNewPlacesApiEnabled(applicationContext, BuildConfig.MAPS_API_KEY)
        PaymentConfiguration.init(this, publishableKey = BuildConfig.STRIPE_API_KEY)
    }
}