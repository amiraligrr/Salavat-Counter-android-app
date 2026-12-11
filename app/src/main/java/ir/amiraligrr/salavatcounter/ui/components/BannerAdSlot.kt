package ir.amiraligrr.salavatcounter.ui.components

import android.view.View
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import ir.amiraligrr.salavatcounter.data.ads.AdManager

/**
 * A single respectful banner slot. It is collapsed until Tapsell reports a real fill, never shows
 * a fake creative, and disappears immediately when Premium is active. It is only used away from
 * the main counting surface.
 */
@Composable
fun BannerAdSlot(
    adManager: AdManager,
    isPremium: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!adManager.shouldShowBanner(isPremium)) return

    val context = LocalContext.current
    var filled by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val visible = filled && !failed
    val height by animateDpAsState(
        targetValue = if (visible) 58.dp else 0.dp,
        animationSpec = tween(240),
        label = "bannerHeight",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .alpha(if (visible) 1f else 0f),
            factory = { viewContext ->
                adManager.createBannerView(
                    context = viewContext,
                    isPremium = isPremium,
                    onFillChanged = { hasFill ->
                        filled = hasFill
                        if (!hasFill) failed = true
                    },
                ) ?: View(viewContext)
            },
            onRelease = { view -> adManager.destroyBannerView(view) },
        )
    }
}
