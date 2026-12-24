package com.bereydev.donogi.data.repository

import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.data.network.checkSuccess
import com.bereydev.donogi.data.network.model.auth.CodeRequest
import com.bereydev.donogi.data.network.model.auth.CodeVerificationRequest
import com.bereydev.donogi.data.storage.TokenHandler
import com.bereydev.donogi.di.AppModule
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthRepository @Inject constructor(
    @AppModule.BaseDoNogiApi private val api: DoNogiApi,
    private val tokenHandler: TokenHandler,
    private val coroutineDispatcher: CoroutineDispatcherHolder,
    private val languageRepository: LanguageRepository
) {

    /** Sends a 6 digit code by email. It works the same to register and to log in. */
    suspend fun requestCode(email: String) = withContext(coroutineDispatcher.IO) {
        api.requestCode(CodeRequest(email = email, language = currentLanguage())).checkSuccess()
    }

    /** Logs in with the code. The account is created the first time. */
    suspend fun logIn(email: String, code: String) = withContext(coroutineDispatcher.IO) {
        val result = api.verifyCode(
            CodeVerificationRequest(email = email, code = code, language = currentLanguage())
        ).checkError()
        tokenHandler.updateToken(result.accessToken, result.refreshToken)
    }

    suspend fun logout() = withContext(coroutineDispatcher.IO) {
        tokenHandler.updateToken("", "")
    }

    private suspend fun currentLanguage() =
        languageRepository.getCurrentLocale().language.uppercase()
}
