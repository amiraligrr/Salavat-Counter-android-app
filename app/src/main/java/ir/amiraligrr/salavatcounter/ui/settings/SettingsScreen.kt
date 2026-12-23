package ir.amiraligrr.salavatcounter.ui.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.CounterStyle
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.core.LanguageOption
import ir.amiraligrr.salavatcounter.core.ThemeMode
import ir.amiraligrr.salavatcounter.core.ThemeStyle
import ir.amiraligrr.salavatcounter.ui.arion.ArionAccountCard
import ir.amiraligrr.salavatcounter.ui.components.ArionBrandingFull
import ir.amiraligrr.salavatcounter.ui.components.ConfirmDialog
import ir.amiraligrr.salavatcounter.ui.components.PageHeader
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.components.SimpleRowDivider
import ir.amiraligrr.salavatcounter.ui.components.TargetPickerDialog
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing
import java.time.LocalDate

private enum class NotificationToggle { COUNTER, REMINDER }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    container: AppContainer,
    onOpenPremium: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenNotices: () -> Unit,
) {
    val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    val snackbar = remember { SnackbarHostState() }
    val now = System.currentTimeMillis()
    val hasRoyalAccess = state.settings.premium.isActiveAt(now) ||
        state.settings.royalPreviewUntil > now
    val effectiveThemeStyle = if (state.settings.themeStyle == ThemeStyle.ROYAL_GOLD && !hasRoyalAccess) {
        ThemeStyle.LUCKY_GLASS
    } else {
        state.settings.themeStyle
    }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf<Uri?>(null) }
    var permissionGranted by remember {
        mutableStateOf(container.notificationHelper.hasNotificationPermission())
    }
    var pendingNotificationToggle by remember { mutableStateOf<NotificationToggle?>(null) }
    val date = LocalDate.now().toString()

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri -> uri?.let(viewModel::exportHistory) }
    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let(viewModel::createBackup) }
    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let { pendingRestore = it } }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted && container.notificationHelper.hasNotificationPermission()
        if (granted) {
            when (pendingNotificationToggle) {
                NotificationToggle.COUNTER -> viewModel.setCounterNotification(true)
                NotificationToggle.REMINDER -> viewModel.setReminderEnabled(true)
                null -> Unit
            }
        }
        pendingNotificationToggle = null
    }

    LifecycleResumeEffect(Unit) {
        permissionGranted = container.notificationHelper.hasNotificationPermission()
        onPauseOrDispose { }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val message = when (event) {
                SettingsEvent.BACKUP_SAVED -> R.string.settings_backup_success
                SettingsEvent.EXPORT_SAVED -> R.string.settings_export_success
                SettingsEvent.RESTORE_SUCCESS -> R.string.settings_restore_success
                SettingsEvent.RESTORE_FAILED -> R.string.settings_restore_failed
                SettingsEvent.CLEARED -> R.string.settings_cleared
                SettingsEvent.ERROR -> R.string.error_generic
            }
            snackbar.showSnackbar(context.getString(message))
        }
    }

    fun enableNotification(toggle: NotificationToggle) {
        if (permissionGranted) {
            when (toggle) {
                NotificationToggle.COUNTER -> viewModel.setCounterNotification(true)
                NotificationToggle.REMINDER -> viewModel.setReminderEnabled(true)
            }
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingNotificationToggle = toggle
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
            )
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (state.isLoading) {
            CircularProgressIndicator(
                color = LocalSalavatColors.current.gold,
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 36.dp),
            ) {
                item {
                    PageHeader(
                        title = stringResource(R.string.settings_title),
                        subtitle = stringResource(R.string.settings_subtitle),
                    )
                }
                item {
                    PremiumEntry(
                        isPremium = state.settings.premium.isActiveAt(System.currentTimeMillis()),
                        onClick = onOpenPremium,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                item { Spacer(Modifier.height(18.dp)) }
                item { SettingsSectionLabel(stringResource(R.string.settings_arion)) }
                item {
                    ArionAccountCard(
                        container = container,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                item { Spacer(Modifier.height(10.dp)) }
                item {
                    ArionBrandingFull(
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                item { Spacer(Modifier.height(18.dp)) }
                item {
                    SettingsSectionLabel(stringResource(R.string.settings_appearance))
                }
                item {
                    SalavatCard(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        contentPadding = 0.dp,
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.settings_theme),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemeMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = state.settings.themeMode == mode,
                                        onClick = { viewModel.setTheme(mode) },
                                        label = {
                                            Text(
                                                when (mode) {
                                                    ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                                                    ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                                                    ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                                                },
                                            )
                                        },
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.settings_theme_style),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = effectiveThemeStyle == ThemeStyle.LUCKY_GLASS,
                                    onClick = { viewModel.setThemeStyle(ThemeStyle.LUCKY_GLASS) },
                                    label = { Text(stringResource(R.string.settings_theme_lucky_glass)) },
                                )
                                FilterChip(
                                    selected = effectiveThemeStyle == ThemeStyle.CLASSIC,
                                    onClick = { viewModel.setThemeStyle(ThemeStyle.CLASSIC) },
                                    label = { Text(stringResource(R.string.settings_theme_classic)) },
                                )
                                FilterChip(
                                    selected = effectiveThemeStyle == ThemeStyle.ROYAL_GOLD && hasRoyalAccess,
                                    onClick = {
                                        if (hasRoyalAccess) {
                                            viewModel.setThemeStyle(ThemeStyle.ROYAL_GOLD)
                                        } else {
                                            onOpenPremium()
                                        }
                                    },
                                    label = { Text(stringResource(R.string.settings_theme_royal)) },
                                    leadingIcon = if (!hasRoyalAccess) {
                                        {
                                            Icon(
                                                Icons.Rounded.Lock,
                                                contentDescription = stringResource(R.string.premium_title),
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                )
                            }
                            if (effectiveThemeStyle == ThemeStyle.LUCKY_GLASS) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.settings_theme_lucky_glass_desc),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LocalSalavatColors.current.goldMuted,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.settings_language),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LanguageOption.entries.forEach { language ->
                                    FilterChip(
                                        selected = state.settings.language == language,
                                        onClick = { viewModel.setLanguage(language) },
                                        label = {
                                            Text(
                                                when (language) {
                                                    LanguageOption.SYSTEM -> stringResource(R.string.settings_language_system)
                                                    LanguageOption.PERSIAN -> stringResource(R.string.settings_language_fa)
                                                    LanguageOption.ENGLISH -> stringResource(R.string.settings_language_en)
                                                },
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
                item { SettingsSectionLabel(stringResource(R.string.settings_counter)) }
                item {
                    SalavatCard(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        contentPadding = 0.dp,
                    ) {
                        SwitchSettingRow(
                            icon = Icons.Rounded.Vibration,
                            title = stringResource(R.string.settings_haptics),
                            subtitle = stringResource(R.string.settings_haptics_desc),
                            checked = state.settings.hapticsEnabled,
                            onCheckedChange = viewModel::setHaptics,
                        )
                        SimpleRowDivider()
                        SwitchSettingRow(
                            icon = Icons.Rounded.MusicNote,
                            title = stringResource(R.string.settings_sound),
                            subtitle = stringResource(R.string.settings_sound_desc),
                            checked = state.settings.soundEnabled,
                            onCheckedChange = viewModel::setSound,
                        )
                        SimpleRowDivider()
                        SwitchSettingRow(
                            icon = Icons.Rounded.Animation,
                            title = stringResource(R.string.settings_animations),
                            subtitle = stringResource(R.string.settings_animations_desc),
                            checked = state.settings.animationsEnabled,
                            onCheckedChange = viewModel::setAnimations,
                        )
                        SimpleRowDivider()
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.settings_counter_mode),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = state.settings.counterStyle == CounterStyle.CIRCLE,
                                    onClick = { viewModel.setCounterStyle(CounterStyle.CIRCLE) },
                                    label = { Text(stringResource(R.string.settings_counter_mode_circle)) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Rounded.TouchApp,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                )
                                FilterChip(
                                    selected = state.settings.counterStyle == CounterStyle.TASBIH,
                                    onClick = { viewModel.setCounterStyle(CounterStyle.TASBIH) },
                                    label = { Text(stringResource(R.string.settings_counter_mode_tasbih)) },
                                    leadingIcon = {
                                        Icon(
                                            painter = androidx.compose.ui.res.painterResource(R.drawable.ic_tasbih),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                )
                            }
                        }
                        SimpleRowDivider()
                        SettingRow(
                            icon = Icons.Rounded.Flag,
                            title = stringResource(R.string.settings_default_target),
                            subtitle = stringResource(
                                R.string.format_goal,
                                context.localizedNumber(state.settings.defaultTarget),
                            ),
                            onClick = { showTargetDialog = true },
                        )
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
                item { SettingsSectionLabel(stringResource(R.string.settings_notifications)) }
                item {
                    SalavatCard(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        contentPadding = 0.dp,
                    ) {
                        SwitchSettingRow(
                            icon = Icons.Rounded.NotificationsActive,
                            title = stringResource(R.string.settings_counter_notification),
                            subtitle = stringResource(R.string.settings_counter_notification_desc),
                            checked = state.settings.counterNotificationEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) enableNotification(NotificationToggle.COUNTER)
                                else viewModel.setCounterNotification(false)
                            },
                        )
                        SimpleRowDivider()
                        SwitchSettingRow(
                            icon = Icons.Rounded.Schedule,
                            title = stringResource(R.string.settings_reminders),
                            subtitle = stringResource(R.string.settings_reminders_desc),
                            checked = state.settings.reminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) enableNotification(NotificationToggle.REMINDER)
                                else viewModel.setReminderEnabled(false)
                            },
                        )
                        if (!permissionGranted &&
                            (state.settings.counterNotificationEnabled || state.settings.reminderEnabled)
                        ) {
                            SimpleRowDivider()
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.settings_notification_permission),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                TextButton(
                                    onClick = {
                                        context.startActivity(
                                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                                        )
                                    },
                                ) {
                                    Text(stringResource(R.string.goals_notification_settings))
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
                item { SettingsSectionLabel(stringResource(R.string.settings_data)) }
                item {
                    SalavatCard(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        contentPadding = 0.dp,
                    ) {
                        SettingRow(
                            icon = Icons.Rounded.FileDownload,
                            title = stringResource(R.string.settings_export_history),
                            subtitle = stringResource(R.string.settings_export_history_desc),
                            onClick = { exportLauncher.launch("salavat-history-$date.csv") },
                        )
                        SimpleRowDivider()
                        SettingRow(
                            icon = Icons.Rounded.Backup,
                            title = stringResource(R.string.settings_backup),
                            subtitle = stringResource(R.string.settings_backup_desc),
                            onClick = { backupLauncher.launch("salavat-backup-$date.json") },
                        )
                        SimpleRowDivider()
                        SettingRow(
                            icon = Icons.Rounded.RestartAlt,
                            title = stringResource(R.string.settings_restore),
                            subtitle = stringResource(R.string.settings_restore_desc),
                            onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain")) },
                        )
                        SimpleRowDivider()
                        SettingRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = stringResource(R.string.settings_clear_history),
                            subtitle = stringResource(R.string.settings_clear_history_desc),
                            onClick = { showClearDialog = true },
                            destructive = true,
                        )
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
                item { SettingsSectionLabel(stringResource(R.string.settings_about)) }
                item {
                    SalavatCard(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        contentPadding = 0.dp,
                    ) {
                        SettingRow(
                            icon = Icons.Rounded.Info,
                            title = stringResource(R.string.about_title),
                            subtitle = stringResource(R.string.settings_version, state.versionName),
                            onClick = onOpenAbout,
                        )
                        SimpleRowDivider()
                        SettingRow(
                            icon = Icons.Rounded.PrivacyTip,
                            title = stringResource(R.string.about_privacy_policy),
                            subtitle = stringResource(R.string.settings_privacy_desc),
                            onClick = onOpenPrivacy,
                        )
                        SimpleRowDivider()
                        SettingRow(
                            icon = Icons.Rounded.Code,
                            title = stringResource(R.string.about_open_source),
                            onClick = onOpenNotices,
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.app_name_latin),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                        Text(
                            text = stringResource(R.string.settings_version, state.versionName),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                    }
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

    if (showTargetDialog) {
        TargetPickerDialog(
            currentTarget = state.settings.defaultTarget,
            onDismiss = { showTargetDialog = false },
            onConfirm = { target ->
                viewModel.setDefaultTarget(target)
                showTargetDialog = false
            },
        )
    }
    if (showClearDialog) {
        ConfirmDialog(
            title = stringResource(R.string.settings_clear_title),
            body = stringResource(R.string.settings_clear_body),
            confirmLabel = stringResource(R.string.settings_clear_confirm),
            destructive = true,
            onConfirm = {
                viewModel.clearCountingData()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false },
        )
    }
    pendingRestore?.let { uri ->
        ConfirmDialog(
            title = stringResource(R.string.settings_restore_title),
            body = stringResource(R.string.settings_restore_body),
            confirmLabel = stringResource(R.string.settings_restore_confirm),
            destructive = true,
            onConfirm = {
                viewModel.restoreBackup(uri)
                pendingRestore = null
            },
            onDismiss = { pendingRestore = null },
        )
    }
}

@Composable
private fun PremiumEntry(isPremium: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val extras = LocalSalavatColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (isPremium) {
            extras.gold.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        },
        border = androidx.compose.foundation.BorderStroke(1.dp, extras.gold.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(extras.gold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = extras.gold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_premium),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(
                        if (isPremium) R.string.premium_active_title else R.string.settings_premium_desc,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TrailingChevron()
        }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 24.dp, end = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    destructive: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    if (destructive) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
        if (trailing != null) trailing() else TrailingChevron()
    }
}

@Composable
private fun SwitchSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun TrailingChevron() {
    val layoutDirection = LocalLayoutDirection.current
    Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.graphicsLayer {
            scaleX = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) -1f else 1f
        },
    )
}
