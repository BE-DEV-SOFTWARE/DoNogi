package com.bereydev.donogi.utils

import java.util.Locale

fun String.capitalizeFirstChar() = this.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }