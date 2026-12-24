package com.bereydev.donogi.initializers

import android.content.Context
import androidx.startup.Initializer
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.logging.CrashlyticsTree
import com.bereydev.donogi.logging.DebugTree
import com.bereydev.donogi.logging.isCrashlyticsEnabled
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

class TimberInitializer : Initializer<Unit> {

    override fun create(context: Context) {
        if(BuildConfig.DEBUG) {
            Timber.plant(DebugTree())
            Timber.d("Timber initialized")
        }
        if (isCrashlyticsEnabled()) {
            Timber.plant(CrashlyticsTree(FirebaseCrashlytics.getInstance()))
        }
    }



    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(CrashlyticsInitializer::class.java)
    }
}
