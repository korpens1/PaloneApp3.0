package com.palone.paloneapp.timetable.ui

import android.app.Activity
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavHostController
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.palone.paloneapp.data.ScreensProperties
import com.palone.paloneapp.timetable.domain.LessonChangeParser
import com.palone.paloneapp.timetable.ui.components.*
import com.palone.paloneapp.ui.TimetableViewModel
import com.palone.paloneapp.ui.components.DrawerItem
import com.palone.paloneapp.ui.components.MainFloatingActionButton
import com.palone.paloneapp.ui.components.TopBar
import java.util.*

@RequiresApi(Build.VERSION_CODES.N)
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun TimetableScreen(viewModel: TimetableViewModel, navHostController: NavHostController) {
    val context = LocalContext.current
    val colors = MaterialTheme.colors

    SideEffect {
        val window = (context as Activity).window

        window.navigationBarColor = colors.background.toArgb()

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightNavigationBars = colors.isLight
        }
    }
    val shouldShowSchoolClassFilterDialog =
        remember { mutableStateOf(viewModel.uiState.value.selectedSchoolClass == "") }
    val calendarTodayDayOfWeek = remember {
        mutableStateOf(Calendar.getInstance().get(Calendar.DAY_OF_WEEK))
    }
    if (shouldShowSchoolClassFilterDialog.value && viewModel.getAllSchoolClassesNames()
            .isNotEmpty()
    ) ClassFilterDialog(viewModel = viewModel) {
        shouldShowSchoolClassFilterDialog.value = false
    }
    val shouldShowHideGroupDialog = remember { mutableStateOf(false) }
    if (shouldShowHideGroupDialog.value) HideGroupDialog(viewModel = viewModel) {
        shouldShowHideGroupDialog.value = false
    }
    val shouldShowDisplayTeacherTimetableDialog = remember {
        mutableStateOf(false)
    }
    if (shouldShowDisplayTeacherTimetableDialog.value) DisplayTeacherTimetableDialog(viewModel.getRawTimetableList()) {
        shouldShowDisplayTeacherTimetableDialog.value = false
    }
    val shouldShowClassRoomNameTimetableDialog = remember {
        mutableStateOf(false)
    }
    if (shouldShowClassRoomNameTimetableDialog.value) DisplayClassRoomNameTimetableDialog(viewModel.getRawTimetableList()) {
        shouldShowClassRoomNameTimetableDialog.value = false
    }
    Scaffold(
        drawerBackgroundColor = MaterialTheme.colors.background,
        drawerContentColor = MaterialTheme.colors.secondary,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .statusBarsPadding(),
        scaffoldState = viewModel.uiState.collectAsState().value.scaffoldState,
        drawerContent = {
            DrawerItem(
                "Ukryj aktualnie wyświetlane grupy",
                onClick = { shouldShowHideGroupDialog.value = true })
            DrawerItem(title = "Wyszukaj nauczyciela") {
                shouldShowDisplayTeacherTimetableDialog.value = true
            }
            DrawerItem(title = "Wyszukaj po sali lekcyjnej") {
                shouldShowClassRoomNameTimetableDialog.value = true
            }
            DrawerItem(
                title = "Opcje",
                onClick = { navHostController.navigate(ScreensProperties.SettingsScreen.route) })
        },
        topBar = {
            TopBar(viewModel = viewModel) {
                IconButton(onClick = { shouldShowSchoolClassFilterDialog.value = true }) {
                    Icon(Icons.Default.FilterAlt, "Filter")
                }
            }
        },
        floatingActionButton = {
            MainFloatingActionButton(viewModel = viewModel, navHostController = navHostController)
        }) { padding ->
        val uiState = viewModel.uiState.collectAsState().value

        val subjectNames = remember(uiState.selectedSchoolClass, uiState.schoolClassNames) {
            LessonChangeParser.subjectNameMap(
                viewModel.getEntriesForClass(uiState.selectedSchoolClass)
            )
        }
        val lessonEntries =
            remember(uiState.lessonsList, uiState.hiddenGroups, uiState.groupSelections) {
                uiState.lessonsList.associate { lesson ->
                    lesson.lessonNumber to lesson.entries.filter {
                        !uiState.hiddenGroups.contains(it.groupName) && viewModel.isEntryVisible(it)
                    }
                }
            }

        val scrollState = rememberScrollState()
        LaunchedEffect(uiState.selectedDay) { scrollState.scrollTo(0) }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            DayPillSelector(
                selectedDay = uiState.selectedDay,
                onDaySelected = { viewModel.selectDay(it) },
                showGroupFilterIndicator = uiState.hiddenGroups.isNotEmpty(),
                onGroupFilterClick = { shouldShowHideGroupDialog.value = true }
            )

            SwipeRefresh(
                modifier = Modifier.weight(1f),
                state = rememberSwipeRefreshState(isRefreshing = uiState.isLoading),
                onRefresh = { viewModel.refreshTimetable() },
                swipeEnabled = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(uiState.selectedDay) {
                            var total = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { total = 0f },
                                onDragCancel = { total = 0f },
                                onDragEnd = {
                                    val threshold = 80.dp.toPx()
                                    val days = listOf("Pn", "Wt", "Śr", "Czw", "Pi")
                                    val index = days.indexOf(uiState.selectedDay)
                                    if (total <= -threshold && index in 0 until days.lastIndex)
                                        viewModel.selectDay(days[index + 1])
                                    else if (total >= threshold && index > 0)
                                        viewModel.selectDay(days[index - 1])
                                },
                                onHorizontalDrag = { change, amount ->
                                    total += amount
                                    change.consume()
                                }
                            )
                        }
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    uiState.lessonsList.forEach { it2 ->
                        AnimatedContent(
                            targetState = it2,
                            transitionSpec = { scaleIn() with fadeOut() }) { scope ->
                            Row {
                                val data = scope.entries.filter {
                                    !viewModel.uiState.value.hiddenGroups.contains(
                                        it.groupName
                                    ) && viewModel.isEntryVisible(it)
                                }
                                val substitutions =
                                    viewModel.getSubstitutionsForSelectedLesson(scope.lessonNumber)
                                        .collectAsState(
                                            initial = emptyList()
                                        ).value.filter {
                                            data.any { it2 ->
                                                it.subject.contains(
                                                    it2.groupName.replace(".", "")
                                                ) || it2.groupName == "Cała klasa"
                                            }
                                        }//TODO ("Ability to disable this filter because it may break some substitutions in the future")
                                TimetableElement(
                                    data = data,
                                    modifier = Modifier
                                        .padding(start = 12.dp, end = 12.dp, top = 6.dp),
                                    lessonNumber = scope.lessonNumber,
                                    currentLesson = uiState.currentLesson,
                                    todayDayInWeek = calendarTodayDayOfWeek.value,
                                    substitutions = substitutions,
                                    areSubstitutionsForTomorrow = uiState.selectedDay != uiState.todayDate.day_of_week_name,
                                    lessonProgress = uiState.currentLessonProgress,
                                    subjectNames = subjectNames,
                                    lessonEntries = lessonEntries
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(88.dp))
                }
            }
        }
    }
}