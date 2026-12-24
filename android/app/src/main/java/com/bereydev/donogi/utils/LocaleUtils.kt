package com.bereydev.donogi.utils

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import java.util.Locale

class LocaleUtils(base: Context) : ContextWrapper(base) {

    companion object {

        var resourceLocale: Locale? = null
            private set

        fun updateLocale(c: Context, localeToSwitchTo: Locale): ContextWrapper {
            resourceLocale = localeToSwitchTo
            var context = c
            val resources: Resources = context.resources
            val configuration: Configuration = resources.configuration
            val localeList = LocaleList(localeToSwitchTo)
            LocaleList.setDefault(localeList)
            configuration.setLocales(localeList)
            context = context.createConfigurationContext(configuration)
            return LocaleUtils(context)
        }
    }
}

object LocaleHelper {
    fun defaultLocale() = LOCALE_PL

    val LOCALE_EN = Locale("en")
    val LOCALE_PL = Locale("pl")
}
