package com.palone.paloneapp.data.onboarding

import android.content.Context

object OnboardingPrefs {
    private const val FILE = "onboarding_prefs"
    private const val KEY_DONE = "onboarding_done"
    private const val KEY_LANGUAGE = "language"

    private fun prefs(context: Context) = 
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun isDone(context: Context): Boolean = prefs(context).getBoolean(KEY_DONE, false)

    fun setDone(context: Context, done: Boolean) {
        prefs(context).edit().putBoolean(KEY_DONE, done).apply()
    }

    fun getLanguage(context: Context): String? = prefs(context).getString(KEY_LANGUAGE, null)

    fun setLanguage(context: Context, language: String) {
        prefs(context).edit().putString(KEY_LANGUAGE, language).apply()
    }
}
