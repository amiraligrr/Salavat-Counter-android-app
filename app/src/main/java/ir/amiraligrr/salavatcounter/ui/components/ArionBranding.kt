package ir.amiraligrr.salavatcounter.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.View
import android.view.ViewGroup
import com.amiraligrr.arion.branding.ARIONBrandingView
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors

/**
 * Official full ARION branding component (logo + exact "Powered by ARION" + wordmark).
 * Always reachable in Settings and About; the wording is never translated or shortened.
 */
@Composable
fun ArionBrandingFull(modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    AndroidView(
        modifier = modifier,
        factory = { context ->
            ARIONBrandingView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                layoutDirection = View.LAYOUT_DIRECTION_LTR
                variant = ARIONBrandingView.Variant.FULL
                brandingTheme = if (dark) ARIONBrandingView.Theme.DARK else ARIONBrandingView.Theme.LIGHT
            }
        },
        update = { view ->
            view.layoutDirection = View.LAYOUT_DIRECTION_LTR
            view.variant = ARIONBrandingView.Variant.FULL
            view.brandingTheme = if (dark) ARIONBrandingView.Theme.DARK else ARIONBrandingView.Theme.LIGHT
        },
    )
}

/** Compact "Powered by ARION" capsule used on the Lucky Glass launch intro. */
@Composable
fun ArionPoweredGlassBadge(modifier: Modifier = Modifier) {
    val extras = LocalSalavatColors.current
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr,
    ) {
        Row(
            modifier = modifier
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xE61A1633), Color(0xDB0C1226)),
                    ),
                )
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
                    ),
                )
                .border(
                    width = 1.dp,
                    color = extras.gold.copy(alpha = 0.36f),
                    shape = CircleShape,
                )
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.arion_emblem),
                contentDescription = null,
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape),
            )
            Text(
                text = stringResource(R.string.arion_powered_by),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    fontSize = 12.sp,
                ),
                color = Color(0xFFF5F5FA),
            )
        }
    }
}
