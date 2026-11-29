package com.palone.paloneapp.data

sealed class ScreensProperties(val route: String, val name: String, val selected: Boolean = false) {
    object SubstitutionsScreen : ScreensProperties("substitutions_screen", "Zastępstwa", true)
    object TimetableScreen : ScreensProperties("timetable_screen", "Plan Lekcji")
    object SettingsScreen : ScreensProperties("settings_screen", "Ustawienia")
    object OnboardingScreen : ScreensProperties("onboarding_screen", "Powitanie")
    object PermissionsScreen : ScreensProperties("permissions_screen", "Uprawnienia")
    object ThemeEditorScreen : ScreensProperties("there_editor_screen", "Edycja Motywu")
}
