package ir.amiraligrr.salavatcounter.ui.statistics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.formatLongDate
import ir.amiraligrr.salavatcounter.core.formatShortDate
import ir.amiraligrr.salavatcounter.core.isPersianUi
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.core.startOfWeekEpochDay
import ir.amiraligrr.salavatcounter.core.weekdayShort
import ir.amiraligrr.salavatcounter.domain.model.DailyTotal
import ir.amiraligrr.salavatcounter.domain.model.GoalProgress
import ir.amiraligrr.salavatcounter.domain.model.StatisticsSnapshot
import ir.amiraligrr.salavatcounter.ui.components.DhikrMonogram
import ir.amiraligrr.salavatcounter.ui.components.BannerAdSlot
import ir.amiraligrr.salavatcounter.ui.components.EmptyState
import ir.amiraligrr.salavatcounter.ui.components.LargeNumberText
import ir.amiraligrr.salavatcounter.ui.components.PageHeader
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.components.SectionHeader
import ir.amiraligrr.salavatcounter.ui.components.SimpleRowDivider
import ir.amiraligrr.salavatcounter.ui.components.StatTile
import ir.amiraligrr.salavatcounter.ui.theme.Amiri
import ir.amiraligrr.salavatcounter.ui.theme.DeepEmerald
import ir.amiraligrr.salavatcounter.ui.theme.Emerald
import ir.amiraligrr.salavatcounter.ui.theme.Gold
import ir.amiraligrr.salavatcounter.ui.theme.Ivory
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing

@Composable
fun StatisticsScreen(
    container: AppContainer,
    onOpenHistory: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenCounter: () -> Unit,
) {
    val viewModel: StatisticsViewModel = viewModel(
        factory = StatisticsViewModel.factory(container),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isPremium by container.premiumRepository.isPremium.collectAsStateWithLifecycle(initialValue = false)
    val context = LocalContext.current
    val persian = LocalConfiguration.current.locales[0].language == "fa"

    LifecycleResumeEffect(Unit) {
        viewModel.refreshDay()
        onPauseOrDispose { }
    }

    SalavatBackdrop {
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LocalSalavatColors.current.gold)
            }
        } else {
            val snapshot = state.snapshot
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                item {
                    PageHeader(
                        title = stringResource(R.string.statistics_title),
                        subtitle = stringResource(R.string.statistics_subtitle),
                        actions = {
                            IconButton(onClick = onOpenHistory) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = stringResource(R.string.history_title),
                                    tint = LocalSalavatColors.current.gold,
                                )
                            }
                        },
                    )
                }
                if (snapshot == null || snapshot.isEmpty) {
                    item {
                        EmptyState(
                            title = stringResource(R.string.stats_empty_title),
                            body = stringResource(R.string.stats_empty_body),
                            icon = Icons.Rounded.QueryStats,
                            actionLabel = stringResource(R.string.stats_empty_action),
                            onAction = onOpenCounter,
                        )
                    }
                } else {
                    item {
                        TodayHero(
                            snapshot = snapshot,
                            goal = state.overallGoal,
                            onOpenGoals = onOpenGoals,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StatTile(
                                label = stringResource(R.string.stats_lifetime),
                                value = context.localizedNumber(snapshot.lifetimeTotal),
                                icon = Icons.Rounded.TrackChanges,
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                label = stringResource(R.string.stats_active_days),
                                value = context.localizedNumber(snapshot.activeDays),
                                icon = Icons.Rounded.EventAvailable,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item { Spacer(Modifier.height(10.dp)) }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StatTile(
                                label = stringResource(R.string.stats_best_streak),
                                value = context.localizedNumber(snapshot.longestStreak),
                                icon = Icons.Rounded.LocalFireDepartment,
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                label = stringResource(R.string.stats_total_sessions),
                                value = context.localizedNumber(snapshot.sessionsCount),
                                icon = Icons.Rounded.History,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item { Spacer(Modifier.height(18.dp)) }
                    item {
                        WeeklyCard(
                            snapshot = snapshot,
                            persian = persian,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                    item {
                        MonthlyCard(
                            snapshot = snapshot,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                    item {
                        HeatmapCard(
                            snapshot = snapshot,
                            persian = persian,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                    item {
                        PerDhikrCard(
                            snapshot = snapshot,
                            persian = persian,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                    item {
                        RecordsCard(
                            snapshot = snapshot,
                            goal = state.overallGoal,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onOpenHistory,
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                            ) {
                                Icon(
                                    Icons.Rounded.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.history_title), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onOpenGoals,
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                            ) {
                                Icon(
                                    Icons.Rounded.Flag,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.goals_title), maxLines = 1)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
                item {
                    BannerAdSlot(
                        adManager = container.adManager,
                        isPremium = isPremium,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TodayHero(
    snapshot: StatisticsSnapshot,
    goal: GoalProgress?,
    onOpenGoals: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extras = LocalSalavatColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.linearGradient(listOf(DeepEmerald, Emerald)))
            .border(
                width = 1.dp,
                color = Gold.copy(alpha = 0.34f),
                shape = MaterialTheme.shapes.extraLarge,
            )
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.stats_today),
                style = MaterialTheme.typography.labelLarge,
                color = Gold,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = context.formatLongDate(snapshot.todayEpochDay),
                style = MaterialTheme.typography.labelSmall,
                color = Ivory.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            LargeNumberText(
                value = snapshot.todayTotal,
                fontSize = 60.sp,
                color = Ivory,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.stats_today_label),
                style = MaterialTheme.typography.bodySmall,
                color = Ivory.copy(alpha = 0.65f),
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        if (goal != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.stats_daily_goal),
                    style = MaterialTheme.typography.labelMedium,
                    color = Ivory.copy(alpha = 0.8f),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (goal.isComplete) {
                        stringResource(R.string.stats_goal_done)
                    } else {
                        stringResource(
                            R.string.stats_goal_progress,
                            context.localizedNumber(goal.todayCount),
                            context.localizedNumber(goal.goal.target),
                        )
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Gold,
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { goal.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = Gold,
                trackColor = Color.White.copy(alpha = 0.14f),
            )
        } else {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onOpenGoals)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = null,
                    tint = Gold,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.stats_goal_cta),
                    style = MaterialTheme.typography.labelMedium,
                    color = Gold,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        val bestDay = snapshot.bestDay
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = Gold,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = pluralStringResource(
                        R.plurals.plural_days,
                        snapshot.currentStreak,
                        context.localizedNumber(snapshot.currentStreak),
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Ivory,
                )
            }
            if (bestDay != null) {
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = stringResource(
                            R.string.stats_best_day_value,
                            context.localizedNumber(bestDay.count),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Ivory,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (goal != null) {
                Text(
                    text = stringResource(
                        R.string.format_percent,
                        context.localizedNumber((goal.progress * 100f).toInt().coerceIn(0, 100)),
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = Gold,
                )
            }
        }
    }
}

@Composable
private fun WeeklyCard(
    snapshot: StatisticsSnapshot,
    persian: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val days = snapshot.dailyRange(7)
    val total = snapshot.totalInLastDays(7)
    val max = (days.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
    SalavatCard(modifier = modifier) {
        SectionHeader(
            title = stringResource(R.string.stats_week_title),
            subtitle = stringResource(R.string.stats_chart_caption),
            action = {
                Text(
                    text = stringResource(R.string.stats_count, context.localizedNumber(total)),
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalSalavatColors.current.goldMuted,
                )
            },
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            days.forEach { day ->
                val fraction by animateFloatAsState(
                    targetValue = day.count.toFloat() / max,
                    animationSpec = tween(450),
                    label = "bar",
                )
                val isToday = day.epochDay == snapshot.todayEpochDay
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (day.count > 0) context.localizedNumber(day.count) else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(16.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
                        )
                        Box(
                            modifier = Modifier
                                .width(16.dp)
                                .fillMaxHeight(fraction.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isToday) LocalSalavatColors.current.gold else MaterialTheme.colorScheme.primary,
                                ),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = context.weekdayShort(day.epochDay),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isToday) {
                            LocalSalavatColors.current.goldMuted
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyCard(snapshot: StatisticsSnapshot, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val days = snapshot.dailyRange(30)
    val max = (days.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
    val primary = MaterialTheme.colorScheme.primary
    val gold = LocalSalavatColors.current.gold
    SalavatCard(modifier = modifier) {
        SectionHeader(
            title = stringResource(R.string.stats_month_title),
            subtitle = stringResource(R.string.stats_month_total, context.localizedNumber(snapshot.last30DaysTotal)),
        )
        Spacer(Modifier.height(16.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .semantics {
                    contentDescription = context.getString(
                        R.string.stats_month_total,
                        context.localizedNumber(snapshot.last30DaysTotal),
                    )
                },
        ) {
            val gap = size.width / days.size
            val barWidth = (gap * 0.62f).coerceAtLeast(2f)
            days.forEachIndexed { index, day ->
                val height = (day.count.toFloat() / max) * size.height
                drawRoundRect(
                    color = if (index == days.lastIndex) gold else primary.copy(alpha = 0.35f + 0.5f * (day.count / max)),
                    topLeft = Offset(
                        x = index * gap + (gap - barWidth) / 2f,
                        y = size.height - height,
                    ),
                    size = Size(barWidth, height.coerceAtLeast(if (day.count > 0) 2.dp.toPx() else 1.dp.toPx())),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f),
                )
            }
        }
    }
}

@Composable
private fun HeatmapCard(
    snapshot: StatisticsSnapshot,
    persian: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extras = LocalSalavatColors.current
    val counts = snapshot.dailyTotals.associate { it.epochDay to it.count }
    val max = (snapshot.dailyTotals.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
    val start = startOfWeekEpochDay(snapshot.todayEpochDay, persian) - 11 * 7
    val cell = 16.dp
    SalavatCard(modifier = modifier) {
        SectionHeader(
            title = stringResource(R.string.stats_calendar_title),
            subtitle = stringResource(R.string.stats_calendar_desc),
        )
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (week in 0 until 12) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (day in 0 until 7) {
                            val epochDay = start + week * 7L + day
                            val count = counts[epochDay] ?: 0
                            val isFuture = epochDay > snapshot.todayEpochDay
                            val level = when {
                                count == 0 -> 0f
                                count >= max -> 1f
                                count >= max * 0.6f -> 0.75f
                                count >= max * 0.3f -> 0.5f
                                else -> 0.28f
                            }
                            val description = if (isFuture) {
                                ""
                            } else {
                                context.getString(
                                    R.string.stats_count,
                                    context.localizedNumber(count),
                                ) + " · " + context.formatShortDate(epochDay)
                            }
                            Box(
                                modifier = Modifier
                                    .size(cell)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when {
                                            isFuture -> Color.Transparent
                                            count == 0 -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                            count >= max -> extras.gold
                                            else -> MaterialTheme.colorScheme.primary.copy(alpha = level)
                                        },
                                    )
                                    .semantics { contentDescription = description },
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                text = stringResource(R.string.stats_less),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(6.dp))
            listOf(0.06f, 0.28f, 0.5f, 0.75f, 1f).forEach { alpha ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (alpha == 1f) extras.gold else MaterialTheme.colorScheme.primary.copy(alpha = alpha),
                        ),
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.stats_more),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PerDhikrCard(
    snapshot: StatisticsSnapshot,
    persian: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val items = snapshot.perDhikrTotals.filter { it.count > 0 }.sortedByDescending { it.count }
    val max = (items.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
    SalavatCard(modifier = modifier) {
        SectionHeader(
            title = stringResource(R.string.stats_per_dhikr),
            subtitle = stringResource(R.string.stats_per_dhikr_desc),
        )
        Spacer(Modifier.height(10.dp))
        if (items.isEmpty()) {
            Text(
                text = stringResource(R.string.stats_no_dhikr_data),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        } else {
            items.take(6).forEachIndexed { index, item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    DhikrMonogram(arabicName = item.arabicName, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = item.name(persian),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { item.count.toFloat() / max },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                            color = if (index == 0) LocalSalavatColors.current.gold else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = context.localizedNumber(item.count),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (index != items.take(6).lastIndex) SimpleRowDivider()
            }
        }
    }
}

@Composable
private fun RecordsCard(
    snapshot: StatisticsSnapshot,
    goal: GoalProgress?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    SalavatCard(modifier = modifier) {
        SectionHeader(title = stringResource(R.string.stats_records_title))
        Spacer(Modifier.height(8.dp))
        snapshot.bestDay?.let { best ->
            RecordRow(
                icon = Icons.Rounded.EmojiEvents,
                label = stringResource(R.string.stats_best_day_label),
                value = context.localizedNumber(best.count),
                secondary = context.formatLongDate(best.epochDay),
            )
            SimpleRowDivider()
        }
        RecordRow(
            icon = Icons.Rounded.LocalFireDepartment,
            label = stringResource(R.string.stats_best_streak),
            value = pluralStringResource(
                R.plurals.plural_days,
                snapshot.longestStreak,
                context.localizedNumber(snapshot.longestStreak),
            ),
        )
        SimpleRowDivider()
        RecordRow(
            icon = Icons.Rounded.History,
            label = stringResource(R.string.stats_total_sessions),
            value = pluralStringResource(
                R.plurals.plural_sessions,
                snapshot.sessionsCount,
                context.localizedNumber(snapshot.sessionsCount),
            ),
        )
        if (goal != null) {
            SimpleRowDivider()
            RecordRow(
                icon = Icons.Rounded.Flag,
                label = stringResource(R.string.stats_daily_goal),
                value = stringResource(
                    R.string.format_percent,
                    context.localizedNumber((goal.progress * 100).toInt().coerceIn(0, 100)),
                ),
            )
        }
    }
}

@Composable
private fun RecordRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    secondary: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(LocalSalavatColors.current.gold.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LocalSalavatColors.current.goldMuted,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (secondary != null) {
                Text(
                    text = secondary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
