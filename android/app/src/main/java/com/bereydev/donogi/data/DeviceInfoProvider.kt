package com.bereydev.donogi.data

import android.content.Context
import android.os.Build
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceInfoProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val deviceInfo by lazy {
        DeviceInfo(
            osVersion = Build.VERSION.RELEASE, // or SDK_INT
            // TODO Think about the device id. maybe use same solution as firebase/crashlytisc or advertising id?
            deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        )
    }
}

data class DeviceInfo(
    val osVersion: String,
    val deviceId: String
)
