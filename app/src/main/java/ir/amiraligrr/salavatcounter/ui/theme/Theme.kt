package ir.amiraligrr.salavatcounter.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import ir.amiraligrr.salavatcounter.core.ThemeMode
import ir.amiraligrr.salavatcounter.core.ThemeStyle

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

val LuckyGlassShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

object Spacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val huge = 40.dp
}

val LocalSalavatColors = staticCompositionLocalOf { LightExtraColors }
val LocalAppAnimations = staticCompositionLocalOf { true }

@Composable
fun SalavatTheme(
    themeMode: ThemeMode,
    systemDark: Boolean,
    themeStyle: ThemeStyle = ThemeStyle.LUCKY_GLASS,
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val isPersian = LocalConfiguration.current.locales[0].language == "fa"
    val colorScheme = when (themeStyle) {
        ThemeStyle.LUCKY_GLASS -> if (dark) LuckyGlassDarkColors else LuckyGlassLightColors
        ThemeStyle.CLASSIC -> if (dark) DarkColors else LightColors
        ThemeStyle.ROYAL_GOLD -> if (dark) RoyalGoldDarkColors else RoyalGoldLightColors
    }
    val extras = when (themeStyle) {
        ThemeStyle.LUCKY_GLASS -> if (dark) LuckyGlassDarkExtra else LuckyGlassLightExtra
        ThemeStyle.CLASSIC -> if (dark) DarkExtraColors else LightExtraColors
        ThemeStyle.ROYAL_GOLD -> if (dark) RoyalGoldDarkExtra else RoyalGoldLightExtra
    }
    val shapes = if (themeStyle == ThemeStyle.LUCKY_GLASS) LuckyGlassShapes else AppShapes
    val typography = if (themeStyle == ThemeStyle.LUCKY_GLASS) {
        if (isPersian) LuckyGlassTypographyFa else LuckyGlassTypographyEn
    } else {
        AppTypography
    }
    CompositionLocalProvider(
        LocalSalavatColors provides extras,
        LocalAppAnimations provides animationsEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
