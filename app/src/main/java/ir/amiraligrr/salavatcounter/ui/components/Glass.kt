package ir.amiraligrr.salavatcounter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.SalavatExtraColors

/**
 * Frosted glass surface for the Lucky Glass / Aurora Violet-Cyan theme.
 *
 * Compose can't blur content behind an arbitrary composable on every supported Android version
 * (backdrop blur is API 31+ only), so the frosted look is produced with layered translucent
 * gradients, a top-left glass highlight, a soft violet glow shadow and a hairline border.
 * Callers only use this when [SalavatExtraColors.isLuckyGlass] is true; Classic and Royal Gold
 * keep their original opaque Material surfaces.
 */
fun Modifier.luckyGlass(
    colors: SalavatExtraColors,
    shape: Shape,
    tint: Color? = null,
    borderWidth: Dp = 1.dp,
    shadowElevation: Dp = 16.dp,
): Modifier {
    var modifier = this
    if (shadowElevation > 0.dp) {
        modifier = modifier.shadow(
            elevation = shadowElevation,
            shape = shape,
            ambientColor = colors.backgroundShadow(),
            spotColor = colors.gold.copy(alpha = 0.42f),
        )
    }
    modifier = modifier
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(colors.glassA, colors.glassB),
            ),
            shape = shape,
        )
        .background(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0f to colors.glassHighlight,
                    0.38f to colors.glassHighlight.copy(alpha = 0f),
                ),
            ),
            shape = shape,
        )
    if (tint != null) {
        modifier = modifier.background(tint, shape)
    }
    return modifier.border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = listOf(
                colors.glassBorder,
                colors.glassBorder.copy(alpha = 0.42f),
                colors.gold.copy(alpha = 0.28f),
            ),
        ),
        shape = shape,
    )
}

private fun SalavatExtraColors.backgroundShadow(): Color =
    if (glassA.red + glassA.green + glassA.blue < 1.2f) {
        Color.Black.copy(alpha = 0.55f)
    } else {
        Color(0xFF5B5B8A).copy(alpha = 0.28f)
    }

@Composable
fun Modifier.luckyGlass(
    shape: Shape,
    tint: Color? = null,
    borderWidth: Dp = 1.dp,
    shadowElevation: Dp = 16.dp,
): Modifier = luckyGlass(
    colors = LocalSalavatColors.current,
    shape = shape,
    tint = tint,
    borderWidth = borderWidth,
    shadowElevation = shadowElevation,
)
