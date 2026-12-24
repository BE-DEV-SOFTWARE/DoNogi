package com.bereydev.donogi.data.network.interceptor

import com.bereydev.donogi.data.storage.TokenHandler
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenHandler: TokenHandler
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()

        runBlocking {
            val token = tokenHandler.getToken()
            token?.takeIf { it.isNotEmpty() }?.let { safeToken ->
                requestBuilder.header(HEADER_AUTHORIZATION, "$HEADER_BEARER $safeToken")
            }
        }
        return chain.proceed(requestBuilder.build())
    }

    private companion object {
        private const val HEADER_AUTHORIZATION = "Authorization"
        private const val HEADER_BEARER = "Bearer"
    }
}
