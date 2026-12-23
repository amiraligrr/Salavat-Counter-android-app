package ir.amiraligrr.salavatcounter.ui.arion

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.findActivity
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.data.arion.ArionAccountState
import ir.amiraligrr.salavatcounter.ui.components.PrimaryCtaButton
import ir.amiraligrr.salavatcounter.ui.components.PrimaryCtaText
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors

/**
 * Optional Login with ARION account panel for Settings.
 *
 * Uses the official SDK browser flow (OAuth 2.0 + PKCE). Never contains a phone/password form,
 * never shows a phone number and never blocks the offline counter.
 */
@Composable
fun ArionAccountCard(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val state by container.accountRepository.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    val uriHandler = LocalUriHandler.current
    val extras = LocalSalavatColors.current

    SalavatCard(
        modifier = modifier,
        contentPadding = 18.dp,
        containerColor = extras.gold.copy(alpha = 0.07f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(extras.gold.copy(alpha = 0.14f))
                    .border(1.dp, extras.gold.copy(alpha = 0.32f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.arion_emblem),
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (state.isSignedIn) {
                        stringResource(R.string.arion_account_connected)
                    } else {
                        stringResource(R.string.arion_account_heading)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (state.isSignedIn) {
                        stringResource(R.string.arion_account_linked_desc)
                    } else {
                        stringResource(R.string.arion_account_subtitle)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.isSignedIn) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = extras.success,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (state.isSignedIn) {
            SignedInAccount(
                state = state,
                onOpenPanel = {
                    ArionTelemetry.event("arion_panel_opened")
                    runCatching { uriHandler.openUri(ARION_PANEL_URL) }
                },
                onLogout = container.accountRepository::logout,
            )
        } else {
            PrimaryCtaButton(
                onClick = {
                    container.accountRepository.clearError()
                    activity?.let(container.accountRepository::login)
                },
                enabled = state.loginAvailable && !state.isBusy && activity != null,
                height = 52.dp,
                shape = RoundedCornerShape(17.dp),
            ) {
                if (state.isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                PrimaryCtaText(
                    stringResource(
                        if (state.isBusy) R.string.arion_signing_in else R.string.arion_sign_in,
                    ),
                )
            }
            if (!state.loginAvailable) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.arion_login_disabled),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        state.lastError?.let { error ->
            Spacer(Modifier.height(8.dp))
            Text(
                text = arionLoginErrorText(error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.arion_account_privacy_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SignedInAccount(
    state: ArionAccountState,
    onOpenPanel: () -> Unit,
    onLogout: () -> Unit,
) {
    val user = state.user
    val name = user?.displayName?.takeIf { it.isNotBlank() }
        ?: user?.username?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.arion_user_fallback)
    val extras = LocalSalavatColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        ArionAccountAvatar(user = user, size = 48.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = onOpenPanel,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.arion_panel))
        }
        TextButton(
            onClick = onLogout,
            enabled = !state.isBusy,
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.arion_account_logout))
        }
    }
}

private const val ARION_PANEL_URL = "https://arion.amiraligrr.ir/portal/"
