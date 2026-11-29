package com.palone.paloneapp.onboarding.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.palone.paloneapp.data.onboarding.OnboardingPrefs
import com.palone.paloneapp.ui.SubstitutionsViewModel
import com.palone.paloneapp.ui.TimetableViewModel

private fun areNotificationsEnabled(context: Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled()

private fun openNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.fromParts("package", context.packageName, null))
    }
    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

@Composable
fun PermissionsScreen(
    timetableViewModel: TimetableViewModel,
    substitutionsViewModel: SubstitutionsViewModel,
    navHostController: NavHostController
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colors
    val selectedClass = timetableViewModel.uiState.collectAsState().value.selectedSchoolClass

    SideEffect {
        val window = (context as Activity).window
        window.navigationBarColor = colors.background.toArgb()
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightNavigationBars =
            colors.isLight
    }

    var granted by remember { mutableStateOf(areNotificationsEnabled(context)) }
    var askedBefore by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        granted = areNotificationsEnabled(context)
        askedBefore = true
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) granted = areNotificationsEnabled(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val canShowSystemDialog = Build.VERSION.SDK_INT >= 33 && !askedBefore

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // duża ikona
            Card(
                backgroundColor = colors.surface,
                contentColor = colors.onBackground,
                shape = CircleShape,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(96.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (granted) Icons.Default.NotificationsActive
                        else Icons.Default.NotificationsOff,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Text(
                text = stringResource(R.string.perm_title),
                style = MaterialTheme.typography.h5,
                fontWeight = FontWeight.Bold,
                color = colors.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = stringResource(R.string.perm_subtitle),
                color = colors.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            PermSectionCard(title = stringResource(R.string.perm_why_title)) {
                ReasonRow(
                    icon = Icons.Default.Event,
                    title = stringResource(R.string.perm_reason_changes_title),
                    description = stringResource(R.string.perm_reason_changes_desc)
                )
                ReasonRow(
                    icon = Icons.Default.SwapHoriz,
                    title = stringResource(R.string.perm_reason_subs_title),
                    description = stringResource(R.string.perm_reason_subs_desc)
                )
                ReasonRow(
                    icon = Icons.Default.Schedule,
                    title = stringResource(R.string.perm_reason_lesson_title),
                    description = stringResource(R.string.perm_reason_lesson_desc)
                )
            }

            PermSectionCard(title = stringResource(R.string.perm_status_title)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (granted) Icons.Default.CheckCircle else Icons.Default.Block,
                        contentDescription = null,
                        tint = if (granted) colors.surface else colors.error,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = stringResource(
                            if (granted) R.string.perm_status_granted else R.string.perm_status_denied
                        ),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (!granted) {
                    Text(
                        text = stringResource(
                            if (canShowSystemDialog) R.string.perm_status_denied_hint
                            else R.string.perm_open_settings_hint
                        ),
                        color = colors.primary,
                        fontSize = 15.sp
                    )
                }
            }

            Box(modifier = Modifier.padding(top = 8.dp)) {
                PermPillButton(
                    text = stringResource(
                        when {
                            granted -> R.string.onb_start
                            canShowSystemDialog -> R.string.perm_allow
                            else -> R.string.perm_open_settings
                        }
                    ),
                    onClick = {
                        when {
                            granted -> {
                                val wasDone = OnboardingPrefs.isDone(context)
                                OnboardingPrefs.setDone(context, true)
                                if (wasDone) {
                                    navHostController.navigate(ScreensProperties.TimetableScreen.route) {
                                        popUpTo(ScreensProperties.SubstitutionsScreen.route) {
                                            inclusive = false
                                        }
                                    }
                                } else {
                                    navHostController.navigate(ScreensProperties.TimetableScreen.route) {
                                        popUpTo(ScreensProperties.OnboardingScreen.route) { inclusive = true }
                                    }
                                }
                            }
                            canShowSystemDialog ->
                                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            else -> openNotificationSettings(context)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ReasonRow(icon: ImageVector, title: String, description: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colors.surface,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(26.dp)
        )
        Column {
            Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(text = description, fontSize = 15.sp, color = MaterialTheme.colors.primary)
        }
    }
}

@Composable
private fun PermSectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        backgroundColor = MaterialTheme.colors.primaryVariant,
        contentColor = MaterialTheme.colors.secondary,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
private fun PermPillButton(text: String, onClick: () -> Unit) {
    Card(
        backgroundColor = MaterialTheme.colors.surface,
        contentColor = MaterialTheme.colors.onBackground,
        shape = RoundedCornerShape(100.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}