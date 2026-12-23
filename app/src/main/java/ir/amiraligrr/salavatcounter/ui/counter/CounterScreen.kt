package ir.amiraligrr.salavatcounter.ui.counter

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.CounterStyle
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.domain.model.CounterState
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import ir.amiraligrr.salavatcounter.domain.model.GoalProgress
import ir.amiraligrr.salavatcounter.ui.components.ArionAdSlot
import ir.amiraligrr.salavatcounter.ui.components.BrandMark
import ir.amiraligrr.salavatcounter.ui.components.ConfirmDialog
import ir.amiraligrr.salavatcounter.ui.components.DhikrMonogram
import ir.amiraligrr.salavatcounter.ui.components.HomeHeader
import ir.amiraligrr.salavatcounter.ui.components.LargeNumberText
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.components.StatTile
import ir.amiraligrr.salavatcounter.ui.components.TargetPickerDialog
import ir.amiraligrr.salavatcounter.ui.theme.Amiri
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CounterScreen(
    container: AppContainer,
    onOpenLibrary: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenPremium: () -> Unit,
) {
    val viewModel: CounterViewModel = viewModel(factory = CounterViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val soundPlayer = remember { CounterSoundPlayer(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var showTargetDialog by rememberSaveable { mutableStateOf(false) }
    var manualMode by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val tasbihMode = manualMode ?: (state.settings.counterStyle == CounterStyle.TASBIH)
    val persian = viewModel.isPersian()

    DisposableEffect(Unit) {
        onDispose { soundPlayer.release() }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { viewModel.onScreenStopped() }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            val text = when (message) {
                CounterMessage.NOTHING_TO_UNDO -> context.getString(R.string.counter_undo_empty)
                CounterMessage.SESSION_SAVED -> context.getString(R.string.counter_session_saved)
            }
            snackbarHostState.showSnackbar(text)
        }
    }

    val onCount: () -> Unit = {
        if (!state.isLoading && state.dhikr != null) {
            if (state.settings.hapticsEnabled) performCountHaptic(view)
            if (state.settings.soundEnabled) soundPlayer.play()
            viewModel.increment(if (tasbihMode) "tasbih" else "circle")
        }
    }

    SalavatBackdrop {
        if (state.isLoading) {
            LoadingContent()
        } else {
            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 30.dp),
                ) {
                    item {
                        HomeHeader(
                            title = stringResource(R.string.app_name),
                            subtitle = stringResource(R.string.counter_hello),
                            onLibrary = onOpenLibrary,
                            onPremium = onOpenPremium,
                            isPremium = state.isPremium,
                        )
                    }
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            DhikrSelectionCard(
                                dhikr = state.dhikr,
                                target = state.counter?.target ?: 33,
                                onClick = onOpenLibrary,
                            )
                            Spacer(Modifier.height(8.dp))
                            BoxWithConstraints(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                val diameter = minOf(maxWidth - 24.dp, 272.dp)
                                if (tasbihMode) {
                                    TasbihCounter(
                                        count = state.counter?.count ?: 0,
                                        target = state.counter?.target ?: 33,
                                        progress = state.progress,
                                        animations = state.settings.animationsEnabled,
                                        onCount = onCount,
                                        modifier = Modifier.size(diameter),
                                    )
                                } else {
                                    CounterCircle(
                                        count = state.counter?.count ?: 0,
                                        target = state.counter?.target ?: 33,
                                        progress = state.progress,
                                        animations = state.settings.animationsEnabled,
                                        onCount = onCount,
                                        modifier = Modifier.size(diameter),
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(
                                    if (tasbihMode) R.string.counter_tap_hint_tasbih else R.string.counter_tap_hint,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            TargetStatus(state = state.counter)
                            Spacer(Modifier.height(12.dp))
                            CounterActions(
                                canUndo = (state.counter?.count ?: 0) > 0,
                                tasbihMode = tasbihMode,
                                onUndo = viewModel::undo,
                                onTarget = { showTargetDialog = true },
                                onReset = { showResetDialog = true },
                                onToggleMode = { manualMode = !tasbihMode },
                            )
                            Spacer(Modifier.height(14.dp))
                            ArionAdSlot(
                                placement = "home_native",
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    item { Spacer(Modifier.height(18.dp)) }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StatTile(
                                label = stringResource(R.string.counter_today),
                                value = context.localizedNumber(state.todayTotal),
                                icon = Icons.Rounded.Spa,
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                label = stringResource(R.string.stats_streak),
                                value = context.localizedNumber(state.streak),
                                icon = Icons.Rounded.LocalFireDepartment,
                                modifier = Modifier.weight(1f),
                            )
                            StatTile(
                                label = stringResource(R.string.counter_total),
                                value = context.localizedNumber(state.totalForDhikr),
                                icon = Icons.Rounded.TrackChanges,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                    item {
                        DailyGoalCard(
                            progress = state.overallGoal,
                            onOpenGoals = onOpenGoals,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            QuickLink(
                                icon = Icons.Rounded.History,
                                label = stringResource(R.string.counter_open_history),
                                onClick = onOpenHistory,
                                modifier = Modifier.weight(1f),
                            )
                            QuickLink(
                                icon = Icons.Rounded.Flag,
                                label = stringResource(R.string.goals_title),
                                onClick = onOpenGoals,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                )
            }
        }
    }

    if (showTargetDialog) {
        TargetPickerDialog(
            currentTarget = state.counter?.target ?: 33,
            onDismiss = { showTargetDialog = false },
            onConfirm = { target ->
                viewModel.setTarget(target)
                showTargetDialog = false
            },
        )
    }
    if (showResetDialog) {
        ConfirmDialog(
            title = stringResource(R.string.counter_reset_title),
            body = stringResource(R.string.counter_reset_body),
            confirmLabel = stringResource(R.string.counter_reset_confirm),
            onConfirm = {
                viewModel.resetSession(if (tasbihMode) "tasbih" else "circle")
                showResetDialog = false
            },
            onDismiss = { showResetDialog = false },
        )
    }
}

@Composable
private fun LoadingContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMark(size = 72.dp)
            Spacer(Modifier.height(20.dp))
            CircularProgressIndicator(
                color = LocalSalavatColors.current.gold,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DhikrSelectionCard(dhikr: Dhikr?, target: Int, onClick: () -> Unit) {
    val extras = LocalSalavatColors.current
    SalavatCard(
        modifier = Modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        contentPadding = 16.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DhikrMonogram(arabicName = dhikr?.arabicName.orEmpty(), size = 52.dp)
            Spacer(Modifier.width(Spacing.sm))
            Column(Modifier.weight(1f)) {
                Text(
                    text = dhikr?.arabicName.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = Amiri, fontSize = 25.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = dhikr?.localizedName(
                        androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language == "fa",
                    ).orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            val targetLabel = androidx.compose.ui.platform.LocalContext.current.localizedNumber(target)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            ) {
                Text(
                    text = stringResource(R.string.format_goal, targetLabel),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = stringResource(R.string.counter_select_dhikr),
                tint = extras.gold,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

@Composable
private fun CounterCircle(
    count: Int,
    target: Int,
    progress: Float,
    animations: Boolean,
    onCount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalSalavatColors.current
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (animations) tween(280) else snap(),
        label = "counterProgress",
    )
    val scale = remember { Animatable(1f) }
    LaunchedEffect(count) {
        if (animations && count > 0) {
            scale.snapTo(1f)
            scale.animateTo(1.025f, tween(80))
            scale.animateTo(1f, tween(150))
        }
    }
    val countText = context.localizedNumber(count)
    val targetText = context.localizedNumber(target)
    val countLabel = stringResource(R.string.counter_count_label)
    val countDescription = stringResource(R.string.counter_announcement, countText)
    val tapHint = stringResource(R.string.counter_tap_hint)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(
                elevation = 24.dp,
                shape = CircleShape,
                ambientColor = scheme.primary.copy(alpha = 0.22f),
                spotColor = scheme.primary.copy(alpha = 0.28f),
            )
            .clip(CircleShape)
            .then(
                if (extras.isLuckyGlass) {
                    Modifier
                        .background(Brush.linearGradient(listOf(extras.glassA, extras.glassB)))
                        .background(
                            Brush.linearGradient(
                                colorStops = arrayOf(
                                    0f to extras.glassHighlight,
                                    0.4f to extras.glassHighlight.copy(alpha = 0f),
                                ),
                            ),
                        )
                } else {
                    Modifier.background(scheme.surface)
                },
            )
            .clickable(
                role = Role.Button,
                onClickLabel = tapHint,
            ) { onCount() }
            .semantics {
                contentDescription = "$countLabel: $countDescription"
                stateDescription = countDescription
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (extras.isLuckyGlass) {
                        listOf(
                            extras.glassHighlight.copy(alpha = 0.32f),
                            scheme.primaryContainer.copy(alpha = 0.30f),
                            extras.gold.copy(alpha = 0.14f),
                        )
                    } else {
                        listOf(
                            scheme.surface,
                            scheme.primaryContainer.copy(alpha = 0.45f),
                            scheme.primary.copy(alpha = 0.12f),
                        )
                    },
                    center = center,
                    radius = radius,
                ),
            )
            val ringRadius = radius - 22.dp.toPx()
            drawCircle(
                color = scheme.onSurface.copy(alpha = 0.075f),
                radius = ringRadius,
                center = center,
                style = Stroke(width = 13.dp.toPx()),
            )
            drawArc(
                brush = if (extras.isLuckyGlass) {
                    Brush.sweepGradient(
                        colors = extras.progressGradient + extras.progressGradient.first(),
                        center = center,
                    )
                } else {
                    SolidColor(extras.gold)
                },
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                size = Size(ringRadius * 2, ringRadius * 2),
                style = Stroke(width = 13.dp.toPx(), cap = StrokeCap.Round),
            )
            if (animatedProgress > 0.005f) {
                val angle = Math.toRadians((-90f + 360f * animatedProgress).toDouble())
                val dotCenter = Offset(
                    center.x + (ringRadius * cos(angle)).toFloat(),
                    center.y + (ringRadius * sin(angle)).toFloat(),
                )
                drawCircle(color = extras.gold.copy(alpha = 0.24f), radius = 11.dp.toPx(), center = dotCenter)
                drawCircle(color = extras.gold, radius = 5.dp.toPx(), center = dotCenter)
                drawCircle(color = scheme.surface, radius = 2.dp.toPx(), center = dotCenter)
            }
            val ticks = 48
            for (index in 0 until ticks) {
                val angle = Math.toRadians((index * (360.0 / ticks)) - 90.0)
                val tickRadius = radius - 5.5.dp.toPx()
                val tickColor = if (index.toFloat() / ticks <= animatedProgress) {
                    extras.gold.copy(alpha = 0.65f)
                } else {
                    scheme.onSurface.copy(alpha = 0.12f)
                }
                drawCircle(
                    color = tickColor,
                    radius = 1.25.dp.toPx(),
                    center = Offset(
                        center.x + (tickRadius * cos(angle)).toFloat(),
                        center.y + (tickRadius * sin(angle)).toFloat(),
                    ),
                )
            }
            drawCircle(
                color = scheme.primary.copy(alpha = 0.06f),
                radius = ringRadius - 22.dp.toPx(),
                center = center,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center),
        ) {
            if (animations) {
                AnimatedContent(
                    targetState = count,
                    transitionSpec = {
                        (fadeIn(tween(120)) + slideInVertically(tween(150)) { it / 4 })
                            .togetherWith(fadeOut(tween(80)))
                    },
                    label = "count",
                ) { value ->
                    CountText(value, context.localizedNumber(value), scheme.onSurface)
                }
            } else {
                CountText(count, countText, scheme.onSurface)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.counter_of_target, targetText),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            val percent = (progress * 100f).toInt().coerceIn(0, 100)
            Surface(
                shape = CircleShape,
                color = extras.gold.copy(alpha = 0.16f),
            ) {
                Text(
                    text = stringResource(R.string.counter_progress_percent, context.localizedNumber(percent)),
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.goldMuted,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun CountText(count: Int, text: String, color: Color) {
    val digits = count.toString().length
    val size = when {
        digits <= 3 -> 58.sp
        digits <= 5 -> 50.sp
        digits <= 7 -> 42.sp
        else -> 34.sp
    }
    LargeNumberText(
        value = count,
        fontSize = size,
        color = color,
    )
}

@Composable
private fun TasbihCounter(
    count: Int,
    target: Int,
    progress: Float,
    animations: Boolean,
    onCount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalSalavatColors.current
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val active = when {
        count == 0 -> -1
        count % 33 == 0 -> 32
        else -> (count % 33) - 1
    }
    val scale = remember { Animatable(1f) }
    LaunchedEffect(count) {
        if (animations && count > 0) {
            scale.snapTo(1f)
            scale.animateTo(1.05f, tween(70))
            scale.animateTo(1f, tween(150))
        }
    }
    val countDescription = stringResource(R.string.counter_announcement, context.localizedNumber(count))
    val tapHint = stringResource(R.string.counter_tap_hint_tasbih)
    val shortcut = when {
        count == 0 -> 0
        count % 33 == 0 -> 33
        else -> count % 33
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(CircleShape)
            .clickable(role = Role.Button, onClickLabel = tapHint) { onCount() }
            .semantics {
                contentDescription = countDescription
                stateDescription = countDescription
                liveRegion = LiveRegionMode.Polite
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        scheme.surface.copy(alpha = 0.98f),
                        scheme.surface,
                        scheme.primaryContainer.copy(alpha = 0.32f),
                    ),
                    center = center,
                    radius = radius,
                ),
            )
            drawCircle(
                color = extras.gold.copy(alpha = 0.16f),
                radius = radius - 5.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            val beadRadius = size.minDimension * 0.385f
            val beadSize = if (size.minDimension < 280.dp.toPx()) 6.5.dp.toPx() else 7.5.dp.toPx()
            drawCircle(
                color = scheme.primary.copy(alpha = 0.16f),
                radius = beadRadius,
                center = center,
                style = Stroke(width = 1.4.dp.toPx()),
            )
            for (index in 0 until 33) {
                val angle = Math.toRadians((index * (360.0 / 33)) - 90.0)
                val beadCenter = Offset(
                    center.x + (beadRadius * cos(angle)).toFloat(),
                    center.y + (beadRadius * sin(angle)).toFloat(),
                )
                val isActive = index == active
                val isPast = active >= 0 && index <= active
                val color = when {
                    isActive -> extras.gold
                    isPast -> extras.gold.copy(alpha = 0.55f)
                    index == 0 -> extras.gold.copy(alpha = 0.32f)
                    else -> when {
                        extras.isLuckyGlass -> scheme.outlineVariant
                        scheme.onSurface.luminance() < 0.5f -> Color(0xFF355346)
                        else -> Color(0xFFF0E6D2)
                    }
                }
                val r = if (index == 0) beadSize * 1.45f else beadSize
                if (isActive) {
                    drawCircle(color = extras.gold.copy(alpha = 0.2f), radius = r * 2.2f, center = beadCenter)
                }
                drawCircle(color = color, radius = r, center = beadCenter)
                if (!isActive) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.28f),
                        radius = r * 0.28f,
                        center = beadCenter - Offset(r * 0.22f, r * 0.22f),
                    )
                }
            }
            // Tassel below the large bead.
            val bottomY = center.y + beadRadius + beadSize * 1.4f
            drawLine(
                color = extras.gold,
                start = Offset(center.x, bottomY),
                end = Offset(center.x, bottomY + size.height * 0.075f),
                strokeWidth = 2.dp.toPx(),
            )
            repeat(5) { i ->
                val spread = (i - 2) * 2.2.dp.toPx()
                drawLine(
                    color = extras.gold.copy(alpha = 0.8f),
                    start = Offset(center.x, bottomY + size.height * 0.06f),
                    end = Offset(center.x + spread, bottomY + size.height * 0.13f),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LargeNumberText(
                value = count,
                fontSize = 54.sp,
                color = scheme.onSurface,
            )
            Text(
                text = stringResource(R.string.counter_of_target, context.localizedNumber(target)),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            val shortcutText = context.localizedNumber(shortcut)
            Text(
                text = stringResource(R.string.counter_tasbih_bead, shortcutText),
                style = MaterialTheme.typography.labelSmall,
                color = extras.goldMuted,
            )
        }
    }
}

@Composable
private fun TargetStatus(state: CounterState?) {
    if (state == null) return
    val extras = LocalSalavatColors.current
    val context = LocalContext.current
    AnimatedVisibility(
        visible = state.isTargetReached,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.94f),
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(extras.gold.copy(alpha = 0.16f))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = extras.gold,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.counter_target_reached),
                style = MaterialTheme.typography.labelLarge,
                color = extras.goldMuted,
            )
        }
    }
    if (!state.isTargetReached && state.target > 0) {
        Text(
            text = stringResource(R.string.counter_remaining, context.localizedNumber(state.remaining)),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CounterActions(
    canUndo: Boolean,
    tasbihMode: Boolean,
    onUndo: () -> Unit,
    onTarget: () -> Unit,
    onReset: () -> Unit,
    onToggleMode: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CounterAction(
            icon = Icons.AutoMirrored.Rounded.Undo,
            label = stringResource(R.string.counter_undo_short),
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier.weight(1f),
        )
        CounterAction(
            icon = Icons.Rounded.Flag,
            label = stringResource(R.string.counter_change_target),
            onClick = onTarget,
            modifier = Modifier.weight(1f),
        )
        CounterAction(
            icon = Icons.Rounded.RestartAlt,
            label = stringResource(R.string.counter_reset_short),
            onClick = onReset,
            modifier = Modifier.weight(1f),
        )
        CounterAction(
            icon = if (tasbihMode) Icons.Rounded.TouchApp else null,
            painter = if (tasbihMode) null else painterResource(R.drawable.ic_tasbih),
            label = stringResource(
                if (tasbihMode) R.string.counter_mode_circle else R.string.counter_mode_tasbih,
            ),
            onClick = onToggleMode,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CounterAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    painter: androidx.compose.ui.graphics.painter.Painter? = null,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val extras = LocalSalavatColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .alpha(if (enabled) 1f else 0.38f),
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            border = androidx.compose.foundation.BorderStroke(1.dp, extras.cardBorder),
            modifier = Modifier.size(50.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp),
                    )
                } else if (painter != null) {
                    Icon(
                        painter = painter,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun DailyGoalCard(
    progress: GoalProgress?,
    onOpenGoals: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalSalavatColors.current
    val context = LocalContext.current
    SalavatCard(
        modifier = modifier.clip(MaterialTheme.shapes.large).clickable(onClick = onOpenGoals),
        contentPadding = 16.dp,
    ) {
        if (progress == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Flag, contentDescription = null, tint = extras.gold)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.counter_goal),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = stringResource(R.string.counter_goal_not_set),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = extras.gold)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(extras.gold.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (progress.isComplete) Icons.Rounded.CheckCircle else Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = extras.gold,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.counter_goal),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (progress.isComplete) {
                            stringResource(R.string.counter_goal_reached)
                        } else {
                            stringResource(
                                R.string.counter_goal_progress,
                                context.localizedNumber(progress.todayCount),
                                context.localizedNumber(progress.goal.target),
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = context.localizedNumber((progress.progress * 100).toInt().coerceIn(0, 100)) + "%",
                    style = MaterialTheme.typography.labelLarge,
                    color = extras.goldMuted,
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape),
                color = if (progress.isComplete) extras.gold else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
            )
            if (!progress.isComplete) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        R.string.counter_goal_hint,
                        context.localizedNumber(progress.remaining),
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun QuickLink(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalSalavatColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        border = androidx.compose.foundation.BorderStroke(1.dp, extras.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = extras.gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

private fun performCountHaptic(view: View) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
    } else {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
}

private class CounterSoundPlayer(context: Context) {
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val soundId: Int = soundPool.load(context, R.raw.tick, 1)

    fun play() {
        soundPool.play(soundId, 0.32f, 0.32f, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }
}
