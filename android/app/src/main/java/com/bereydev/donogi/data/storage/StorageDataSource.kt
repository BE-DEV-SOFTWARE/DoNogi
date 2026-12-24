package com.bereydev.donogi.data.storage

import android.content.SharedPreferences
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StorageDataSource @Inject constructor(
    private val dispatcherHolder: CoroutineDispatcherHolder,
    private val sharedPreferences: SharedPreferences
) {
    suspend fun putString(key: String, value: String) {
        withContext(dispatcherHolder.IO) {
            sharedPreferences.edit().putString(key, value).commit()
        }
    }

    suspend fun putBoolean(key: String, value: Boolean) {
        withContext(dispatcherHolder.IO) {
            sharedPreferences.edit().putBoolean(key, value).commit()
        }
    }

    fun getString(key: String, defaultValue: String? = null): String? {
        return sharedPreferences.getString(key, defaultValue)
    }

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return sharedPreferences.getBoolean(key, defaultValue)
    }
}
