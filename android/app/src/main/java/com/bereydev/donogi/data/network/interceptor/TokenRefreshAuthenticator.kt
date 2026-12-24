package com.bereydev.donogi.data.network.interceptor

import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.data.network.model.auth.RefreshTokenRequest
import com.bereydev.donogi.data.storage.TokenHandler
import com.bereydev.donogi.di.AppModule
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import timber.log.Timber
import javax.inject.Inject

class TokenRefreshAuthenticator @Inject constructor(
    private val tokenHandler: TokenHandler,
    @AppModule.BaseDoNogiApi private val doNogiApi: DoNogiApi
) : Authenticator {

    private val Response.responseCount: Int
        get() = generateSequence(this) {
            it.priorResponse
        }.count()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.responseCount > RETRY_COUNT) {
            return null
        }

        synchronized(this) {
            val refreshToken = runBlocking {
                tokenHandler.getRefreshToken()?.takeIf { it.isNotEmpty() }
            } ?: return null // if no refresh token, skip the retry

            return runBlocking {
                runCatching {
                    val newToken = doNogiApi.refreshToken(
                        RefreshTokenRequest(refreshToken)
                    ).checkError()
                    tokenHandler.updateToken(newToken.token, newToken.refreshToken)
                    response.request.newBuilder()
                        .header(HEADER_AUTHORIZATION, "$HEADER_BEARER ${newToken.token}")
                        .build()

                }.onFailure {
                    Timber.e(it, "Failed to refresh token")
                    // tokenHandler.updateToken("", "")
                }.getOrNull()
            }
        }
    }

    private companion object {
        private const val HEADER_AUTHORIZATION = "Authorization"
        private const val HEADER_BEARER = "Bearer"
        private const val RETRY_COUNT = 1
    }
}
