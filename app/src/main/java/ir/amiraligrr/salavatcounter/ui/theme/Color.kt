package ir.amiraligrr.salavatcounter.ui.theme

import androidx.compose.ui.graphics.Color

// Brand palette taken from the supplied artwork.
val Emerald = Color(0xFF075B3D)
val DeepEmerald = Color(0xFF043B2A)
val Gold = Color(0xFFD9AC52)
val Ivory = Color(0xFFF5F0E5)
val WarmWhite = Color(0xFFFFFCF5)
val Ink = Color(0xFF17211B)
val DarkBackground = Color(0xFF061A13)
val DarkSurface = Color(0xFF0B241A)
val DarkSurfaceHigh = Color(0xFF113225)
val PaleGreen = Color(0xFFD8EFE3)
val PaleGold = Color(0xFFF6E7C5)
val Success = Color(0xFF2E7D5B)

val LightColors = androidx.compose.material3.lightColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    primaryContainer = PaleGreen,
    onPrimaryContainer = Color(0xFF002115),
    inversePrimary = Color(0xFF8ED8B5),
    secondary = Color(0xFF9A7226),
    onSecondary = Color.White,
    secondaryContainer = PaleGold,
    onSecondaryContainer = Color(0xFF2E240A),
    tertiary = Color(0xFF4C6357),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFE9DA),
    onTertiaryContainer = Color(0xFF092016),
    background = Color(0xFFF7F3EA),
    onBackground = Ink,
    surface = WarmWhite,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE8E3D7),
    onSurfaceVariant = Color(0xFF4A554D),
    surfaceTint = Emerald,
    inverseSurface = Color(0xFF2C322E),
    inverseOnSurface = Color(0xFFEFF1EC),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF7C837B),
    outlineVariant = Color(0xFFD5D9D1),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFCF5),
    surfaceDim = Color(0xFFE7E3D8),
    surfaceContainer = Color(0xFFF3EEE3),
    surfaceContainerHigh = Color(0xFFEDE8DD),
    surfaceContainerHighest = Color(0xFFE6E1D6),
    surfaceContainerLow = Color(0xFFF9F5EC),
    surfaceContainerLowest = Color.White,
)

val DarkColors = androidx.compose.material3.darkColorScheme(
    primary = Color(0xFF8ED8B5),
    onPrimary = Color(0xFF003823),
    primaryContainer = Color(0xFF0A4D34),
    onPrimaryContainer = Color(0xFFACEFC9),
    inversePrimary = Emerald,
    secondary = Color(0xFFE8C77D),
    onSecondary = Color(0xFF3E2E08),
    secondaryContainer = Color(0xFF564416),
    onSecondaryContainer = Color(0xFFFFE1A3),
    tertiary = Color(0xFF9CCFB7),
    onTertiary = Color(0xFF09372A),
    tertiaryContainer = Color(0xFF1C4D3C),
    onTertiaryContainer = Color(0xFFB9EFD6),
    background = DarkBackground,
    onBackground = Color(0xFFDDEAE1),
    surface = DarkSurface,
    onSurface = Color(0xFFDDEAE1),
    surfaceVariant = Color(0xFF20372C),
    onSurfaceVariant = Color(0xFFB9C9BE),
    surfaceTint = Color(0xFF8ED8B5),
    inverseSurface = Color(0xFFDDEAE1),
    inverseOnSurface = Color(0xFF18241D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF84968B),
    outlineVariant = Color(0xFF344A3E),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF1A3A2B),
    surfaceDim = Color(0xFF061A13),
    surfaceContainer = Color(0xFF0C241A),
    surfaceContainerHigh = Color(0xFF112D21),
    surfaceContainerHighest = Color(0xFF173529),
    surfaceContainerLow = Color(0xFF0A2118),
    surfaceContainerLowest = Color(0xFF04150F),
)

data class SalavatExtraColors(
    val gold: Color,
    val goldMuted: Color,
    val heroGradient: List<Color>,
    val pattern: Color,
    val cardBorder: Color,
    val emeraldDeep: Color,
    val success: Color,
)

val LightExtraColors = SalavatExtraColors(
    gold = Gold,
    goldMuted = Color(0xFF9A7226),
    heroGradient = listOf(Color(0xFFF9F5EC), Color(0xFFF3EDDF)),
    pattern = Color(0xFF075B3D),
    cardBorder = Color(0xFFD9AC52).copy(alpha = 0.25f),
    emeraldDeep = DeepEmerald,
    success = Success,
)

val DarkExtraColors = SalavatExtraColors(
    gold = Gold,
    goldMuted = Color(0xFFE8C77D),
    heroGradient = listOf(Color(0xFF081F16), Color(0xFF04150F)),
    pattern = Color(0xFF8ED8B5),
    cardBorder = Color(0xFFD9AC52).copy(alpha = 0.22f),
    emeraldDeep = DeepEmerald,
    success = Color(0xFF7FD8B0),
)


/**
 * Premium Royal Gold palette. Warm ivory paper + deep emerald ink in light mode,
 * and a lacquered near-black emerald with brighter gold in dark mode.
 */
val RoyalGoldLightColors = androidx.compose.material3.lightColorScheme(
    primary = Color(0xFF7A5718),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6E3B4),
    onPrimaryContainer = Color(0xFF2A1E04),
    secondary = Emerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8EFE3),
    onSecondaryContainer = Color(0xFF002115),
    tertiary = Color(0xFF5A5345),
    onTertiary = Color.White,
    background = Color(0xFFFBF6E9),
    onBackground = Color(0xFF211D14),
    surface = Color(0xFFFFFBF2),
    onSurface = Color(0xFF211D14),
    surfaceVariant = Color(0xFFEDE5D2),
    onSurfaceVariant = Color(0xFF4F483B),
    surfaceTint = Color(0xFF7A5718),
    inverseSurface = Color(0xFF373023),
    inverseOnSurface = Color(0xFFFBF1E0),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF827767),
    outlineVariant = Color(0xFFD8CFBD),
    scrim = Color.Black,
    surfaceBright = Color(0xFFFFFBF2),
    surfaceDim = Color(0xFFEAE2D1),
    surfaceContainer = Color(0xFFF6F0E2),
    surfaceContainerHigh = Color(0xFFF0E9DA),
    surfaceContainerHighest = Color(0xFFEAE2D2),
    surfaceContainerLow = Color(0xFFFAF5EA),
    surfaceContainerLowest = Color.White,
)

val RoyalGoldDarkColors = androidx.compose.material3.darkColorScheme(
    primary = Color(0xFFF0CC7D),
    onPrimary = Color(0xFF3F2D04),
    primaryContainer = Color(0xFF59430F),
    onPrimaryContainer = Color(0xFFFFE6A6),
    secondary = Color(0xFF8ED8B5),
    onSecondary = Color(0xFF003823),
    secondaryContainer = Color(0xFF0A4D34),
    onSecondaryContainer = Color(0xFFACEFC9),
    tertiary = Color(0xFFD6C7AB),
    onTertiary = Color(0xFF3A3122),
    background = Color(0xFF17130C),
    onBackground = Color(0xFFEDE5D7),
    surface = Color(0xFF211B10),
    onSurface = Color(0xFFEDE5D7),
    surfaceVariant = Color(0xFF352D1F),
    onSurfaceVariant = Color(0xFFD0C4B1),
    surfaceTint = Color(0xFFF0CC7D),
    inverseSurface = Color(0xFFEDE5D7),
    inverseOnSurface = Color(0xFF211B10),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF948A78),
    outlineVariant = Color(0xFF4B4233),
    scrim = Color.Black,
    surfaceBright = Color(0xFF3C3323),
    surfaceDim = Color(0xFF17130C),
    surfaceContainer = Color(0xFF221C11),
    surfaceContainerHigh = Color(0xFF2A2316),
    surfaceContainerHighest = Color(0xFF332B1C),
    surfaceContainerLow = Color(0xFF1D170D),
    surfaceContainerLowest = Color(0xFF110E08),
)

val RoyalGoldLightExtra = SalavatExtraColors(
    gold = Color(0xFFB9872F),
    goldMuted = Color(0xFF7A5718),
    heroGradient = listOf(Color(0xFFFBF6E9), Color(0xFFF4EAD3)),
    pattern = Color(0xFF7A5718),
    cardBorder = Color(0xFFB9872F).copy(alpha = 0.26f),
    emeraldDeep = DeepEmerald,
    success = Success,
)

val RoyalGoldDarkExtra = SalavatExtraColors(
    gold = Color(0xFFF0CC7D),
    goldMuted = Color(0xFFF0CC7D),
    heroGradient = listOf(Color(0xFF1C160C), Color(0xFF110E08)),
    pattern = Color(0xFFF0CC7D),
    cardBorder = Color(0xFFF0CC7D).copy(alpha = 0.22f),
    emeraldDeep = DeepEmerald,
    success = Color(0xFF7FD8B0),
)
