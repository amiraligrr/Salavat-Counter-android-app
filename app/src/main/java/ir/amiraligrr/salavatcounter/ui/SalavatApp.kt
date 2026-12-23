package ir.amiraligrr.salavatcounter.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.AppSettings
import ir.amiraligrr.salavatcounter.core.ThemeMode
import ir.amiraligrr.salavatcounter.core.ThemeStyle
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.ui.about.AboutScreen
import ir.amiraligrr.salavatcounter.ui.about.LegalDocument
import ir.amiraligrr.salavatcounter.ui.about.LegalScreen
import ir.amiraligrr.salavatcounter.ui.components.ArionPoweredGlassBadge
import ir.amiraligrr.salavatcounter.ui.components.BrandMark
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.luckyGlass
import ir.amiraligrr.salavatcounter.ui.counter.CounterScreen
import ir.amiraligrr.salavatcounter.ui.goals.GoalsScreen
import ir.amiraligrr.salavatcounter.ui.history.HistoryScreen
import ir.amiraligrr.salavatcounter.ui.library.DhikrLibraryScreen
import ir.amiraligrr.salavatcounter.ui.onboarding.OnboardingScreen
import ir.amiraligrr.salavatcounter.ui.premium.PremiumScreen
import ir.amiraligrr.salavatcounter.ui.settings.SettingsScreen
import ir.amiraligrr.salavatcounter.ui.statistics.StatisticsScreen
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.SalavatTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object Routes {
    const val ONBOARDING = "onboarding"
    const val COUNTER = "counter"
    const val STATISTICS = "statistics"
    const val SETTINGS = "settings"
    const val HISTORY = "history"
    const val LIBRARY = "library"
    const val GOALS = "goals"
    const val PREMIUM = "premium"
    const val ABOUT = "about"
    const val LEGAL = "legal/{document}"
    fun legal(document: LegalDocument) = "legal/${document.name.lowercase()}"
}

private val primaryRoutes = setOf(Routes.COUNTER, Routes.STATISTICS, Routes.HISTORY, Routes.SETTINGS)

@Composable
fun SalavatApp(container: AppContainer) {
    val settings by container.preferences.settings.collectAsStateWithLifecycle(initialValue = null)
    val current = settings ?: AppSettings()
    val account by container.accountRepository.state.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val dark = when (current.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val royalActive = current.premium.isActiveAt(System.currentTimeMillis()) ||
        current.royalPreviewUntil > System.currentTimeMillis()
    val activeThemeStyle = when {
        current.themeStyle == ThemeStyle.ROYAL_GOLD && !royalActive -> ThemeStyle.LUCKY_GLASS
        else -> current.themeStyle
    }
    var showIntro by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2_000)
        showIntro = false
    }
    LaunchedEffect(
        current.language,
        current.themeMode,
        activeThemeStyle,
        current.premium,
        account.isSignedIn,
    ) {
        ArionTelemetry.updateContext(
            language = current.language.name.lowercase(),
            themeMode = current.themeMode.name.lowercase(),
            themeStyle = activeThemeStyle.name.lowercase(),
            isPremium = current.premium.isActiveAt(System.currentTimeMillis()),
            isSignedIn = account.isSignedIn,
        )
    }

    SalavatTheme(
        themeMode = current.themeMode,
        systemDark = systemDark,
        themeStyle = activeThemeStyle,
        animationsEnabled = current.animationsEnabled,
    ) {
        val view = LocalView.current
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark && !showIntro
            controller.isAppearanceLightNavigationBars = !dark && !showIntro
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            if (settings == null) {
                LoadingCanvas()
            } else {
                AppNavigation(
                    container = container,
                    current = current,
                )
            }
            AnimatedVisibility(
                visible = showIntro,
                enter = fadeIn(tween(0)),
                exit = fadeOut(tween(400)) + scaleOut(targetScale = 1.035f, animationSpec = tween(400)),
            ) {
                AppIntroOverlay()
            }
        }
    }
}

@Composable
private fun AppNavigation(
    container: AppContainer,
    current: AppSettings,
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
        ?: if (current.onboardingCompleted) Routes.COUNTER else Routes.ONBOARDING
    val showBottomBar = route in primaryRoutes
    val isOnboarding = route == Routes.ONBOARDING
    val needsNavigationInset = !showBottomBar && !isOnboarding

    LaunchedEffect(route, backStackEntry?.arguments?.getString("document"), current.onboardingCompleted) {
        val document = backStackEntry?.arguments?.getString("document")?.lowercase()
        val screenName = when (route) {
            Routes.LEGAL -> if (document == "notices") "legal_notices" else "legal_privacy"
            else -> route
        }
        ArionTelemetry.screen(screenName)
    }

    SalavatBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (needsNavigationInset) Modifier.navigationBarsPadding() else Modifier),
        ) {
        NavHost(
            navController = navController,
            startDestination = if (current.onboardingCompleted) Routes.COUNTER else Routes.ONBOARDING,
            modifier = Modifier.weight(1f),
            enterTransition = {
                fadeIn(tween(460)) + slideInVertically(tween(520)) { it / 22 }
            },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = {
                fadeIn(tween(420)) + slideInVertically(tween(480)) { -it / 26 }
            },
            popExitTransition = {
                fadeOut(tween(180)) + slideOutVertically(tween(240)) { it / 26 }
            },
        ) {
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    container = container,
                    initialLanguage = if (current.language == ir.amiraligrr.salavatcounter.core.LanguageOption.ENGLISH) {
                        ir.amiraligrr.salavatcounter.core.LanguageOption.ENGLISH
                    } else {
                        ir.amiraligrr.salavatcounter.core.LanguageOption.PERSIAN
                    },
                    initialTheme = current.themeMode,
                    onFinished = { language, theme ->
                        scope.launch {
                            container.preferences.completeOnboarding(language, theme)
                            navController.navigate(Routes.COUNTER) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    },
                )
            }
            composable(Routes.COUNTER) {
                CounterScreen(
                    container = container,
                    onOpenLibrary = { navController.navigate(Routes.LIBRARY) },
                    onOpenStatistics = { navigateToTab(navController, Routes.STATISTICS) },
                    onOpenHistory = { navigateToTab(navController, Routes.HISTORY) },
                    onOpenGoals = { navController.navigate(Routes.GOALS) },
                    onOpenPremium = { navController.navigate(Routes.PREMIUM) },
                )
            }
            composable(Routes.STATISTICS) {
                StatisticsScreen(
                    container = container,
                    onOpenHistory = { navigateToTab(navController, Routes.HISTORY) },
                    onOpenGoals = { navController.navigate(Routes.GOALS) },
                    onOpenCounter = { navigateToTab(navController, Routes.COUNTER) },
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(
                    container = container,
                    onBack = null,
                    onGoToCounter = { navigateToTab(navController, Routes.COUNTER) },
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    container = container,
                    onOpenPremium = { navController.navigate(Routes.PREMIUM) },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                    onOpenPrivacy = { navController.navigate(Routes.legal(LegalDocument.PRIVACY)) },
                    onOpenNotices = { navController.navigate(Routes.legal(LegalDocument.NOTICES)) },
                )
            }
            composable(Routes.LIBRARY) {
                DhikrLibraryScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onDhikrSelected = { navController.popBackStack() },
                )
            }
            composable(Routes.GOALS) {
                GoalsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.PREMIUM) {
                PremiumScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.ABOUT) {
                AboutScreen(
                    onBack = { navController.popBackStack() },
                    onOpenPrivacy = { navController.navigate(Routes.legal(LegalDocument.PRIVACY)) },
                    onOpenNotices = { navController.navigate(Routes.legal(LegalDocument.NOTICES)) },
                )
            }
            composable(
                route = Routes.LEGAL,
                arguments = listOf(navArgument("document") { type = NavType.StringType }),
            ) { entry ->
                val document = entry.arguments?.getString("document")
                    ?.let { runCatching { LegalDocument.valueOf(it.uppercase()) }.getOrNull() }
                    ?: LegalDocument.PRIVACY
                LegalScreen(
                    document = document,
                    onBack = { navController.popBackStack() },
                )
            }
        }
        if (showBottomBar) {
            AppBottomBar(
                currentRoute = route,
                onSelect = { target -> navigateToTab(navController, target) },
            )
        }
        }
    }
}

@Composable
private fun LoadingCanvas() {
    SalavatBackdrop {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BrandMark(size = 84.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(18.dp))
            CircularProgressIndicator(
                color = LocalSalavatColors.current.gold,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(14.dp))
            ArionPoweredGlassBadge()
            Spacer(Modifier.height(6.dp))
            ArionAcronymCaption(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f))
        }
    }
}

/**
 * Full-screen cold-start intro for Lucky Glass / Aurora Violet-Cyan.
 * Deep navy aurora base, glass-framed logo, Salavat Counter title + tagline, a "Powered by ARION"
 * glass capsule and a violet→purple→cyan progress bar; exits with a 400 ms fade/scale.
 */
@Composable
private fun AppIntroOverlay() {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(1_800, easing = FastOutSlowInEasing))
    }
    val noInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090B14))
            .clickable(
                interactionSource = noInteraction,
                indication = null,
                onClick = {},
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val span = maxOf(size.width, size.height)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3D8B5CF6), Color.Transparent),
                    center = Offset(size.width * 0.12f, -size.height * 0.08f),
                    radius = span * 0.78f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2900D9FF), Color.Transparent),
                    center = Offset(size.width, size.height * 0.02f),
                    radius = size.width * 0.88f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x29A855F7), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 1.04f),
                    radius = size.width * 0.98f,
                ),
            )
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .shadow(
                        elevation = 26.dp,
                        shape = RoundedCornerShape(32.dp),
                        ambientColor = Color(0x668B5CF6),
                        spotColor = Color(0x8800D9FF),
                    )
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xF0222740), Color(0xE6111424)),
                        ),
                    )
                    .background(
                        Brush.linearGradient(
                            colorStops = arrayOf(
                                0f to Color(0x40FFFFFF),
                                0.45f to Color.Transparent,
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(Color(0x40FFFFFF), Color(0x30A855F7), Color(0x2400D9FF)),
                        ),
                        shape = RoundedCornerShape(32.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                BrandMark(size = 84.dp, showBorder = false)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    letterSpacing = (-0.02).em,
                ),
                color = Color(0xFFF5F5FA),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.intro_tagline),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color(0xFF9292AC),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(22.dp))
            ArionPoweredGlassBadge()
            Spacer(Modifier.height(7.dp))
            ArionAcronymCaption()
            Spacer(Modifier.height(26.dp))
            Box(
                modifier = Modifier
                    .width(210.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF8B5CF6), Color(0xFFC084FC), Color(0xFF00D9FF)),
                            ),
                        ),
                )
            }
        }
    }
}


@Composable
private fun ArionAcronymCaption(modifier: Modifier = Modifier, color: Color = Color(0xFF9292AC)) {
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr,
    ) {
        Text(
            text = stringResource(R.string.arion_acronym),
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.25.sp,
                lineHeight = 14.sp,
            ),
            color = color,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        )
    }
}

@Composable
private fun AppBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit,
) {
    val extras = LocalSalavatColors.current
    val items = listOf(
        BottomItem(Routes.COUNTER, R.string.nav_counter, {
            androidx.compose.material3.Icon(
                painter = painterResource(R.drawable.ic_tasbih),
                contentDescription = null,
            )
        }),
        BottomItem(Routes.STATISTICS, R.string.nav_statistics, {
            Icon(imageVector = Icons.Rounded.BarChart, contentDescription = null)
        }),
        BottomItem(Routes.HISTORY, R.string.history_title, {
            Icon(imageVector = Icons.Rounded.History, contentDescription = null)
        }),
        BottomItem(Routes.SETTINGS, R.string.nav_settings, {
            Icon(imageVector = Icons.Rounded.Settings, contentDescription = null)
        }),
    )
    if (extras.isLuckyGlass) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .luckyGlass(
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 24.dp,
                    )
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    GlassBottomBarItem(
                        selected = currentRoute == item.route,
                        label = stringResource(item.label),
                        icon = { item.icon() },
                        onClick = { onSelect(item.route) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    } else {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            tonalElevation = 0.dp,
        ) {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                windowInsets = NavigationBarDefaults.windowInsets,
            ) {
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = { onSelect(item.route) },
                        icon = { item.icon() },
                        label = { Text(stringResource(item.label)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = extras.goldMuted,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        }
    }
}

private data class BottomItem(
    val route: String,
    val label: Int,
    val icon: @Composable () -> Unit,
)

@Composable
private fun GlassBottomBarItem(
    selected: Boolean,
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalSalavatColors.current
    val shape = RoundedCornerShape(18.dp)
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .then(
                if (selected) {
                    Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    extras.gold.copy(alpha = 0.28f),
                                    extras.accentSecondary.copy(alpha = 0.12f),
                                ),
                            ),
                        )
                        .border(1.dp, extras.gold.copy(alpha = 0.42f), shape)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(21.dp)
                .graphicsLayer { alpha = if (selected) 1f else 0.72f },
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides if (selected) extras.goldMuted else scheme.onSurfaceVariant,
            ) {
                icon()
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

private fun navigateToTab(navController: androidx.navigation.NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
