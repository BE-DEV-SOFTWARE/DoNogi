package com.bereydev.donogi.data.domain.mapper

import com.bereydev.donogi.data.domain.model.LanguageModel
import java.util.Locale
import javax.inject.Inject

class LanguagesMapper @Inject constructor() {
    fun map(localConfig: List<Locale>, currentLocale: Locale): List<LanguageModel> {
        val currentCountryName = getLanguageName(locale = currentLocale, inLocale = currentLocale)
        return localConfig.map { locale ->
            val countryName = getLanguageName(locale = locale, inLocale = currentLocale)
            mapLanguage(
                languageName = countryName,
                locale = locale,
                isCurrent = countryName == currentCountryName
            )
        }.sortedBy { it.languageName }
    }

    private fun mapLanguage(languageName: String, locale: Locale, isCurrent: Boolean) =
        LanguageModel(
            languageName = languageName,
            locale = locale,
            isCurrent = isCurrent
        )

    private fun getLanguageName(locale: Locale, inLocale: Locale) = locale.getDisplayLanguage(inLocale)
}
