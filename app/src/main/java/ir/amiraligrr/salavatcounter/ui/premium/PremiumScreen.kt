package ir.amiraligrr.salavatcounter.ui.premium

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.findActivity
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.core.formatLongDate
import ir.amiraligrr.salavatcounter.domain.billing.StoreChannel
import ir.amiraligrr.salavatcounter.ui.components.PageHeader
import ir.amiraligrr.salavatcounter.ui.components.PrimaryCtaButton
import ir.amiraligrr.salavatcounter.ui.components.PrimaryCtaText
import ir.amiraligrr.salavatcounter.ui.components.SalavatBackdrop
import ir.amiraligrr.salavatcounter.ui.components.SalavatCard
import ir.amiraligrr.salavatcounter.ui.components.SectionHeader
import ir.amiraligrr.salavatcounter.ui.components.SimpleRowDivider
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import ir.amiraligrr.salavatcounter.ui.theme.Spacing
import kotlinx.coroutines.launch

@Composable
fun PremiumScreen(
    container: AppContainer,
    onBack: () -> Unit,
) {
    val viewModel: PremiumViewModel = viewModel(factory = PremiumViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val extras = LocalSalavatColors.current
    val context = LocalContext.current
    val activity = context.findActivity()
    val scope = rememberCoroutineScope()
    var watchingAd by remember { mutableStateOf(false) }
    var rewardError by remember { mutableStateOf(false) }
    val previewActive = state.royalPreviewUntil > System.currentTimeMillis()
    val storeName = stringResource(
        when (state.store) {
            StoreChannel.MYKET -> R.string.premium_store_myket
            StoreChannel.BAZAAR -> R.string.premium_store_bazaar
        },
    )

    SalavatBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 36.dp),
        ) {
            item {
                PageHeader(
                    title = stringResource(R.string.premium_title),
                    onBack = onBack,
                )
            }
            item {
                PremiumHero(
                    isPremium = state.isPremium,
                    storeName = storeName,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
            item {
                SalavatCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentPadding = 18.dp,
                ) {
                    SectionHeader(title = stringResource(R.string.premium_comparison_title))
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.weight(1.7f))
                        Text(
                            text = stringResource(R.string.premium_plan_free),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(0.8f),
                        )
                        Text(
                            text = stringResource(R.string.premium_plan_premium),
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.goldMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(0.8f),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    SimpleRowDivider()
                    ComparisonRow(stringResource(R.string.premium_comparison_counter), freeIncluded = true, premiumIncluded = true)
                    ComparisonRow(stringResource(R.string.premium_comparison_stats), freeIncluded = true, premiumIncluded = true)
                    ComparisonRow(stringResource(R.string.premium_comparison_goals), freeIncluded = true, premiumIncluded = true)
                    ComparisonRow(stringResource(R.string.premium_comparison_ads), freeIncluded = false, premiumIncluded = true)
                    ComparisonRow(
                        stringResource(R.string.premium_comparison_themes),
                        freeIncluded = true,
                        premiumIncluded = true,
                        freeLabel = stringResource(R.string.settings_theme_lucky_glass),
                        premiumLabel = stringResource(R.string.settings_theme_royal),
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                SalavatCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentPadding = 18.dp,
                ) {
                    SectionHeader(
                        title = stringResource(R.string.premium_benefits_title),
                        subtitle = stringResource(R.string.premium_free_includes),
                    )
                    Spacer(Modifier.height(12.dp))
                    listOf(
                        R.string.premium_benefit_ads,
                        R.string.premium_benefit_themes,
                        R.string.premium_benefit_future,
                        R.string.premium_benefit_support,
                    ).forEach { benefit ->
                        Row(
                            modifier = Modifier.padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(extras.gold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = extras.goldMuted,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(benefit),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.premium_no_ads_free),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
            item {
                if (state.isPremium) {
                    ActivePremiumCard(
                        storeName = storeName,
                        expiresAt = state.premiumExpiresAt,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                } else {
                    PurchaseCard(
                        state = state,
                        storeName = storeName,
                        onPurchase = { activity?.let(viewModel::purchase) },
                        onRestore = viewModel::restore,
                        onDismissStatus = viewModel::clearStatus,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
            if (!state.isPremium) {
                item { Spacer(Modifier.height(12.dp)) }
                item {
                    RewardedPreviewCard(
                        previewActive = previewActive,
                        watching = watchingAd,
                        failed = rewardError,
                        enabled = container.adManager.canOfferRewardedAd(isPremium = false),
                        onWatch = {
                            scope.launch {
                                watchingAd = true
                                rewardError = false
                                ArionTelemetry.event("rewarded_preview_started")
                                val earned = container.adManager.showRewardedAd(context, isPremium = false)
                                watchingAd = false
                                if (earned) {
                                    ArionTelemetry.event("rewarded_preview_completed")
                                    viewModel.grantRoyalPreview()
                                } else {
                                    ArionTelemetry.event("rewarded_preview_failed")
                                    rewardError = true
                                }
                            }
                        },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardedPreviewCard(
    previewActive: Boolean,
    watching: Boolean,
    failed: Boolean,
    enabled: Boolean,
    onWatch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!enabled) return
    val extras = LocalSalavatColors.current
    SalavatCard(
        modifier = modifier,
        contentPadding = 18.dp,
        containerColor = extras.gold.copy(alpha = 0.08f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(extras.gold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (previewActive) Icons.Rounded.CheckCircle else Icons.Rounded.PlayCircle,
                    contentDescription = null,
                    tint = extras.goldMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        if (previewActive) R.string.premium_reward_active else R.string.premium_reward_title,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(
                        if (previewActive) R.string.premium_reward_active_body else R.string.premium_reward_body,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (!previewActive) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onWatch,
                enabled = enabled && !watching,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.38f)),
            ) {
                if (watching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = extras.goldMuted,
                    )
                    Spacer(Modifier.width(8.dp))
                } else {
                    Icon(
                        Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = extras.goldMuted,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = stringResource(
                        if (watching) R.string.premium_reward_watching else R.string.premium_reward_cta,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (failed) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.premium_reward_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.premium_reward_note),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PremiumHero(isPremium: Boolean, storeName: String, modifier: Modifier = Modifier) {
    val extras = LocalSalavatColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.linearGradient(extras.heroCardGradient))
            .border(
                width = 1.dp,
                color = extras.heroAccent.copy(alpha = 0.4f),
                shape = MaterialTheme.shapes.extraLarge,
            )
            .padding(22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(extras.heroAccent.copy(alpha = 0.18f))
                    .border(1.dp, extras.heroAccent.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = extras.heroAccent,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.premium_top_badge),
                style = MaterialTheme.typography.labelLarge,
                color = extras.heroAccent,
                letterSpacing = 1.sp,
                modifier = Modifier.weight(1f),
            )
            if (isPremium) {
                Surface(
                    shape = CircleShape,
                    color = extras.heroAccent.copy(alpha = 0.16f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = extras.heroAccent,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.premium_active_title),
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.onHero,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.premium_headline),
            style = MaterialTheme.typography.headlineLarge,
            color = extras.onHero,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.premium_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = extras.onHero.copy(alpha = 0.72f),
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = extras.heroAccent,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.premium_billing_store_note, storeName),
                style = MaterialTheme.typography.labelSmall,
                color = extras.onHero.copy(alpha = 0.62f),
            )
        }
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    freeIncluded: Boolean,
    premiumIncluded: Boolean,
    freeLabel: String? = null,
    premiumLabel: String? = null,
) {
    val extras = LocalSalavatColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1.7f),
        )
        Box(Modifier.weight(0.8f), contentAlignment = Alignment.Center) {
            if (freeLabel != null) {
                Text(
                    text = freeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Icon(
                    imageVector = if (freeIncluded) Icons.Rounded.Check else Icons.Rounded.Remove,
                    contentDescription = null,
                    tint = if (freeIncluded) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    },
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Box(Modifier.weight(0.8f), contentAlignment = Alignment.Center) {
            if (premiumLabel != null) {
                Text(
                    text = premiumLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.goldMuted,
                )
            } else {
                Icon(
                    imageVector = if (premiumIncluded) Icons.Rounded.Check else Icons.Rounded.Remove,
                    contentDescription = null,
                    tint = if (premiumIncluded) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
    SimpleRowDivider()
}

@Composable
private fun PurchaseCard(
    state: PremiumUiState,
    storeName: String,
    onPurchase: () -> Unit,
    onRestore: () -> Unit,
    onDismissStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalSalavatColors.current
    val busy = state.status == PurchaseUiStatus.PURCHASING || state.status == PurchaseUiStatus.RESTORING
    val priceText = when {
        state.priceLoading -> stringResource(R.string.premium_price_loading)
        state.product != null -> state.product.formattedPrice
        state.billingConfigured -> stringResource(R.string.premium_price_unavailable)
        else -> stringResource(R.string.premium_price_unavailable)
    }

    SalavatCard(modifier = modifier, contentPadding = 20.dp) {
        Text(
            text = stringResource(R.string.premium_cta),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        if (state.priceLoading) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = extras.gold,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.premium_loading_product),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Text(
                text = priceText,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 30.sp,
                                    ),
                color = if (state.product != null) extras.goldMuted else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(14.dp))
        PrimaryCtaButton(
            onClick = onPurchase,
            enabled = state.billingConfigured && !busy && state.product != null,
            height = 56.dp,
            shape = RoundedCornerShape(18.dp),
        ) {
            if (state.status == PurchaseUiStatus.PURCHASING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Color.White,
                )
                Spacer(Modifier.width(8.dp))
            }
            PrimaryCtaText(
                if (state.status == PurchaseUiStatus.PURCHASING) {
                    stringResource(R.string.premium_processing)
                } else {
                    stringResource(R.string.premium_cta)
                },
            )
        }
        if (state.status == PurchaseUiStatus.RESTORING) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.premium_restore_processing),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(10.dp))
        TextButton(
            onClick = onRestore,
            enabled = state.billingConfigured && !busy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.premium_restore_store, storeName))
        }
        if (!state.billingConfigured) {
            Spacer(Modifier.height(8.dp))
            StatusBanner(
                text = stringResource(R.string.premium_billing_not_configured),
                tone = StatusTone.INFO,
            )
        }
        AnimatedVisibility(
            visible = state.status in setOf(
                PurchaseUiStatus.PENDING,
                PurchaseUiStatus.FAILED,
                PurchaseUiStatus.CANCELLED,
                PurchaseUiStatus.NO_PURCHASE,
                PurchaseUiStatus.NOT_CONFIGURED,
                PurchaseUiStatus.VERIFICATION_FAILED,
            ),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            val (text, tone) = when (state.status) {
                PurchaseUiStatus.PENDING -> stringResource(R.string.premium_purchase_pending_body) to StatusTone.INFO
                PurchaseUiStatus.VERIFICATION_FAILED -> stringResource(R.string.premium_verification_failed) to StatusTone.ERROR
                PurchaseUiStatus.FAILED -> stringResource(R.string.premium_purchase_failed) to StatusTone.ERROR
                PurchaseUiStatus.CANCELLED -> stringResource(R.string.premium_purchase_cancelled) to StatusTone.NEUTRAL
                PurchaseUiStatus.NO_PURCHASE -> stringResource(R.string.premium_restore_none) to StatusTone.NEUTRAL
                PurchaseUiStatus.NOT_CONFIGURED -> stringResource(R.string.premium_billing_not_configured) to StatusTone.INFO
                else -> "" to StatusTone.NEUTRAL
            }
            Column {
                Spacer(Modifier.height(10.dp))
                StatusBanner(text = text, tone = tone, onDismiss = onDismissStatus)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.premium_secure_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private enum class StatusTone { INFO, ERROR, NEUTRAL, SUCCESS }

@Composable
private fun StatusBanner(
    text: String,
    tone: StatusTone,
    onDismiss: (() -> Unit)? = null,
) {
    val extras = LocalSalavatColors.current
    val background = when (tone) {
        StatusTone.INFO -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        StatusTone.ERROR -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
        StatusTone.NEUTRAL -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        StatusTone.SUCCESS -> extras.gold.copy(alpha = 0.14f)
    }
    val contentColor = when (tone) {
        StatusTone.INFO -> MaterialTheme.colorScheme.onPrimaryContainer
        StatusTone.ERROR -> MaterialTheme.colorScheme.onErrorContainer
        StatusTone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
        StatusTone.SUCCESS -> extras.goldMuted
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(background)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = when (tone) {
                StatusTone.ERROR -> Icons.Rounded.Close
                StatusTone.SUCCESS -> Icons.Rounded.CheckCircle
                else -> Icons.Rounded.Lock
            },
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = contentColor,
            modifier = Modifier.weight(1f),
        )
        if (onDismiss != null) {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.premium_close_message),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor,
                )
            }
        }
    }
}

@Composable
private fun ActivePremiumCard(
    storeName: String,
    expiresAt: Long,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extras = LocalSalavatColors.current
    SalavatCard(
        modifier = modifier,
        contentPadding = 20.dp,
        containerColor = extras.gold.copy(alpha = 0.1f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(extras.gold.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = extras.gold,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.premium_active_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.premium_owned_via, storeName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (expiresAt > 0L) {
                    val epochDay = java.time.Instant.ofEpochMilli(expiresAt)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
                        .toEpochDay()
                    Text(
                        text = stringResource(
                            R.string.premium_active_until,
                            context.formatLongDate(epochDay),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.goldMuted,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.premium_active_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.premium_secure_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
        )
    }
}
