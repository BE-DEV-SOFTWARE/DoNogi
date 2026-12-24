package com.bereydev.donogi.di

import android.content.Context
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.DoNogiMaintenanceApi
import com.bereydev.donogi.data.network.interceptor.AuthInterceptor
import com.bereydev.donogi.data.network.interceptor.TokenRefreshAuthenticator
import com.google.android.gms.location.LocationServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class BaseIntereceptorOkHttpClient

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class FullInterceptorOkHttpClient

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class BaseDoNogiApi

    @Qualifier
    @Retention(AnnotationRetention.BINARY)
    annotation class FullDoNogiApi

    @Provides
    @FullInterceptorOkHttpClient
    @Singleton
    fun provideFullOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenRefreshAuthenticator: TokenRefreshAuthenticator
    ): OkHttpClient {
        val interceptor = HttpLoggingInterceptor()
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenRefreshAuthenticator)
            .addInterceptor(interceptor)
            .build()
    }

    @Provides
    @BaseIntereceptorOkHttpClient
    @Singleton
    fun provideBaseOkHttpClient(): OkHttpClient {
        val interceptor = HttpLoggingInterceptor()
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        return OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .retryOnConnectionFailure(false)
            .build()
    }

    @Provides
    @Singleton
    @FullDoNogiApi
    fun provideFullDoNogiApi(
        @FullInterceptorOkHttpClient okHttpClient: OkHttpClient
    ): DoNogiApi {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(DoNogiApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDoNogiMaintenanceApi(
        @BaseIntereceptorOkHttpClient okHttpClient: OkHttpClient
    ): DoNogiMaintenanceApi {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.MAINTENANCE_API_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(DoNogiMaintenanceApi::class.java)
    }

    @Provides
    @Singleton
    @BaseDoNogiApi
    fun provideBaseDoNogiApi(
        @BaseIntereceptorOkHttpClient okHttpClient: OkHttpClient
    ): DoNogiApi {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(DoNogiApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(
        @ApplicationContext context: Context
    ) = LocationServices.getFusedLocationProviderClient(context)
}
