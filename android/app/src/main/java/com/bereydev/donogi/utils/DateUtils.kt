package com.bereydev.donogi.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun LocalDate.formatToString(
    pattern: String = "EEEE, MMMM d, yyyy",
    locale: Locale = Locale.ENGLISH
) : String {
    val formatter = DateTimeFormatter.ofPattern(pattern, locale)
    return this.format(formatter)
}
