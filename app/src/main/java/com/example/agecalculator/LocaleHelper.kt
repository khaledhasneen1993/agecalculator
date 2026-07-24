package com.example.agecalculator

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import java.util.Locale

/**
 * Wraps a Context with a chosen Locale so every Activity can force Arabic or
 * English regardless of the device's system language. Applied in
 * attachBaseContext() of every activity in this app.
 */
object LocaleHelper {

    private const val PREFS_NAME = "age_calculator_prefs"
    private const val KEY_LANGUAGE = "language"

    fun setLanguage(context: Context, languageCode: String) {
        prefs(context).edit().putString(KEY_LANGUAGE, languageCode).apply()
    }

    fun getLanguage(context: Context): String? =
        prefs(context).getString(KEY_LANGUAGE, null)

    fun wrap(context: Context): Context {
        val languageCode = getLanguage(context) ?: return context
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val config = context.resources.configuration
        config.setLocale(locale)
        config.setLayoutDirection(locale)

        return context.createConfigurationContext(config)
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
