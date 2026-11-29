package com.palone.paloneapp.onboarding.ui

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavHostController
import com.palone.paloneapp.R
import com.palone.paloneapp.data.ScreensProperties
import com.palone.paloneapp.data.onboarding.OnboardingPrefs
import com.palone.paloneapp.timetable.domain.GroupCategory
import com.palone.paloneapp.ui.SubstitutionsViewModel
import com.palone.paloneapp.ui.TimetableViewModel
import com.palone.paloneapp.utils.locale.LocaleHelper
import androidx.compose.foundation.background

private val groupNumberRegex = Regex("^(\\d+)\\.?\\s*Grupa$", RegexOption.IGNORE_CASE)

@Composable
fun OnboardingScreen(
    timetableViewModel: TimetableViewModel,
    substitutionsViewModel: SubstitutionsViewModel,
    navHostController: NavHostController
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colors
    val uiState = timetableViewModel.uiState.collectAsState().value

    SideEffect {
        val window = (context as Activity).window
        window.navigationBarColor = colors.background.toArgb()
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars =
            colors.isLight
    }

    val systemLanguage = remember { LocaleHelper.systemLanguage() }
    var language by rememberSaveable {
        mutableStateOf(OnboardingPrefs.getLanguage(context) ?: LocaleHelper.suggestedLanguage())
    }

    val selectedClass = uiState.selectedSchoolClass
    val classEntries = remember(selectedClass, uiState.schoolClassNames) {
        if (selectedClass.isBlank()) emptyList()
        else timetableViewModel.getEntriesForClass(selectedClass)
    }
    val categories = remember(classEntries) {
        GroupCategory.values()
            .map { it to GroupCategory.optionsFor(classEntries, it) }
            .filter { it.second.size >= 2 }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            backgroundColor = colors.surface,
            contentColor = colors.onBackground,
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier
                .statusBarsPadding()
                .height(50.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) { Text(text = "Palone 2.0") }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 15.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.onb_title),
                style = MaterialTheme.typography.h5,
                fontWeight = FontWeight.Bold,
                color = colors.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
            Text(
                text = stringResource(R.string.onb_subtitle),
                color = colors.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // ---------- JĘZYK ----------
            SectionCard(title = stringResource(R.string.onb_language_title)) {
                LocaleHelper.supportedLanguages.forEach { code ->
                    LanguageRow(
                        label = when (code) {
                            "pl" -> stringResource(R.string.onb_language_pl)
                            else -> stringResource(R.string.onb_language_en)
                        },
                        hint = if (code == systemLanguage) stringResource(R.string.onb_language_system_hint) else null,
                        selected = language == code,
                        onClick = {
                            language = code
                            val needsRecreate = LocaleHelper.currentLanguage(context) != code
                            OnboardingPrefs.setLanguage(context, code)
                            if (needsRecreate) (context as Activity).recreate()
                        }
                    )
                }
            }

            SectionCard(title = stringResource(R.string.onb_class_title)) {
                if (uiState.schoolClassNames.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.surface,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(text = stringResource(R.string.onb_class_loading))
                    }
                    Text(
                        text = stringResource(R.string.onb_retry),
                        color = colors.surface,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { timetableViewModel.refreshTimetable() }
                            .padding(vertical = 6.dp)
                    )
                } else {
                    OnboardingDropdown(
                        selectedText = selectedClass.ifBlank {
                            stringResource(R.string.onb_class_placeholder)
                        },
                        options = uiState.schoolClassNames.sorted().map { it to it },
                        onSelect = { timetableViewModel.setSchoolClassQuery(it) }
                    )
                }
            }

            if (categories.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.onb_groups_title),
                    style = MaterialTheme.typography.h6,
                    color = colors.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(text = stringResource(R.string.onb_groups_hint), color = colors.primary)

                categories.forEach { (category, options) ->
                    val selectedKey = uiState.groupSelections[category.id] ?: if (category == GroupCategory.RELIGION) GroupCategory.NONE else GroupCategory.ALL
                    val allLabel = stringResource(R.string.onb_all)
                    val noneLabel = stringResource(R.string.onb_none)
                    val religionLabel = stringResource(R.string.onb_religion)
                    val ethicsLabel = stringResource(R.string.onb_ethics)
                    val germanLabel = stringResource(R.string.onb_lang_german)
                    val russianLabel = stringResource(R.string.onb_lang_russian)
                    val groupWord = stringResource(R.string.onb_group_word)

                    val labelFor: (String) -> String = { key ->
                        when (key) {
                            GroupCategory.ALL -> allLabel
                            GroupCategory.NONE -> noneLabel
                            GroupCategory.RELIGION_KEY -> religionLabel
                            GroupCategory.ETHICS_KEY -> ethicsLabel
                            GroupCategory.GERMAN_KEY -> germanLabel
                            GroupCategory.RUSSIAN_KEY -> russianLabel
                            else -> groupNumberRegex.matchEntire(key.trim())
                                ?.let { "$groupWord ${it.groupValues[1]}" } ?: key
                        }
                    }
                    val teachersByKey = remember(classEntries, category, options) {
                        if (category == GroupCategory.DIVISION) emptyMap()
                        else options.associateWith { GroupCategory.teachersFor(classEntries, category, it) }
                    }
                    val labelWithTeachers: (String) -> String = { key ->
                        val teachers = teachersByKey[key].orEmpty()
                        if (teachers.isEmpty()) labelFor(key)
                        else "${labelFor(key)} (${teachers.joinToString(", ")})"
                    }
                    SectionCard(title = categoryTitle(category)) {
                        OnboardingDropdown(
                            selectedText = labelWithTeachers(selectedKey),
                            options = (if (category == GroupCategory.RELIGION) options
                                    else listOf(GroupCategory.ALL) + options).map { it to labelWithTeachers(it) },
                            onSelect = { timetableViewModel.setGroupSelection(category, it) }
                        )
                    }
                }
            }
            val canContinue = selectedClass.isNotBlank()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!canContinue) {
                    Text(
                        text = stringResource(R.string.onb_pick_class_first),
                        color = colors.primary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Card(
                    backgroundColor = colors.surface,
                    contentColor = colors.onBackground,
                    shape = RoundedCornerShape(100.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .alpha(if (canContinue) 1f else 0.4f)
                        .clickable(enabled = canContinue) {
                            OnboardingPrefs.setLanguage(context, language)
                            navHostController.navigate(ScreensProperties.PermissionsScreen.route)
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.onb_next),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        
    }
}

@Composable
private fun categoryTitle(category: GroupCategory): String = stringResource(
    when (category) {
        GroupCategory.DIVISION -> R.string.onb_cat_division
        GroupCategory.GERMAN_RUSSIAN -> R.string.onb_cat_german_russian
        GroupCategory.ENGLISH -> R.string.onb_cat_english
        GroupCategory.RELIGION -> R.string.onb_cat_religion
    }
)

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        backgroundColor = MaterialTheme.colors.primaryVariant,
        contentColor = MaterialTheme.colors.secondary,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colors.secondary
            )
            content()
        }
    }
}

@Composable
private fun LanguageRow(label: String, hint: String?, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onClick() }
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colors.surface)
        )
        Text(text = label, fontSize = 17.sp)
        if (hint != null) {
            Text(
                text = "  ·  $hint",
                fontSize = 14.sp,
                color = MaterialTheme.colors.primary
            )
        }
    }
}

@Composable
private fun OnboardingDropdown(
    selectedText: String,
    options: List<Pair<String, String>>, // klucz do etykieta
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Card(
            backgroundColor = MaterialTheme.colors.background,
            contentColor = MaterialTheme.colors.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = selectedText, fontSize = 17.sp, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(MaterialTheme.colors.background)
                .fillMaxWidth(0.85f)
                .heightIn(max = 320.dp)
        ) {
            options.forEach { (key, label) ->
                DropdownMenuItem(onClick = {
                    expanded = false
                    onSelect(key)
                }) {
                    Text(text = label, fontSize = 17.sp, color = MaterialTheme.colors.secondary)
                }
            }
        }
    }
}
