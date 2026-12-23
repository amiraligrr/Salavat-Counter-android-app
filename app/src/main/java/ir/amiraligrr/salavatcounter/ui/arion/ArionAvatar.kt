package ir.amiraligrr.salavatcounter.ui.arion

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amiraligrr.arion.ArionUser
import ir.amiraligrr.salavatcounter.BuildConfig
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads the signed-in user's ARION avatar (`picture` / `avatar_url`) into a rounded-square
 * profile tile. Falls back to the ARION violet–cyan gradient with the user's initial while the
 * image loads, if the account has no raster avatar, or when offline.
 */
@Composable
fun ArionAccountAvatar(
    user: ArionUser?,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
) {
    val extras = LocalSalavatColors.current
    val displayName = user?.displayName?.takeIf { it.isNotBlank() }
        ?: user?.username?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.arion_user_fallback)
    val initial = displayName.trim().firstOrNull()?.toString()?.uppercase().orEmpty().ifBlank { "A" }
    val avatarUrl = remember(user?.pictureUrl) { resolveArionAvatarUrl(user?.pictureUrl) }
    var bitmap by remember(avatarUrl) { mutableStateOf(avatarUrl?.let { ArionAvatarCache.get(it) }) }

    LaunchedEffect(avatarUrl) {
        if (avatarUrl == null || bitmap != null) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) { fetchAvatarBitmap(avatarUrl) }
        if (loaded != null) {
            ArionAvatarCache.put(avatarUrl, loaded)
            bitmap = loaded
        }
    }

    val shape = RoundedCornerShape(size * 0.32f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    if (extras.isLuckyGlass) {
                        listOf(extras.gold.copy(alpha = 0.38f), extras.accentSecondary.copy(alpha = 0.30f))
                    } else {
                        listOf(extras.gold.copy(alpha = 0.30f), extras.gold.copy(alpha = 0.14f))
                    },
                ),
            )
            .border(1.dp, extras.glassBorder, shape),
        contentAlignment = Alignment.Center,
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = stringResource(R.string.arion_avatar_content_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = extras.goldMuted,
            )
        }
    }
}

private fun resolveArionAvatarUrl(raw: String?): String? {
    val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return trimmed
    val origin = BuildConfig.ARION_BASE_URL.substringBefore("/api/").trimEnd('/')
    return if (trimmed.startsWith("/")) "$origin$trimmed" else "$origin/$trimmed"
}

private fun fetchAvatarBitmap(url: String): ImageBitmap? = runCatching {
    val connection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 8_000
        readTimeout = 8_000
        instanceFollowRedirects = true
        setRequestProperty("Accept", "image/png,image/jpeg,image/webp,image/*")
    }
    connection.inputStream.use { stream ->
        val bytes = stream.readBytes()
        if (bytes.isEmpty()) return@use null
        val prefix = bytes.copyOfRange(0, minOf(bytes.size, 256)).toString(Charsets.UTF_8)
        // ARION's generated default avatar is an SVG; Compose's BitmapFactory can't decode it, so use
        // the equivalent gradient + initial fallback instead. Uploaded raster avatars decode here.
        if (prefix.contains("<svg", ignoreCase = true) || prefix.contains("<?xml", ignoreCase = true)) {
            return@use null
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }
}.getOrNull()

private object ArionAvatarCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun get(url: String): ImageBitmap? = cache[url]

    fun put(url: String, bitmap: ImageBitmap) {
        if (cache.size > 8) cache.clear()
        cache[url] = bitmap
    }
}
