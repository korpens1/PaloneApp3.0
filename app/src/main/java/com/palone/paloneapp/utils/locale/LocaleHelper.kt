package com.palone.paloneapp.utils.locale

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.core.os.ConfigurationCompat
import com.palone.paloneapp.data.onboarding.OnboardingPrefs
import java.util.Locale

object LocaleHelper {
    val supportedLanguages = listOf("pl", "en")
    private const val FALLBACK = "pl"

    fun systemLanguage(): String = 
        ConfigurationCompat.getLocales(Resources.getSystem().configuration)[0]?.language ?: FALLBACK

    fun suggestedLanguage(): String =
        systemLanguage().takeIf {it in supportedLanguages} ?: FALLBACK

    fun currentLanguage(context: Context): String =
        ConfigurationCompat.getLocales(context.resources.configuration)[0]?.language ?: FALLBACK

    fun wrap(base: Context): Context {
        val language = OnboardingPrefs.getLanguage(base) ?: return base
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}