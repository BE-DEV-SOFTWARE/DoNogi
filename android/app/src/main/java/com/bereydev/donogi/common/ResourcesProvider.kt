package com.bereydev.donogi.common

import androidx.annotation.StringRes
import com.bereydev.donogi.data.repository.LanguageRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResourcesProvider @Inject constructor(
    private val languageRepository: LanguageRepository
) {
    suspend fun getString(@StringRes stringResId: Int): String {
        return languageRepository.getCurrentContextWithLocale().getString(stringResId)
    }
}
