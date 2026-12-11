package ir.amiraligrr.salavatcounter.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import ir.amiraligrr.salavatcounter.ui.about.AboutScreen
import ir.amiraligrr.salavatcounter.ui.about.LegalDocument
import ir.amiraligrr.salavatcounter.ui.about.LegalScreen
import ir.amiraligrr.salavatcounter.ui.components.BrandMark
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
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
    const val LIBRARY = "library"
    const val HISTORY = "history"
    const val GOALS = "goals"
    const val PREMIUM = "premium"
    const val ABOUT = "about"
    const val LEGAL = "legal/{document}"
    fun legal(document: LegalDocument) = "legal/${document.name.lowercase()}"
}

private val primaryRoutes = setOf(Routes.COUNTER, Routes.STATISTICS, Routes.SETTINGS)

@Composable
fun SalavatApp(container: AppContainer) {
    val settings by container.preferences.settings.collectAsStateWithLifecycle(initialValue = null)
    val current = settings ?: AppSettings()
    val systemDark = isSystemInDarkTheme()
    val dark = when (current.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(current.royalPreviewUntil) {
        now = System.currentTimeMillis()
        while (current.royalPreviewUntil > System.currentTimeMillis()) {
            delay(60_000)
            now = System.currentTimeMillis()
        }
    }
    val royalActive = current.premium.isActiveAt(now) || current.royalPreviewUntil > now

    SalavatTheme(
        themeMode = current.themeMode,
        systemDark = systemDark,
        themeStyle = if (royalActive) current.themeStyle else ThemeStyle.CLASSIC,
    ) {
        val view = LocalView.current
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
        if (settings == null) {
            LoadingCanvas()
            return@SalavatTheme
        }

        val navController = rememberNavController()
        val scope = rememberCoroutineScope()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val route = backStackEntry?.destination?.route
            ?: if (current.onboardingCompleted) Routes.COUNTER else Routes.ONBOARDING
        val showBottomBar = route in primaryRoutes
        val isOnboarding = route == Routes.ONBOARDING
        val needsNavigationInset = !showBottomBar && !isOnboarding

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .then(if (needsNavigationInset) Modifier.navigationBarsPadding() else Modifier),
        ) {
            NavHost(
                navController = navController,
                startDestination = if (current.onboardingCompleted) Routes.COUNTER else Routes.ONBOARDING,
                modifier = Modifier.weight(1f),
                enterTransition = {
                    fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 22 }
                },
                exitTransition = { fadeOut(tween(130)) },
                popEnterTransition = {
                    fadeIn(tween(200)) + slideInVertically(tween(200)) { -it / 26 }
                },
                popExitTransition = {
                    fadeOut(tween(120)) + slideOutVertically(tween(120)) { it / 26 }
                },
            ) {
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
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
                        onOpenHistory = { navController.navigate(Routes.HISTORY) },
                        onOpenGoals = { navController.navigate(Routes.GOALS) },
                        onOpenPremium = { navController.navigate(Routes.PREMIUM) },
                    )
                }
                composable(Routes.STATISTICS) {
                    StatisticsScreen(
                        container = container,
                        onOpenHistory = { navController.navigate(Routes.HISTORY) },
                        onOpenGoals = { navController.navigate(Routes.GOALS) },
                        onOpenCounter = { navigateToTab(navController, Routes.COUNTER) },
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
                composable(Routes.HISTORY) {
                    HistoryScreen(
                        container = container,
                        onBack = { navController.popBackStack() },
                        onGoToCounter = { navigateToTab(navController, Routes.COUNTER) },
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
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            BrandMark(size = 84.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(20.dp))
            CircularProgressIndicator(
                color = LocalSalavatColors.current.gold,
                strokeWidth = 2.dp,
                modifier = Modifier.height(24.dp),
            )
        }
    }
}

@Composable
private fun AppBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit,
) {
    val extras = LocalSalavatColors.current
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
            BottomBarItem(
                selected = currentRoute == Routes.COUNTER,
                label = stringResource(R.string.nav_counter),
                icon = {
                    androidx.compose.material3.Icon(
                        painter = painterResource(R.drawable.ic_tasbih),
                        contentDescription = null,
                    )
                },
                onClick = { onSelect(Routes.COUNTER) },
            )
            BottomBarItem(
                selected = currentRoute == Routes.STATISTICS,
                label = stringResource(R.string.nav_statistics),
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                    )
                },
                onClick = { onSelect(Routes.STATISTICS) },
            )
            BottomBarItem(
                selected = currentRoute == Routes.SETTINGS,
                label = stringResource(R.string.nav_settings),
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                    )
                },
                onClick = { onSelect(Routes.SETTINGS) },
            )
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BottomBarItem(
    selected: Boolean,
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val extras = LocalSalavatColors.current
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        label = { Text(label) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = extras.goldMuted,
            selectedTextColor = MaterialTheme.colorScheme.onSurface,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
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
