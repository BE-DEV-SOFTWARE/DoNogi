package com.bereydev.donogi.data.repository

import com.bereydev.donogi.data.DeviceInfoProvider
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.data.network.model.CreateUserRequestDto
import com.bereydev.donogi.data.network.model.auth.LoginRequest
import com.bereydev.donogi.data.network.model.auth.LoginResponse
import com.bereydev.donogi.data.network.model.auth.RegisterRequest
import com.bereydev.donogi.data.network.model.auth.RegisterResponse
import com.bereydev.donogi.data.storage.TokenHandler
import com.bereydev.donogi.di.AppModule
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

class AuthRepository @Inject constructor(
    @AppModule.FullDoNogiApi private val api: DoNogiApi,
    private val tokenHandler: TokenHandler,
    private val deviceInfoProvider: DeviceInfoProvider,
    private val coroutineDispatcher: CoroutineDispatcherHolder,
    private val languageRepository: LanguageRepository
) {
    suspend fun loginWithEmail(
        email: String,
        // BE shouldn't we send hashed password instead? sniffing xd
        password: String
    ): LoginResponse = withContext(coroutineDispatcher.IO) {
        val result = api.loginWithEmail(
            LoginRequest(
                email = email,
                password = password,
                deviceId = deviceInfoProvider.deviceInfo.deviceId,
            )
        ).checkError()
        tokenHandler.updateToken(result.token, result.refreshToken)
        result
    }

    suspend fun registerWithEmail(
        email: String,
        password: String
    ): RegisterResponse = withContext(coroutineDispatcher.IO) {
        val result = api.registerWithEmail(
            RegisterRequest(
                email = email,
                password = password,
                deviceId = deviceInfoProvider.deviceInfo.deviceId,
            )
        ).checkError()
        tokenHandler.updateToken(result.token, result.refreshToken)
        result
    }

    suspend fun loginAnonymous(): LoginResponse? {
        return withContext(coroutineDispatcher.IO) {
            // check if we have token already and do this only if we do not have any token or its empty
            if (tokenHandler.getToken().isNullOrEmpty()) {
                val visitor = api.authCreateUser(
                    CreateUserRequestDto(
                        language = languageRepository.getCurrentLocale().language.uppercase(),
                        // TODO Think about the device id. maybe use same solution as firebase/crashlytisc?
                        deviceId = deviceInfoProvider.deviceInfo.deviceId.ifEmpty { UUID.randomUUID().toString() },
                        osVersion = deviceInfoProvider.deviceInfo.osVersion
                    )
                ).checkError()
                tokenHandler.updateToken(visitor.token, visitor.refreshToken)
                visitor
            } else null
        }
    }

    /**
     * There is an 409 error from coming from BE when we call /visitor with deviceId that already exists.
     * The solution for now is to call instead loginWithEmail with empty email and password.
     * Fixed on BE, left this function to prevent future problems
     */
    suspend fun loginAnonymousSuper(): LoginResponse? {
        return withContext(coroutineDispatcher.IO) {
            if (tokenHandler.getToken().isNullOrEmpty()) {
                val visitor = api.authCreateUser(
                    CreateUserRequestDto(
                        language = languageRepository.getCurrentLocale().language.uppercase(),
                        // TODO Think about the device id. maybe use same solution as firebase/crashlytisc?
                        deviceId = deviceInfoProvider.deviceInfo.deviceId.ifEmpty { UUID.randomUUID().toString() },
                        osVersion = deviceInfoProvider.deviceInfo.osVersion
                    )
                )
                if (visitor.isSuccessful) {
                    val visitorErrorFree = visitor.checkError()
                    tokenHandler.updateToken(visitorErrorFree.token, visitorErrorFree.refreshToken)
                    visitorErrorFree
                } else {
                    loginWithEmail("", "")
                }
            } else null
        }
    }

    suspend fun logout() = withContext(coroutineDispatcher.IO) {
        api.logout()
        tokenHandler.updateToken("", "")
        // If user is able to logout, that means he already had created visitor account.
        loginWithEmail("", "")
    }
}
