package com.bereydev.donogi.data.storage

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenHandler @Inject constructor(
    private val dataSource: StorageDataSource
) {
    private var cachedToken: String? = null
    private var refreshToken: String? = null

    suspend fun updateToken(token: String, refreshToken: String) {
        cachedToken = token
        dataSource.putString(PREF_KEY_TOKEN, token)
        dataSource.putString(PREF_KEY_REFRESH_TOKEN, refreshToken)
    }

    fun getToken(): String? {
        return cachedToken ?: dataSource.getString(PREF_KEY_TOKEN, null)
    }

    fun getRefreshToken(): String? {
        return refreshToken ?: dataSource.getString(PREF_KEY_REFRESH_TOKEN, null)
    }

    private companion object {
        private const val PREF_KEY_TOKEN = "userTokenKey"
        private const val PREF_KEY_REFRESH_TOKEN = "userRefreshTokenKey"
    }
}
