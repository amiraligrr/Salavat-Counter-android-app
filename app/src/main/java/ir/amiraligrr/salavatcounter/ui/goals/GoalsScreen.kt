package ir.amiraligrr.salavatcounter.ui.goals

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.core.toPersianDigits
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import ir.amiraligrr.salavatcounter.domain.model.GoalProgress
import ir.amiraligrr.salavatcounter.ui.components.DhikrMonogram
import ir.amiraligrr.salavatcounter.ui.components.PageHeader
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.components.SectionHeader
import ir.amiraligrr.salavatcounter.ui.components.TargetPickerDialog
import ir.amiraligrr.salavatcounter.ui.theme.Amiri
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing
import java.util.Calendar
import java.util.Locale

@Composable
fun GoalsScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel: GoalsViewModel = viewModel(factory = GoalsViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    val snackbar = remember { SnackbarHostState() }
    var permissionGranted by remember {
        mutableStateOf(container.notificationHelper.hasNotificationPermission())
    }
    var editingOverall by remember { mutableStateOf(false) }
    var editingDhikr by remember { mutableStateOf<Dhikr?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted && container.notificationHelper.hasNotificationPermission()
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshDay()
        permissionGranted = container.notificationHelper.hasNotificationPermission()
        onPauseOrDispose { }
    }

    LaunchedEffect(Unit) {
        viewModel.saved.collect {
            snackbar.showSnackbar(context.getString(R.string.goals_saved))
        }
    }

    SalavatBackdrop {
        Box(Modifier.fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = LocalSalavatColors.current.gold,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                ) {
                    item {
                        PageHeader(
                            title = stringResource(R.string.goals_title),
                            subtitle = stringResource(R.string.goals_subtitle),
                            onBack = onBack,
                        )
                    }
                    item {
                        StreakSummary(state = state, modifier = Modifier.padding(horizontal = 20.dp))
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                    item { Spacer(Modifier.height(10.dp)) }
                    item {
                        SectionHeader(
                            title = stringResource(R.string.goals_overall_title),
                            subtitle = stringResource(R.string.goals_overall_desc),
                            modifier = Modifier.padding(horizontal = 20.dp),
                            action = {
                                TextButton(onClick = { editingOverall = true }) {
                                    Text(stringResource(R.string.goals_edit))
                                }
                            },
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                    item {
                        OverallGoalCard(
                            progress = state.overallProgress,
                            enabled = state.overallGoal?.enabled == true,
                            onToggle = viewModel::setOverallEnabled,
                            onEdit = { editingOverall = true },
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                    item {
                        SectionHeader(
                            title = stringResource(R.string.goals_per_dhikr_title),
                            subtitle = stringResource(R.string.goals_per_dhikr_desc),
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                    items(state.perDhikr.size) { index ->
                        val item = state.perDhikr[index]
                        PerDhikrGoalCard(
                            item = item,
                            onToggle = { enabled ->
                                viewModel.setDhikrEnabled(
                                    dhikr = item.dhikr,
                                    target = item.goal?.target ?: 33,
                                    enabled = enabled,
                                )
                            },
                            onEdit = { editingDhikr = item.dhikr },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                        )
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                    item {
                        SectionHeader(
                            title = stringResource(R.string.goals_reminders_title),
                            subtitle = stringResource(R.string.goals_reminders_desc),
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                    item {
                        RemindersCard(
                            enabled = state.reminderEnabled,
                            reminderMinutes = state.reminderMinutes,
                            permissionGranted = permissionGranted,
                            onToggle = { enabled ->
                                viewModel.setReminderEnabled(enabled)
                                if (enabled && !permissionGranted) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        context.startActivity(
                                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                                        )
                                    }
                                }
                            },
                            onPickTime = {
                                val hour = state.reminderMinutes / 60
                                val minute = state.reminderMinutes % 60
                                TimePickerDialog(
                                    context,
                                    { _, pickedHour, pickedMinute ->
                                        viewModel.setReminderTime(pickedHour * 60 + pickedMinute)
                                    },
                                    hour,
                                    minute,
                                    DateFormat.is24HourFormat(context),
                                ).show()
                            },
                            onOpenNotificationSettings = {
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                                )
                            },
                            persian = persian,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
            }
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
            )
        }
    }

    if (editingOverall) {
        TargetPickerDialog(
            currentTarget = state.overallGoal?.target ?: 100,
            onDismiss = { editingOverall = false },
            onConfirm = { target ->
                viewModel.setOverallGoal(target, state.overallGoal?.enabled ?: true)
                editingOverall = false
            },
        )
    }
    editingDhikr?.let { dhikr ->
        val item = state.perDhikr.firstOrNull { it.dhikr.id == dhikr.id }
        TargetPickerDialog(
            currentTarget = item?.goal?.target ?: 33,
            onDismiss = { editingDhikr = null },
            onConfirm = { target ->
                viewModel.setDhikrGoal(dhikr, target, item?.goal?.enabled ?: true)
                editingDhikr = null
            },
        )
    }
}

@Composable
private fun StreakSummary(state: GoalsUiState, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    SalavatCard(modifier = modifier, contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(LocalSalavatColors.current.gold.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = LocalSalavatColors.current.gold,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.goals_streak_title),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (state.streak > 0) {
                        pluralStringResource(
                            R.plurals.plural_consecutive_days,
                            state.streak,
                            context.localizedNumber(state.streak),
                        )
                    } else {
                        stringResource(R.string.goals_streak_none)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.counter_today),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = context.localizedNumber(state.todayTotal),
                    style = MaterialTheme.typography.headlineSmall,
                    color = LocalSalavatColors.current.goldMuted,
                )
            }
        }
    }
}

@Composable
private fun OverallGoalCard(
    progress: GoalProgress?,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    SalavatCard(modifier = modifier, contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrackChanges,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (progress?.goal?.enabled == true) {
                        stringResource(R.string.goals_enabled)
                    } else {
                        stringResource(R.string.goals_disabled)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = context.localizedNumber(progress?.goal?.target ?: 100),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Switch(checked = enabled, onCheckedChange = onToggle)
            Spacer(Modifier.width(2.dp))
            IconButton(onClick = onEdit, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.goals_edit),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (progress != null && progress.goal.enabled) {
            Text(
                text = stringResource(
                    R.string.goals_today_progress,
                    context.localizedNumber(progress.todayCount),
                    context.localizedNumber(progress.goal.target),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape),
                color = if (progress.isComplete) LocalSalavatColors.current.gold else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
            )
        } else {
            Text(
                text = if (progress == null) {
                    stringResource(R.string.goals_no_target)
                } else {
                    stringResource(R.string.goals_disabled)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (progress == null) {
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = onEdit) { Text(stringResource(R.string.goals_set_goal)) }
            }
        }
    }
}

@Composable
private fun PerDhikrGoalCard(
    item: DhikrGoalUi,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    val goal = item.goal
    val progress = goal?.let { GoalProgress(it, item.todayCount, item.dhikr.localizedName(persian)) }
    SalavatCard(modifier = modifier, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DhikrMonogram(arabicName = item.dhikr.arabicName, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.dhikr.arabicName,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = Amiri, fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = item.dhikr.localizedName(persian),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            if (goal != null) {
                Switch(
                    checked = goal.enabled,
                    onCheckedChange = onToggle,
                )
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.goals_edit),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp),
                    )
                }
            } else {
                TextButton(onClick = onEdit) {
                    Text(stringResource(R.string.goals_set_goal))
                }
            }
        }
        if (goal != null && goal.enabled) {
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        R.string.goals_today_progress,
                        context.localizedNumber(item.todayCount),
                        context.localizedNumber(goal.target),
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                if (progress?.isComplete == true) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = LocalSalavatColors.current.gold,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            LinearProgressIndicator(
                progress = { progress?.progress ?: 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = if (progress?.isComplete == true) {
                    LocalSalavatColors.current.gold
                } else {
                    MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
            )
        } else if (goal != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.goals_disabled),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RemindersCard(
    enabled: Boolean,
    reminderMinutes: Int,
    permissionGranted: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    persian: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    SalavatCard(modifier = modifier, contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                contentDescription = null,
                tint = if (enabled) LocalSalavatColors.current.gold else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.goals_reminder_toggle),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.goals_reminders_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = enabled, onCheckedChange = onToggle)
        }
        if (enabled) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onPickTime)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.goals_reminder_time),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatReminderTime(reminderMinutes, persian),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (!permissionGranted) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.goals_reminder_permission),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(onClick = onOpenNotificationSettings) {
                    Text(stringResource(R.string.goals_notification_settings))
                }
            }
        }
    }
}

private fun formatReminderTime(minutes: Int, persian: Boolean): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, minutes / 60)
        set(Calendar.MINUTE, minutes % 60)
        set(Calendar.SECOND, 0)
    }
    val locale = if (persian) Locale.forLanguageTag("fa-IR") else Locale.ENGLISH
    val text = java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT, locale).format(calendar.time)
    return if (persian) toPersianDigits(text) else text
}
