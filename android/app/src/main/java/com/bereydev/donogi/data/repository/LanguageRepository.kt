package com.bereydev.donogi.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import com.bereydev.donogi.data.domain.mapper.LanguagesMapper
import com.bereydev.donogi.data.domain.model.LanguageModel
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkSuccess
import com.bereydev.donogi.data.network.model.UpdateUserDto
import com.bereydev.donogi.data.storage.TokenHandler
import com.bereydev.donogi.di.AppModule
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import com.bereydev.donogi.utils.LocaleHelper
import com.bereydev.donogi.utils.LocaleUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

class LanguageRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val languagesMapper: LanguagesMapper,
    private val sharedPreferences: SharedPreferences,
    @AppModule.FullDoNogiApi private val doNogiApi: DoNogiApi,
    private val tokenHandler: TokenHandler,
    private val dispatcherHolder: CoroutineDispatcherHolder
) {

    private val supportedLocales by lazy {
        listOf(
            LocaleHelper.LOCALE_EN,
            LocaleHelper.LOCALE_PL
        )
    }

    private val defaultLocale by lazy {
        LocaleHelper.defaultLocale()
    }

    /** Saves the language in the account, so the API and the emails use it too */
    suspend fun updateUserLanguage(language: String) = withContext(dispatcherHolder.IO) {
        if (!tokenHandler.getToken().isNullOrEmpty()) {
            doNogiApi.updateUser(UpdateUserDto(language = language.uppercase())).checkSuccess()
        }
    }

    suspend fun getLanguages(): List<LanguageModel> = withContext(dispatcherHolder.IO) {
        val currentLocale = getCurrentLocale()
        languagesMapper.map(supportedLocales, currentLocale)
    }

    suspend fun getCurrentLocale(): Locale {
        return withContext(dispatcherHolder.IO) {
            sharedPreferences.getString(PREF_KEY_APP_LANGUAGE, null)?.let { localeString ->
                convertStringToLocale(localeString).also { setLocale(it) }
            } ?: computeAndSaveLocale()
        }
    }

    suspend fun getCurrentContextWithLocale(): Context {
        return withContext(dispatcherHolder.IO) {
            context.createConfigurationContext(Configuration(context.resources.configuration)).apply {
                setLocale(sharedPreferences.getString(PREF_KEY_APP_LANGUAGE, null)?.let { localeString ->
                    convertStringToLocale(localeString).also { setLocale(it) }
                } ?: computeAndSaveLocale())
            }
        }
    }

    private fun convertStringToLocale(locale: String): Locale? {
        for (element in supportedLocales) {
            if (locale == element.toString()) {
                return element
            }
        }
        return null
    }

    suspend fun setAppLocale(locale: Locale) {
//        updateUserLanguage(locale.language)
        withContext(dispatcherHolder.IO) {
            sharedPreferences.edit().putString(PREF_KEY_APP_LANGUAGE, locale.language).commit()
        }
        withContext(dispatcherHolder.Main) {
            setLocale(locale)
        }
    }

    private fun setLocale(locale: Locale?) {
        if (locale == null) {
            return
        }
        Locale.setDefault(locale)
        LocaleUtils.updateLocale(context, locale)
    }

    private fun computeAndSaveLocale(): Locale {
        val defLocale = Locale.getDefault()
        // check only device language
        var locale = supportedLocales.firstOrNull { it.language == defLocale.language }

        if (locale == null) {
            locale = defaultLocale
        }
        setLocale(locale)
        return locale
    }

    companion object {
        const val PREF_KEY_APP_LANGUAGE = "app_language"
    }
}
