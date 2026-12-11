package ir.amiraligrr.salavatcounter.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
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

@Composable
fun SalavatTheme(
    themeMode: ThemeMode,
    systemDark: Boolean,
    themeStyle: ThemeStyle = ThemeStyle.CLASSIC,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = when (themeStyle) {
        ThemeStyle.CLASSIC -> if (dark) DarkColors else LightColors
        ThemeStyle.ROYAL_GOLD -> if (dark) RoyalGoldDarkColors else RoyalGoldLightColors
    }
    val extras = when (themeStyle) {
        ThemeStyle.CLASSIC -> if (dark) DarkExtraColors else LightExtraColors
        ThemeStyle.ROYAL_GOLD -> if (dark) RoyalGoldDarkExtra else RoyalGoldLightExtra
    }
    CompositionLocalProvider(LocalSalavatColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography as Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
