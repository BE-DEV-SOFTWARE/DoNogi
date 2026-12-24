package com.bereydev.donogi.data.repository

import com.bereydev.donogi.data.storage.StorageDataSource
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConsentRepository @Inject constructor(
    private val storageDataSource: StorageDataSource
) {
    suspend fun optNotifications(optIn: Boolean) {
        storageDataSource.putBoolean(PREFS_KEY_NOTIFICATIONS_OPT_IN, optIn)
    }

    suspend fun optEmail(optIn: Boolean) {
        storageDataSource.putBoolean(PREFS_KEY_EMAIL_OPT_IN, optIn)
    }

    fun isNotificationsOptIn(): Boolean {
        return storageDataSource.getBoolean(PREFS_KEY_NOTIFICATIONS_OPT_IN, DEFAULT_CONSENT_VALUE)
    }

    fun isEmailOptIn(): Boolean {
        return storageDataSource.getBoolean(PREFS_KEY_EMAIL_OPT_IN, DEFAULT_CONSENT_VALUE)
    }

    fun optInCrashlytics(optIn: Boolean) {
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(optIn)
    }

    private companion object {
        const val DEFAULT_CONSENT_VALUE = false
        const val PREFS_KEY_EMAIL_OPT_IN = "emailOptIn"
        const val PREFS_KEY_NOTIFICATIONS_OPT_IN = "notificationsOptIn"
    }
}
