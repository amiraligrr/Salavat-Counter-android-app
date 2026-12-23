package ir.amiraligrr.salavatcounter.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ir.amiraligrr.salavatcounter.ui.theme.LocalAppAnimations
import androidx.compose.ui.graphics.Shape
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors

private val LocalInsideSalavatBackdrop = staticCompositionLocalOf { false }

@Composable
fun SalavatBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    if (LocalInsideSalavatBackdrop.current) {
        // The navigation shell already paints one continuous backdrop behind content and bars.
        Box(modifier = modifier.fillMaxSize(), content = content)
        return
    }
    val extras = LocalSalavatColors.current
    val scheme = MaterialTheme.colorScheme
    val backdrop: @Composable () -> Unit = {
        CompositionLocalProvider(LocalInsideSalavatBackdrop provides true) {
            Box(modifier = modifier.fillMaxSize(), content = content)
        }
    }
    if (extras.isLuckyGlass) {
        LuckyGlassBackdrop(modifier = modifier, content = {
            CompositionLocalProvider(LocalInsideSalavatBackdrop provides true) {
                content()
            }
        })
        return
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(extras.heroGradient)),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(extras.gold.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.06f),
                    radius = size.width * 0.75f,
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.82f, size.height * 0.06f),
            )
            drawArchPattern(extras.pattern.copy(alpha = 0.045f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(scheme.primary.copy(alpha = 0.05f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.8f),
                    radius = size.width * 0.8f,
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 0.1f, size.height * 0.8f),
            )
        }
        content()
    }
}

/**
 * "Lucky Glass / Aurora Violet-Cyan" atmosphere: deep navy/black in dark mode, airy independent
 * light palette in light mode, three radial aurora glows and two slow drifting orbs. Motion is
 * removed when the app's animation setting or system animator scale is off.
 */
@Composable
fun LuckyGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val extras = LocalSalavatColors.current
    val scheme = MaterialTheme.colorScheme
    val animationsEnabled = LocalAppAnimations.current
    var drift1 = 0.5f
    var drift2 = 0.5f
    if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "aurora-orbs")
        drift1 = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "orb-1",
        ).value
        drift2 = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(22_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "orb-2",
        ).value
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val glow1Edge = extras.glow1.copy(alpha = 0f)
            val glow2Edge = extras.glow2.copy(alpha = 0f)
            val glow3Edge = extras.glow3.copy(alpha = 0f)
            val span = maxOf(size.width, size.height)

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(extras.glow1, glow1Edge),
                    center = Offset(size.width * 0.12f, -size.height * 0.08f),
                    radius = span * 0.78f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(extras.glow2, glow2Edge),
                    center = Offset(size.width, size.height * 0.02f),
                    radius = size.width * 0.88f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(extras.glow3, glow3Edge),
                    center = Offset(size.width * 0.5f, size.height * 1.04f),
                    radius = size.width * 0.98f,
                ),
            )

            // Two very soft animate orbs; static when motion is reduced.
            val orb1Center = Offset(
                x = size.width * (0.16f + 0.07f * drift1),
                y = size.height * (0.20f + 0.04f * drift2),
            )
            val orb1Radius = span * 0.34f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(extras.glow1.copy(alpha = extras.glow1.alpha * 0.9f), glow1Edge),
                    center = orb1Center,
                    radius = orb1Radius,
                ),
                center = orb1Center,
                radius = orb1Radius,
            )
            val orb2Center = Offset(
                x = size.width * (0.88f - 0.06f * drift2),
                y = size.height * (0.68f + 0.06f * drift1),
            )
            val orb2Radius = span * 0.28f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(extras.glow2.copy(alpha = extras.glow2.alpha * 0.85f), glow2Edge),
                    center = orb2Center,
                    radius = orb2Radius,
                ),
                center = orb2Center,
                radius = orb2Radius,
            )

            // Subtle top light falloff for depth.
            drawRect(
                brush = Brush.verticalGradient(
                    0f to extras.glassHighlight.copy(alpha = extras.glassHighlight.alpha * 0.10f),
                    0.32f to Color.Transparent,
                ),
            )
        }
        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawArchPattern(color: Color) {
    val archWidth = 124.dp.toPx()
    val baseY = 310.dp.toPx()
    val height = 140.dp.toPx()
    var index = -2
    while (index * archWidth < size.width + archWidth) {
        val left = index * archWidth
        val path = Path().apply {
            moveTo(left, baseY)
            cubicTo(
                left + archWidth * 0.08f,
                baseY - height * 0.45f,
                left + archWidth * 0.28f,
                baseY - height * 0.92f,
                left + archWidth * 0.5f,
                baseY - height * 0.92f,
            )
            cubicTo(
                left + archWidth * 0.72f,
                baseY - height * 0.92f,
                left + archWidth * 0.92f,
                baseY - height * 0.45f,
                left + archWidth,
                baseY,
            )
        }
        drawPath(path, color, style = Stroke(width = 1.2.dp.toPx()))
        index += 1
    }
    val step = 56.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawLine(
            color = color.copy(alpha = color.alpha * 0.6f),
            start = Offset(x, 0f),
            end = Offset(x + height, baseY - height),
            strokeWidth = 0.8.dp.toPx(),
        )
        x += step
    }
}
