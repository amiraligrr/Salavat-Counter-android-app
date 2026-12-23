package ir.amiraligrr.salavatcounter.ui.onboarding

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.LanguageOption
import ir.amiraligrr.salavatcounter.core.ThemeMode
import ir.amiraligrr.salavatcounter.core.findActivity
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.ui.arion.arionLoginErrorText
import ir.amiraligrr.salavatcounter.ui.components.BrandMark
import ir.amiraligrr.salavatcounter.ui.components.PrimaryCtaButton
import ir.amiraligrr.salavatcounter.ui.components.PrimaryCtaText
import ir.amiraligrr.salavatcounter.ui.components.SecondaryCtaButton
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.theme.Amiri
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing
import ir.amiraligrr.salavatcounter.ui.theme.Vazirmatn
import kotlinx.coroutines.launch

private data class OnboardingPage(val titleRes: Int, val bodyRes: Int, val illustration: Int)

private val pages = listOf(
    OnboardingPage(R.string.onboarding_page_one_title, R.string.onboarding_page_one_body, 0),
    OnboardingPage(R.string.onboarding_page_two_title, R.string.onboarding_page_two_body, 1),
    OnboardingPage(R.string.onboarding_page_three_title, R.string.onboarding_page_three_body, 2),
)

@Composable
fun OnboardingScreen(
    container: AppContainer,
    initialLanguage: LanguageOption,
    initialTheme: ThemeMode,
    onFinished: (LanguageOption, ThemeMode) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val activity = LocalContext.current.findActivity()
    val accountState by container.accountRepository.state.collectAsStateWithLifecycle()
    val isLast = pagerState.currentPage == pages.lastIndex
    var selectedLanguage by rememberSaveable { mutableStateOf(initialLanguage) }
    var selectedTheme by rememberSaveable { mutableStateOf(initialTheme) }
    var arionRequested by rememberSaveable { mutableStateOf(false) }
    val finish = {
        ArionTelemetry.event(
            "onboarding_completed",
            mapOf(
                "language" to selectedLanguage.name.lowercase(),
                "theme_mode" to selectedTheme.name.lowercase(),
            ),
        )
        onFinished(selectedLanguage, selectedTheme)
    }
    LaunchedEffect(accountState.isSignedIn, arionRequested) {
        if (arionRequested && accountState.isSignedIn) {
            arionRequested = false
            finish()
        }
    }

    SalavatBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandMark(size = 42.dp)
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = {
                        ArionTelemetry.event("onboarding_guest_selected", mapOf("source" to "skip"))
                        finish()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { page ->
                OnboardingPageContent(
                    page = pages[page],
                    pageIndex = page,
                    isActive = pagerState.currentPage == page,
                    selectedLanguage = selectedLanguage,
                    selectedTheme = selectedTheme,
                    onLanguageSelected = {
                        if (it != selectedLanguage) {
                            selectedLanguage = it
                            ArionTelemetry.event("onboarding_language_selected", mapOf("language" to it.name.lowercase()))
                        }
                    },
                    onThemeSelected = {
                        if (it != selectedTheme) {
                            selectedTheme = it
                            ArionTelemetry.event("onboarding_theme_selected", mapOf("theme_mode" to it.name.lowercase()))
                        }
                    },
                )
            }

            val indicatorDescription = stringResource(
                R.string.onboarding_indicator,
                pagerState.currentPage + 1,
                pages.size,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 12.dp)
                    .semantics { contentDescription = indicatorDescription },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                pages.indices.forEach { index ->
                    val width by animateIntAsState(
                        targetValue = if (index == pagerState.currentPage) 26 else 8,
                        animationSpec = tween(240),
                        label = "indicator",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .width(width.dp)
                            .height(8.dp)
                            .background(
                                color = if (index == pagerState.currentPage) {
                                    LocalSalavatColors.current.gold
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                                },
                                shape = CircleShape,
                            ),
                    )
                }
            }

            if (isLast) {
                PrimaryCtaButton(
                    onClick = {
                        if (accountState.isSignedIn) {
                            finish()
                        } else {
                            container.accountRepository.clearError()
                            arionRequested = true
                            ArionTelemetry.event("onboarding_arion_login_clicked")
                            activity?.let(container.accountRepository::login)
                        }
                    },
                    modifier = Modifier.padding(horizontal = 28.dp),
                    enabled = accountState.loginAvailable && !accountState.isBusy && activity != null,
                    height = 56.dp,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    if (accountState.isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    PrimaryCtaText(
                        stringResource(
                            when {
                                accountState.isBusy -> R.string.arion_signing_in
                                accountState.isSignedIn -> R.string.onboarding_arion_continue
                                else -> R.string.arion_sign_in
                            },
                        ),
                    )
                }
                if (!accountState.loginAvailable) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.arion_login_disabled),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp),
                    )
                } else {
                    accountState.lastError?.let { error ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = arionLoginErrorText(error),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                val guestColor = if (LocalSalavatColors.current.isLuckyGlass) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.primary
                }
                SecondaryCtaButton(
                    onClick = {
                        arionRequested = false
                        ArionTelemetry.event("onboarding_guest_selected", mapOf("source" to "button"))
                        finish()
                    },
                    modifier = Modifier.padding(horizontal = 28.dp),
                    height = 56.dp,
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = guestColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.onboarding_guest),
                        style = MaterialTheme.typography.titleMedium,
                        color = guestColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.onboarding_arion_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                )
            } else {
                PrimaryCtaButton(
                    onClick = {
                        val next = (pagerState.currentPage + 1).coerceAtMost(pages.lastIndex)
                        ArionTelemetry.event(
                            "onboarding_step_viewed",
                            mapOf("step" to next + 1, "total" to pages.size),
                        )
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    modifier = Modifier.padding(horizontal = 28.dp),
                    height = 58.dp,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    PrimaryCtaText(stringResource(R.string.onboarding_next))
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    pageIndex: Int,
    isActive: Boolean,
    selectedLanguage: LanguageOption,
    selectedTheme: ThemeMode,
    onLanguageSelected: (LanguageOption) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Spacer(Modifier.height(12.dp))
        if (pageIndex != pages.lastIndex) {
            OnboardingIllustration(type = page.illustration, animated = isActive)
            Spacer(Modifier.height(20.dp))
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = LocalSalavatColors.current.goldMuted,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = LocalSalavatColors.current.goldMuted,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        Text(
            text = stringResource(page.titleRes),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = stringResource(page.bodyRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        if (pageIndex == pages.lastIndex) {
            Spacer(Modifier.height(18.dp))
            SalavatCard(
                contentPadding = 0.dp,
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = stringResource(R.string.settings_language),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedLanguage == LanguageOption.PERSIAN,
                            onClick = { onLanguageSelected(LanguageOption.PERSIAN) },
                            label = { Text(stringResource(R.string.settings_language_fa)) },
                        )
                        FilterChip(
                            selected = selectedLanguage == LanguageOption.ENGLISH,
                            onClick = { onLanguageSelected(LanguageOption.ENGLISH) },
                            label = { Text(stringResource(R.string.settings_language_en)) },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.settings_theme),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemeMode.SYSTEM to R.string.settings_theme_system,
                            ThemeMode.LIGHT to R.string.settings_theme_light,
                            ThemeMode.DARK to R.string.settings_theme_dark,
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = selectedTheme == mode,
                                onClick = { onThemeSelected(mode) },
                                label = { Text(stringResource(label)) },
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun OnboardingIllustration(type: Int, animated: Boolean) {
    val extras = LocalSalavatColors.current
    val transition = rememberInfiniteTransition(label = "onboardingGlow")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "pulse",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(252.dp)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(extras.gold.copy(alpha = 0.16f), Color.Transparent),
                ),
                radius = size.minDimension * 0.62f,
            )
        }
        Box(
            modifier = Modifier
                .size(216.dp)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                        ),
                    ),
                    shape = RoundedCornerShape(72.dp),
                )
                .border(1.dp, extras.cardBorder, RoundedCornerShape(72.dp)),
            contentAlignment = Alignment.Center,
        ) {
            when (type) {
                0 -> TasbihIllustration(pulse = if (animated) pulse else 1f)
                1 -> ProgressIllustration(pulse = if (animated) pulse else 1f)
                else -> PersonalizationIllustration()
            }
        }
    }
}

@Composable
private fun TasbihIllustration(pulse: Float) {
    val extras = LocalSalavatColors.current
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier.size(200.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.36f
            for (index in 0 until 25) {
                val angle = (index / 25f) * 2f * Math.PI - Math.PI / 2f
                val beadCenter = Offset(
                    center.x + (radius * Math.cos(angle)).toFloat(),
                    center.y + (radius * Math.sin(angle)).toFloat(),
                )
                drawCircle(
                    color = if (index == 3) {
                        extras.gold
                    } else if (extras.isLuckyGlass) {
                        extras.glassHighlight.copy(alpha = 0.82f)
                    } else {
                        Color(0xFFF1E6CC)
                    },
                    radius = if (index == 3) 10.dp.toPx() else 7.2.dp.toPx(),
                    center = beadCenter,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = 2.2.dp.toPx(),
                    center = beadCenter - Offset(2.dp.toPx(), 2.dp.toPx()),
                )
            }
            drawCircle(
                color = primary.copy(alpha = 0.12f),
                radius = size.minDimension * 0.27f * pulse,
                center = center,
            )
            drawArc(
                color = extras.gold,
                startAngle = -90f,
                sweepAngle = 245f,
                useCenter = false,
                topLeft = Offset(center.x - size.minDimension * 0.22f, center.y - size.minDimension * 0.22f),
                size = Size(size.minDimension * 0.44f, size.minDimension * 0.44f),
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(
            text = "33",
            style = MaterialTheme.typography.displaySmall.copy(fontFamily = Vazirmatn),
            color = primary,
        )
    }
}

@Composable
private fun ProgressIllustration(pulse: Float) {
    val extras = LocalSalavatColors.current
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier.size(200.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.3f
            drawCircle(
                color = primary.copy(alpha = 0.09f),
                radius = radius * pulse,
                center = center,
            )
            drawCircle(
                color = extras.gold.copy(alpha = 0.18f),
                radius = radius,
                center = center,
                style = Stroke(width = 14.dp.toPx()),
            )
            drawArc(
                color = extras.gold,
                startAngle = -90f,
                sweepAngle = 252f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
            )
            val barBottom = size.height * 0.85f
            val barWidth = 10.dp.toPx()
            val gap = 9.dp.toPx()
            val heights = listOf(18f, 26f, 22f, 34f, 46f, 38f, 54f)
            var x = center.x - (barWidth * 7 + gap * 6) / 2f
            heights.forEachIndexed { index, height ->
                drawRoundRect(
                    color = if (index == heights.lastIndex) extras.gold else primary.copy(alpha = 0.3f),
                    topLeft = Offset(x, barBottom - height.dp.toPx()),
                    size = Size(barWidth, height.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f),
                )
                x += barWidth + gap
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "70%",
                style = MaterialTheme.typography.displaySmall.copy(fontFamily = Vazirmatn),
                color = primary,
            )
            Text(
                text = "✦",
                style = MaterialTheme.typography.titleLarge,
                color = extras.gold,
            )
        }
    }
}

@Composable
private fun PersonalizationIllustration() {
    val extras = LocalSalavatColors.current
    Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 10.dp, top = 18.dp)
                .size(width = 118.dp, height = 154.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(26.dp))
                .border(1.dp, extras.gold.copy(alpha = 0.3f), RoundedCornerShape(26.dp)),
        ) {
            Column(Modifier.padding(14.dp)) {
                Icon(Icons.Rounded.LightMode, contentDescription = null, tint = extras.goldMuted)
                Spacer(Modifier.height(10.dp))
                Text("Aa", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = stringResource(R.string.settings_language_en),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 6.dp, bottom = 14.dp)
                .size(width = 134.dp, height = 168.dp)
                .background(
                    if (extras.isLuckyGlass) extras.heroCardGradient.last() else Color(0xFF075B3D),
                    RoundedCornerShape(28.dp),
                )
                .border(1.dp, extras.gold.copy(alpha = 0.5f), RoundedCornerShape(28.dp)),
        ) {
            Column(Modifier.padding(16.dp)) {
                Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = extras.gold)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.onboarding_illustration_dhikr),
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = Amiri),
                    color = if (extras.isLuckyGlass) Color(0xFFF5F5FA) else Color(0xFFF5F0E5),
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .background(extras.gold, CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_language_fa),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF043B2A),
                        )
                    }
                    Box(
                        Modifier
                            .border(1.dp, extras.gold.copy(alpha = 0.5f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "EN",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (extras.isLuckyGlass) Color(0xFFF5F5FA) else Color(0xFFF5F0E5),
                        )
                    }
                }
            }
        }
    }
}
