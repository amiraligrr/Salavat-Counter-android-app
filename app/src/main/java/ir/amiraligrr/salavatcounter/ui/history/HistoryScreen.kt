package ir.amiraligrr.salavatcounter.ui.history

import java.time.Instant
import java.time.ZoneId
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.formatDateTime
import ir.amiraligrr.salavatcounter.core.formatDayHeader
import ir.amiraligrr.salavatcounter.core.formatTime
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.core.todayEpochDay
import ir.amiraligrr.salavatcounter.domain.model.Session
import ir.amiraligrr.salavatcounter.ui.components.ConfirmDialog
import ir.amiraligrr.salavatcounter.ui.components.DhikrMonogram
import ir.amiraligrr.salavatcounter.ui.components.EmptyState
import ir.amiraligrr.salavatcounter.ui.components.PageHeader
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SimpleRowDivider
import ir.amiraligrr.salavatcounter.ui.theme.Amiri
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing

@Composable
fun HistoryScreen(
    container: AppContainer,
    onBack: (() -> Unit)? = null,
    onGoToCounter: () -> Unit,
) {
    val viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val persian = LocalConfiguration.current.locales[0].language == "fa"
    val snackbar = remember { SnackbarHostState() }
    var detailSession by remember { mutableStateOf<Session?>(null) }
    var deleteSession by remember { mutableStateOf<Session?>(null) }
    val today = todayEpochDay()

    LaunchedEffect(Unit) {
        viewModel.events.collect {
            snackbar.showSnackbar(context.getString(R.string.history_deleted))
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
                            title = stringResource(R.string.history_title),
                            subtitle = stringResource(R.string.history_subtitle),
                            onBack = onBack,
                            actions = {
                                IconButton(onClick = viewModel::toggleSort) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = stringResource(
                                            if (state.sortNewest) R.string.history_sort_newest
                                            else R.string.history_sort_oldest,
                                        ),
                                        tint = LocalSalavatColors.current.gold,
                                    )
                                }
                            },
                        )
                    }
                    if (state.sessions.isNotEmpty()) {
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item {
                                    FilterChip(
                                        selected = state.selectedDhikrId == null,
                                        onClick = { viewModel.setFilter(null) },
                                        label = { Text(stringResource(R.string.history_filter_all)) },
                                    )
                                }
                                items(state.filters, key = { it.dhikrId }) { filter ->
                                    FilterChip(
                                        selected = state.selectedDhikrId == filter.dhikrId,
                                        onClick = { viewModel.setFilter(filter.dhikrId) },
                                        label = {
                                            Text(
                                                if (persian) filter.persianName else filter.englishName,
                                                maxLines = 1,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                        item { Spacer(Modifier.height(10.dp)) }
                        val grouped = state.filteredSessions.groupBy { session ->
                            Instant.ofEpochMilli(session.endedAt)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                                .toEpochDay()
                        }
                        val days = grouped.keys.sortedWith(
                            if (state.sortNewest) compareByDescending { it } else compareBy { it },
                        )
                        if (days.isEmpty()) {
                            item {
                                EmptyState(
                                    title = stringResource(R.string.history_empty_filtered),
                                    body = stringResource(R.string.history_empty_filtered_body),
                                    icon = Icons.Rounded.History,
                                )
                            }
                        } else {
                            days.forEach { day ->
                                item(key = "header-$day") {
                                    DayHeader(
                                        text = context.formatDayHeader(day, today),
                                        count = grouped[day]?.size ?: 0,
                                    )
                                }
                                items(
                                    items = grouped[day].orEmpty(),
                                    key = { it.id },
                                ) { session ->
                                    SessionCard(
                                        session = session,
                                        persian = persian,
                                        onOpen = { detailSession = session },
                                        onDelete = { deleteSession = session },
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            EmptyState(
                                title = stringResource(R.string.history_empty_title),
                                body = stringResource(R.string.history_empty_body),
                                icon = Icons.Rounded.History,
                                actionLabel = stringResource(R.string.history_go_counter),
                                onAction = onGoToCounter,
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
    }

    detailSession?.let { session ->
        SessionDetailsDialog(
            session = session,
            persian = persian,
            onDismiss = { detailSession = null },
        )
    }
    deleteSession?.let { session ->
        ConfirmDialog(
            title = stringResource(R.string.history_delete_title),
            body = stringResource(R.string.history_delete_body),
            confirmLabel = stringResource(R.string.nav_delete),
            destructive = true,
            onConfirm = {
                viewModel.deleteSession(session.id)
                deleteSession = null
            },
            onDismiss = { deleteSession = null },
        )
    }
}

@Composable
private fun DayHeader(text: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(LocalSalavatColors.current.gold),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                .padding(horizontal = 9.dp, vertical = 3.dp),
        ) {
            val context = LocalContext.current
            Text(
                text = pluralStringResource(
                    R.plurals.plural_sessions,
                    count,
                    context.localizedNumber(count),
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SessionCard(
    session: Session,
    persian: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extras = LocalSalavatColors.current
    Surface(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = androidx.compose.foundation.BorderStroke(1.dp, extras.cardBorder),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DhikrMonogram(arabicName = session.dhikrArabicName, size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = session.dhikrArabicName,
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = Amiri, fontSize = 21.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = session.name(persian),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = context.localizedNumber(session.count),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(
                            R.string.history_target,
                            context.localizedNumber(session.target),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.nav_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (session.completed) {
                    StatusPill(
                        text = stringResource(R.string.history_completed),
                        color = extras.success,
                        background = extras.success.copy(alpha = 0.12f),
                        icon = Icons.Rounded.CheckCircle,
                    )
                } else {
                    StatusPill(
                        text = stringResource(R.string.history_incomplete),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        background = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        icon = Icons.Rounded.Schedule,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = context.formatTime(session.endedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = sessionDuration(context, session),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    background: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

@Composable
private fun SessionDetailsDialog(
    session: Session,
    persian: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = session.dhikrArabicName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = Amiri),
                )
                Text(
                    text = session.name(persian),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column {
                DetailRow(
                    label = stringResource(R.string.history_count_label),
                    value = context.localizedNumber(session.count),
                )
                SimpleRowDivider()
                DetailRow(
                    label = stringResource(R.string.history_target_label),
                    value = context.localizedNumber(session.target),
                )
                SimpleRowDivider()
                DetailRow(
                    label = stringResource(R.string.history_started),
                    value = context.formatDateTime(session.startedAt),
                )
                SimpleRowDivider()
                DetailRow(
                    label = stringResource(R.string.history_ended),
                    value = context.formatDateTime(session.endedAt),
                )
                SimpleRowDivider()
                DetailRow(
                    label = stringResource(R.string.history_duration),
                    value = sessionDuration(context, session),
                )
                SimpleRowDivider()
                DetailRow(
                    label = stringResource(R.string.history_status),
                    value = stringResource(
                        if (session.completed) R.string.history_completed else R.string.history_incomplete,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.nav_close)) }
        },
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
        )
    }
}

private fun sessionDuration(context: android.content.Context, session: Session): String {
    val seconds = ((session.endedAt - session.startedAt).coerceAtLeast(0L)) / 1000L
    return when {
        seconds < 60 -> context.getString(R.string.duration_under_minute)
        seconds < 3600 -> context.getString(
            R.string.duration_minutes,
            context.localizedNumber((seconds / 60).toInt()),
        )
        else -> context.getString(
            R.string.duration_hours_minutes,
            context.localizedNumber((seconds / 3600).toInt()),
            context.localizedNumber(((seconds % 3600) / 60).toInt()),
        )
    }
}
