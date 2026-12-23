package ir.amiraligrr.salavatcounter.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.amiraligrr.arion.ARION
import com.amiraligrr.arion.ArionAd
import com.amiraligrr.arion.ArionCallback
import com.amiraligrr.arion.ArionException
import ir.amiraligrr.salavatcounter.R
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Simple ARION internal promotion card. Renders only when the ads module is enabled,
 * Remote Config routes this placement to ARION and an active campaign exists.
 * Failures are silent and never block the counter.
 */
@Composable
fun ArionAdSlot(
    placement: String = "home_native",
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var ad by remember(placement) { mutableStateOf<ArionAd?>(null) }
    var impressionSent by remember(placement) { mutableStateOf(false) }

    LaunchedEffect(placement) {
        if (!ARION.isInitialized()) return@LaunchedEffect
        if (ARION.modules()["ads"] == false) return@LaunchedEffect
        if (!ARION.config.getBool("ads_enabled", true)) return@LaunchedEffect
        val routing = ARION.config.getMap("ad_placements")
        val provider = routing?.get(placement) as? String
        if (!provider.isNullOrBlank() && provider != "arion") return@LaunchedEffect
        val loaded = suspendCancellableCoroutine<List<ArionAd>> { continuation ->
            ARION.ads.load(placement, object : ArionCallback<List<ArionAd>>() {
                override fun onSuccess(value: List<ArionAd>) {
                    if (continuation.isActive) continuation.resume(value)
                }

                override fun onError(error: ArionException) {
                    if (continuation.isActive) continuation.resume(emptyList())
                }
            })
        }
        val first = loaded.firstOrNull()
        if (first != null) {
            ad = first
            if (!impressionSent) {
                impressionSent = true
                runCatching { first.recordImpression() }
            }
        }
    }

    val current = ad ?: return
    SalavatCard(
        modifier = modifier.clickable {
            runCatching { current.recordClick() }
            current.openUrl()?.let { url ->
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }
        },
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.arion_ad_suggested),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = current.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                )
                if (!current.description.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = current.description ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            }
            Text(
                text = stringResource(R.string.arion_ad_cta),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}
