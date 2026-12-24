package com.bereydev.donogi.data.domain.model

import java.util.Locale

data class LanguageModel(
    val languageName: String,
    val locale: Locale,
    val isCurrent: Boolean
)
