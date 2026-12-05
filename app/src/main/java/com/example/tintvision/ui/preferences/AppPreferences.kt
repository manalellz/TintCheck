package com.example.tintvision.ui.preferences

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object AppPreferences {
    const val FILE_NAME = "tintvision_prefs"
    const val LANGUAGE = "app_language"
    const val VIOLET_NEON_THEME = "violet_neon_theme"
    const val NOTIFICATIONS_ENABLED = "notifications_enabled"
}

object AppLocale {
    fun wrap(context: Context): Context {
        val language = context.getSharedPreferences(
            AppPreferences.FILE_NAME,
            Context.MODE_PRIVATE
        ).getString(AppPreferences.LANGUAGE, "en") ?: "en"

        val locale = Locale.forLanguageTag(language)
        Locale.setDefault(locale)
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }
}
