package ir.amiraligrr.salavatcounter.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors

@Composable
fun SalavatBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val extras = LocalSalavatColors.current
    val scheme = MaterialTheme.colorScheme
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
