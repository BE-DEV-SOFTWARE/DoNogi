package com.bereydev.donogi.ui.profile

import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.LanguageModel
import com.bereydev.donogi.utils.LocaleHelper
import java.util.Locale

fun LanguageModel.toUiModel(): LanguageUiModel {
    return LanguageUiModel(
        languageName = languageName,
        flagRes = getFlagForLocale(locale),
        locale = locale
    )
}

fun List<LanguageModel>.toUiModel(): List<LanguageUiModel> {
    return map {
        it.toUiModel()
    }
}

private fun getFlagForLocale(locale: Locale): Int {
    return when (locale) {
        LocaleHelper.LOCALE_PL -> R.drawable.flag_pl_regular
        LocaleHelper.LOCALE_EN -> R.drawable.flag_gb_regular
        else -> R.drawable.flag_gb_regular
    }
}
