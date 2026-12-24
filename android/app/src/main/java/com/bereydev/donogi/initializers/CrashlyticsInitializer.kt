package com.bereydev.donogi.initializers

import android.content.Context
import androidx.startup.Initializer
import com.bereydev.donogi.logging.isCrashlyticsEnabled
import com.google.firebase.crashlytics.FirebaseCrashlytics

class CrashlyticsInitializer: Initializer<FirebaseCrashlytics> {

    override fun create(context: Context): FirebaseCrashlytics {
        val firebaseCrashlyticsInstance = FirebaseCrashlytics.getInstance()
        if(isCrashlyticsEnabled()) {
            firebaseCrashlyticsInstance.setCrashlyticsCollectionEnabled(true)
        } else {
            firebaseCrashlyticsInstance.setCrashlyticsCollectionEnabled(false)
        }
        return firebaseCrashlyticsInstance
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return emptyList()
    }
}
