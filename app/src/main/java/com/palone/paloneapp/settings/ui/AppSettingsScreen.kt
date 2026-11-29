package com.palone.paloneapp.ui.screens

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavHostController
import com.palone.paloneapp.R
import com.palone.paloneapp.data.ScreensProperties
import com.palone.paloneapp.data.SettingsRepository
import com.palone.paloneapp.data.onboarding.OnboardingPrefs
import com.palone.paloneapp.settings.data.ThemeSettingsRepository
import com.palone.paloneapp.settings.ui.AppLinks
import com.palone.paloneapp.settings.ui.components.*
import com.palone.paloneapp.utils.locale.LocaleHelper
import kotlinx.coroutines.launch

private val openSourceLibraries = listOf(
    "AndroidX, Jetpack Compose" to "Apache License 2.0",
    "Kotlin, kotlinx.coroutines, kotlinx-datetime" to "Apache License 2.0",
    "Accompanist" to "Apache License 2.0",
    "Retrofit, OkHttp" to "Apache License 2.0",
    "Moshi, Gson" to "Apache License 2.0",
    "Skydoves ColorPicker, Landscapist" to "Apache License 2.0",
    "GoDaddy Compose Color Picker" to "MIT License",
    "Kalendar (himanshoe)" to "Apache License 2.0",
    "Firebase (Google)" to "Apache License 2.0 / Firebase Terms"
)

@Composable
fun AppSettingsScreen(navHostController: NavHostController) {
    val context = LocalContext.current
    val colors = MaterialTheme.colors
    val scope = rememberCoroutineScope()
    val repo = remember { SettingsRepository(context) }

    SideEffect {
        val window = (context as Activity).window
        window.navigationBarColor = colors.background.toArgb()
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars =
            colors.isLight
    }

    val notifZastepstwa by repo.notifZastepstwa.collectAsState(initial = true)
    val notifPlan by repo.notifPlan.collectAsState(initial = true)
    val notifLekcja by repo.notifLekcja.collectAsState(initial = true)

    var systemNotifEnabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                systemNotifEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeEditor by remember { mutableStateOf(false) }
    var showDataInfo by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    var showLegal by remember { mutableStateOf(false) }

    val currentLanguage = remember { LocaleHelper.currentLanguage(context) }
    val systemLanguage = remember { LocaleHelper.systemLanguage() }
    val languageName: (String) -> String = { code ->
        if (code == "pl") context.getString(R.string.onb_language_pl)
        else context.getString(R.string.onb_language_en)
    }
    val version = remember { appVersionText(context) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .statusBarsPadding(),
        backgroundColor = colors.background,
        topBar = {
            Card(
                backgroundColor = colors.surface,
                contentColor = colors.onBackground,
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .height(50.dp)
                    .fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    IconButton(
                        onClick = { navHostController.popBackStack() },
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(Icons.Default.KeyboardArrowLeft, stringResource(R.string.set_back))
                    }
                    Text(
                        text = stringResource(R.string.set_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 15.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // ---------- POWIADOMIENIA ----------
            SettingsSection(title = stringResource(R.string.set_section_notifications)) {
                SettingsSwitchRow(
                    icon = Icons.Default.SwapHoriz,
                    title = stringResource(R.string.set_notif_substitutions),
                    subtitle = stringResource(R.string.set_notif_substitutions_desc),
                    checked = notifZastepstwa,
                    onCheckedChange = { scope.launch { repo.setNotifZastepstwa(it) } }
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Default.Event,
                    title = stringResource(R.string.set_notif_timetable),
                    subtitle = stringResource(R.string.set_notif_timetable_desc),
                    checked = notifPlan,
                    onCheckedChange = { scope.launch { repo.setNotifPlan(it) } }
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Default.Schedule,
                    title = stringResource(R.string.set_notif_lesson),
                    subtitle = stringResource(R.string.set_notif_lesson_desc),
                    checked = notifLekcja,
                    onCheckedChange = { scope.launch { repo.setNotifLekcja(it) } }
                )
                SettingsDivider()
                SettingsRow(
                    icon = if (systemNotifEnabled) Icons.Default.NotificationsActive
                    else Icons.Default.NotificationsOff,
                    title = stringResource(R.string.set_notif_system),
                    subtitle = stringResource(
                        if (systemNotifEnabled) R.string.set_notif_system_on
                        else R.string.set_notif_system_off
                    ),
                    onClick = { openAppNotificationSettings(context) }
                )
            }

            // ---------- WYGLĄD I JĘZYK ----------
            SettingsSection(title = stringResource(R.string.set_section_look)) {
                SettingsRow(
                    icon = Icons.Default.Language,
                    title = stringResource(R.string.set_language),
                    subtitle = languageName(currentLanguage),
                    onClick = { showLanguageDialog = true }
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Default.Palette,
                    title = stringResource(R.string.set_accent),
                    subtitle = stringResource(R.string.set_accent_desc),
                    onClick = { showThemeEditor = true },
                    trailing = {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(colors.surface)
                        )
                    }
                )
            }

            // ---------- KONFIGURACJA ----------
            SettingsSection(title = stringResource(R.string.set_section_setup)) {
                SettingsRow(
                    icon = Icons.Default.Replay,
                    title = stringResource(R.string.settings_run_onboarding),
                    subtitle = stringResource(R.string.set_setup_desc),
                    onClick = { navHostController.navigate(ScreensProperties.OnboardingScreen.route) }
                )
            }

            // ---------- O APLIKACJI ----------
            SettingsSection(title = stringResource(R.string.set_section_about)) {
                SettingsRow(
                    icon = Icons.Default.Info,
                    title = stringResource(R.string.set_version),
                    subtitle = version
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Default.PrivacyTip,
                    title = stringResource(R.string.set_privacy_policy),
                    subtitle = stringResource(R.string.set_privacy_policy_desc),
                    onClick = { openUrl(context, AppLinks.PRIVACY_POLICY_URL) }
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Default.Lock,
                    title = stringResource(R.string.set_data_info),
                    subtitle = stringResource(R.string.set_data_info_desc),
                    onClick = { showDataInfo = true }
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Default.Description,
                    title = stringResource(R.string.set_licenses),
                    onClick = { showLicenses = true }
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Default.Gavel,
                    title = stringResource(R.string.set_legal),
                    onClick = { showLegal = true }
                )
            }

            // ---------- WSPARCIE ----------
            SettingsSection(title = stringResource(R.string.set_section_support)) {
                SettingsRow(
                    icon = Icons.Default.Star,
                    title = stringResource(R.string.set_rate),
                    onClick = { openPlayStorePage(context) }
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Default.BugReport,
                    title = stringResource(R.string.set_report),
                    subtitle = stringResource(R.string.set_report_desc),
                    onClick = {
                        sendEmail(
                            context,
                            AppLinks.CONTACT_EMAIL,
                            context.getString(R.string.set_report_subject),
                            context.getString(
                                R.string.set_report_body,
                                version,
                                "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                                "${Build.MANUFACTURER} ${Build.MODEL}"
                            )
                        )
                    }
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Default.Email,
                    title = stringResource(R.string.set_contact),
                    subtitle = AppLinks.CONTACT_EMAIL,
                    onClick = {
                        sendEmail(context, AppLinks.CONTACT_EMAIL, context.getString(R.string.app_name))
                    }
                )
                SettingsDivider()
                SettingsRow(
                    icon = Icons.Default.Favorite,
                    title = stringResource(R.string.set_donate),
                    onClick = { openUrl(context, AppLinks.DONATE_URL) }
                )
            }

            Text(
                text = stringResource(R.string.set_footer, version),
                fontSize = 13.sp,
                color = colors.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }
    }

    // ---------- OKNA ----------
    if (showLanguageDialog) {
        val selectLanguage: (String) -> Unit = { code ->
            showLanguageDialog = false
            OnboardingPrefs.setLanguage(context, code)
            // przeładowanie Activity, żeby teksty od razu zmieniły język
            if (LocaleHelper.currentLanguage(context) != code) (context as Activity).recreate()
        }
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            backgroundColor = colors.background,
            contentColor = colors.secondary,
            title = { Text(stringResource(R.string.set_language), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    LocaleHelper.supportedLanguages.forEach { code ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable { selectLanguage(code) }
                        ) {
                            RadioButton(
                                selected = code == currentLanguage,
                                onClick = { selectLanguage(code) },
                                colors = RadioButtonDefaults.colors(selectedColor = colors.surface)
                            )
                            Text(text = languageName(code), fontSize = 17.sp)
                            if (code == systemLanguage) {
                                Text(
                                    text = "  ·  " + stringResource(R.string.onb_language_system_hint),
                                    fontSize = 14.sp,
                                    color = colors.primary
                                )
                            }
                        }
                    }
                    Text(
                        text = stringResource(R.string.set_language_hint),
                        fontSize = 13.sp,
                        color = colors.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.set_close), color = colors.surface)
                }
            }
        )
    }

    if (showThemeEditor) {
        ThemeEditorDialog(
            initialColor = colors.surface,
            onDismissRequest = { showThemeEditor = false },
            onColorChanged = { newColor ->
                scope.launch { ThemeSettingsRepository(context).setSurfaceColor(newColor) }
            },
            onReset = {
                scope.launch { ThemeSettingsRepository(context).resetSurfaceColor() }
                showThemeEditor = false
            }
        )
    }

    if (showDataInfo) {
        InfoDialog(
            title = stringResource(R.string.set_data_info),
            onDismiss = { showDataInfo = false }
        ) { Text(text = stringResource(R.string.set_data_text), fontSize = 15.sp) }
    }

    if (showLegal) {
        InfoDialog(
            title = stringResource(R.string.set_legal),
            onDismiss = { showLegal = false }
        ) { Text(text = stringResource(R.string.set_legal_text), fontSize = 15.sp) }
    }

    if (showLicenses) {
        InfoDialog(
            title = stringResource(R.string.set_licenses),
            onDismiss = { showLicenses = false }
        ) {
            Text(text = stringResource(R.string.set_licenses_intro), fontSize = 15.sp)
            Spacer(modifier = Modifier.height(10.dp))
            openSourceLibraries.forEach { (name, license) ->
                Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = license,
                    fontSize = 13.sp,
                    color = colors.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}