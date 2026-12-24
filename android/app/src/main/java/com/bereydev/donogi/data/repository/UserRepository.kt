package com.bereydev.donogi.data.repository

import com.bereydev.donogi.data.domain.mapper.toDomain
import com.bereydev.donogi.data.domain.model.User
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.AuthException
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.data.network.checkSuccess
import com.bereydev.donogi.data.storage.TokenHandler
import com.bereydev.donogi.di.AppModule
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserRepository @Inject constructor(
    @AppModule.FullDoNogiApi private val api: DoNogiApi,
    private val tokenHandler: TokenHandler,
    private val coroutineDispatcher: CoroutineDispatcherHolder
) {
    /** The logged in user, or [User.Guest] */
    suspend fun fetchUser(): User = withContext(coroutineDispatcher.IO) {
        if (tokenHandler.getToken().isNullOrEmpty()) {
            User.Guest
        } else {
            try {
                api.getCurrentUser().checkError().toDomain()
            } catch (e: AuthException) {
                // The session expired and could not be renewed
                User.Guest
            }
        }
    }

    suspend fun deleteUser() = withContext(coroutineDispatcher.IO) {
        api.deleteUser().checkSuccess()
        tokenHandler.updateToken("", "")
    }
}
