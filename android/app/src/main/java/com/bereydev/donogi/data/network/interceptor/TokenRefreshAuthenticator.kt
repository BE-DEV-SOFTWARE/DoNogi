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
            val token = tokenHandler.getToken()?.takeIf { it.isNotEmpty() }
            val refreshToken = tokenHandler.getRefreshToken()?.takeIf { it.isNotEmpty() }
            if (token == null || refreshToken == null) return null

            // Another request already refreshed the token while this one was waiting
            if (response.request.header(HEADER_AUTHORIZATION) != "$HEADER_BEARER $token") {
                return response.request.withToken(token)
            }
            return runBlocking {
                try {
                    val result = doNogiApi.refreshToken(RefreshTokenRequest(refreshToken))
                    if (result.code() == 401 || result.code() == 403) {
                        // The session is over: continue without an account
                        tokenHandler.updateToken("", "")
                        response.request.newBuilder().removeHeader(HEADER_AUTHORIZATION).build()
                    } else {
                        val newToken = result.checkError()
                        tokenHandler.updateToken(newToken.accessToken, newToken.refreshToken)
                        response.request.withToken(newToken.accessToken)
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Failed to refresh token")
                    null
                }
            }
        }
    }

    private fun Request.withToken(token: String) = newBuilder()
        .header(HEADER_AUTHORIZATION, "$HEADER_BEARER $token")
        .build()

    private companion object {
        private const val HEADER_AUTHORIZATION = "Authorization"
        private const val HEADER_BEARER = "Bearer"
        private const val RETRY_COUNT = 1
    }
}
