package com.bereydev.donogi.data.repository

import com.bereydev.donogi.data.domain.mapper.toDomain
import com.bereydev.donogi.data.domain.model.User
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.data.network.model.UpdateUserDto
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
    suspend fun generateUniqueUsername(): String {
        return withContext(coroutineDispatcher.IO) {
            api.generateUniqueUsername().checkError()
        }
    }

    suspend fun updateUser(
        updateUserDto: UpdateUserDto
    ): User {
        return withContext(coroutineDispatcher.IO) {
            api.updateUser(updateUserDto).checkError().toDomain()
        }
    }

    suspend fun fetchUser(): User {
        return withContext(coroutineDispatcher.IO) {
            api.getCurrentUser().checkError().toDomain()
        }
    }

    /**
     * WARNING! After calling this we are forced to only login or not use app.
     * We can no longer call visitor or login with empty email or password, so
     * we must use new device or generate some random deviceId..
     * FIXME DISCUSS THIS WITH BE
     */
    suspend fun deleteUser() {
        return withContext(coroutineDispatcher.IO) {
            api.deleteUser().checkError()
            tokenHandler.updateToken("", "")
        }
    }
}
