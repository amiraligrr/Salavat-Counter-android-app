package ir.amiraligrr.salavatcounter.ui.about

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import ir.amiraligrr.salavatcounter.BuildConfig
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.ui.components.BrandMark
import ir.amiraligrr.salavatcounter.ui.components.PageHeader
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.components.SimpleRowDivider
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing

enum class LegalDocument { PRIVACY, NOTICES }

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenNotices: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val github = stringResource(R.string.github_url)
    val extras = LocalSalavatColors.current

    SalavatBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
        ) {
            item {
                PageHeader(
                    title = stringResource(R.string.about_title),
                    onBack = onBack,
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(108.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        BrandMark(size = 92.dp, showBorder = true)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.about_app_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
            item {
                val tagline = buildAnnotatedString {
                    withLink(
                        LinkAnnotation.Url(
                            url = github,
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = extras.goldMuted,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = TextDecoration.Underline,
                                ),
                            ),
                        ),
                    ) {
                        append(stringResource(R.string.about_tagline_prefix))
                        append("Amiraligrr")
                        append(stringResource(R.string.about_tagline_suffix))
                    }
                }
                SalavatCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentPadding = 18.dp,
                    containerColor = extras.gold.copy(alpha = 0.09f),
                ) {
                    Text(
                        text = tagline,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
            item {
                SalavatCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentPadding = 0.dp,
                ) {
                    AboutRow(
                        icon = Icons.Rounded.Person,
                        title = stringResource(R.string.about_developer),
                        subtitle = "Amiraligrr",
                        onClick = { uriHandler.openUri(github) },
                        trailingIcon = true,
                    )
                    SimpleRowDivider()
                    AboutRow(
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        title = stringResource(R.string.about_github),
                        subtitle = stringResource(R.string.about_website),
                        onClick = { uriHandler.openUri(github) },
                        trailingIcon = true,
                    )
                    SimpleRowDivider()
                    AboutRow(
                        icon = Icons.Rounded.Info,
                        title = stringResource(R.string.about_version),
                        subtitle = BuildConfig.VERSION_NAME,
                        onClick = null,
                    )
                    SimpleRowDivider()
                    AboutRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = stringResource(R.string.about_privacy_policy),
                        onClick = onOpenPrivacy,
                        trailingIcon = true,
                    )
                    SimpleRowDivider()
                    AboutRow(
                        icon = Icons.Rounded.Code,
                        title = stringResource(R.string.about_open_source),
                        onClick = onOpenNotices,
                        trailingIcon = true,
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.about_made_with),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.about_copyright),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)?,
    trailingIcon: Boolean = false,
) {
    val extras = LocalSalavatColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailingIcon) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                tint = extras.gold,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun LegalScreen(document: LegalDocument, onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val github = stringResource(R.string.github_url)
    val title = stringResource(
        when (document) {
            LegalDocument.PRIVACY -> R.string.legal_privacy_title
            LegalDocument.NOTICES -> R.string.legal_notices_title
        },
    )
    val body = stringResource(
        when (document) {
            LegalDocument.PRIVACY -> R.string.legal_privacy_body
            LegalDocument.NOTICES -> R.string.legal_notices_body
        },
    )

    SalavatBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
        ) {
            item {
                PageHeader(
                    title = title,
                    onBack = onBack,
                )
            }
            item {
                SalavatCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentPadding = 20.dp,
                ) {
                    androidx.compose.foundation.text.selection.SelectionContainer {
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                SalavatCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentPadding = 16.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { uriHandler.openUri(github) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = LocalSalavatColors.current.gold,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.about_contact),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.about_website),
                                style = MaterialTheme.typography.labelMedium,
                                color = LocalSalavatColors.current.goldMuted,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = LocalSalavatColors.current.gold,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
