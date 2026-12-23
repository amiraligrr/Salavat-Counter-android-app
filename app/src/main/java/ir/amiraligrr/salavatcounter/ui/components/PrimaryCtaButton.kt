package ir.amiraligrr.salavatcounter.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.amiraligrr.salavatcounter.ui.theme.LocalAppAnimations
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors

/**
 * Single primary CTA for a screen.
 *
 * Lucky Glass uses the specified violet gradient, soft violet shadow, top highlight and a slow
 * diagonal sheen (5.6s) with a press-scale response. Classic / Royal Gold keep a solid Material
 * button. Respects the app's animations setting for sheen and press motion.
 */
@Composable
fun PrimaryCtaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    shape: Shape = RoundedCornerShape(18.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val extras = LocalSalavatColors.current
    if (!extras.isLuckyGlass) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .fillMaxWidth()
                .height(height),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            content = content,
        )
        return
    }

    val animations = LocalAppAnimations.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && animations) 0.955f else 1f,
        animationSpec = tween(120),
        label = "ctaScale",
    )
    var sheen = 0f
    if (animations && enabled) {
        val transition = rememberInfiniteTransition(label = "ctaSheen")
        sheen = transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(5_600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sheen",
        ).value
    }
    val ctaShape = shape
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.48f
            }
            .shadow(
                elevation = 18.dp,
                shape = ctaShape,
                ambientColor = Color(0xFF6D28D9).copy(alpha = 0.45f),
                spotColor = Color(0xFF6D28D9).copy(alpha = 0.62f),
            )
            .clip(ctaShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF8B5CF6), Color(0xFFA855F7), Color(0xFF6D28D9)),
                ),
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.06f)),
                ),
                shape = ctaShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            content = content,
        )
        if (animations && enabled) {
            Canvas(Modifier.fillMaxSize()) {
                val band = size.width * 0.26f
                val travel = size.width + band * 2.4f
                val x = -band + travel * sheen
                val slant = size.height * 0.7f
                val path = Path().apply {
                    moveTo(x + slant, 0f)
                    lineTo(x + band + slant, 0f)
                    lineTo(x + band, size.height)
                    lineTo(x, size.height)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.34f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        start = Offset(x, 0f),
                        end = Offset(x + band, size.height),
                    ),
                )
            }
        }
    }
}

@Composable
fun PrimaryCtaText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = Color.White,
    )
}

/**
 * Secondary full-width action. In Lucky Glass it is a frosted glass button with a violet/cyan
 * accent border so important alternate paths (such as "Continue as guest") stay visible and
 * easy to tap without competing with the single primary gradient CTA.
 */
@Composable
fun SecondaryCtaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    shape: Shape = RoundedCornerShape(18.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val extras = LocalSalavatColors.current
    if (!extras.isLuckyGlass) {
        androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .fillMaxWidth()
                .height(height),
            shape = shape,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
            ),
            content = content,
        )
        return
    }
    val animations = LocalAppAnimations.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && animations) 0.96f else 1f,
        animationSpec = tween(120),
        label = "secondaryCtaScale",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.42f
            }
            .luckyGlass(
                shape = shape,
                tint = extras.gold.copy(alpha = 0.09f),
                shadowElevation = 10.dp,
            )
            .border(
                width = 1.dp,
                color = extras.gold.copy(alpha = 0.58f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            content = content,
        )
    }
}
