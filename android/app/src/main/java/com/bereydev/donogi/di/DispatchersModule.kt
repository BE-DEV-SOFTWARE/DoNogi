package com.bereydev.donogi.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainCoroutineDispatcher
import javax.inject.Inject

interface CoroutineDispatcherHolder {
    val IO: CoroutineDispatcher
    val Default: CoroutineDispatcher
    val Main: MainCoroutineDispatcher
    val Unconfined: CoroutineDispatcher
}

class CoroutineDispatcherHolderImpl @Inject constructor() : CoroutineDispatcherHolder {
    override val IO: CoroutineDispatcher by lazy { Dispatchers.IO }
    override val Default: CoroutineDispatcher by lazy { Dispatchers.Default }
    override val Main: MainCoroutineDispatcher get() = Dispatchers.Main
    override val Unconfined: CoroutineDispatcher by lazy { Dispatchers.Unconfined }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DispatchersModule {
    @Binds
    abstract fun bindDispatchers(coroutineDispatcherHolder: CoroutineDispatcherHolderImpl): CoroutineDispatcherHolder
}
