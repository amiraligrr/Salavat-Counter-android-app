package ir.amiraligrr.salavatcounter.data.repository

import android.app.Activity
import ir.amiraligrr.salavatcounter.core.PremiumEntitlement
import ir.amiraligrr.salavatcounter.domain.billing.PREMIUM_DURATION_MS
import ir.amiraligrr.salavatcounter.domain.billing.EntitlementStore
import ir.amiraligrr.salavatcounter.domain.billing.PremiumActionResult
import ir.amiraligrr.salavatcounter.domain.billing.PremiumBillingProvider
import ir.amiraligrr.salavatcounter.domain.billing.PurchaseOutcome
import ir.amiraligrr.salavatcounter.domain.billing.PurchaseRecord
import ir.amiraligrr.salavatcounter.domain.billing.VerificationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

/**
 * The only place allowed to turn a store transaction into a Premium entitlement. A successful
 * store response alone is not enough: the purchase must be verified by the provider first.
 */
class PremiumRepository(
    private val billingProvider: PremiumBillingProvider,
    private val entitlementStore: EntitlementStore,
) {
    val entitlement: Flow<PremiumEntitlement> = entitlementStore.entitlement
    val isPremium: Flow<Boolean> = entitlement.map { it.isActiveAt(System.currentTimeMillis()) }

    val store = billingProvider.store
    val isBillingConfigured: Boolean get() = billingProvider.isConfigured

    suspend fun connect(): Boolean = billingProvider.connect()

    suspend fun getProduct(): Result<PremiumProductState> = runCatching {
        if (!billingProvider.isConfigured) return@runCatching PremiumProductState.NotConfigured
        val connected = billingProvider.connect()
        if (!connected) return@runCatching PremiumProductState.Failed
        val product = billingProvider.getProductDetails()
            ?: return@runCatching PremiumProductState.Unavailable
        PremiumProductState.Available(product)
    }

    suspend fun purchase(activity: Activity): PremiumActionResult {
        if (!billingProvider.isConfigured) return PremiumActionResult.NotConfigured
        return when (val outcome = billingProvider.purchasePremium(activity)) {
            is PurchaseOutcome.Success -> activateVerified(outcome.purchase)
            PurchaseOutcome.Cancelled -> PremiumActionResult.Cancelled
            PurchaseOutcome.Pending -> PremiumActionResult.Pending
            PurchaseOutcome.AlreadyOwned -> verifyExistingPurchases()
            PurchaseOutcome.NoPurchase -> PremiumActionResult.NoPurchase
            PurchaseOutcome.NotConfigured -> PremiumActionResult.NotConfigured
            is PurchaseOutcome.Failed -> PremiumActionResult.Failed(outcome.failure)
        }
    }

    suspend fun restore(): PremiumActionResult {
        if (!billingProvider.isConfigured) return PremiumActionResult.NotConfigured
        return when (val outcome = billingProvider.restorePurchases()) {
            is PurchaseOutcome.Success -> activateVerified(outcome.purchase)
            PurchaseOutcome.AlreadyOwned -> verifyExistingPurchases()
            PurchaseOutcome.NoPurchase -> {
                if (entitlementStore.entitlement.firstOrNull()?.isActiveAt(System.currentTimeMillis()) == true) {
                    PremiumActionResult.AlreadyActive
                } else {
                    PremiumActionResult.NoPurchase
                }
            }
            PurchaseOutcome.Cancelled -> PremiumActionResult.Cancelled
            PurchaseOutcome.Pending -> PremiumActionResult.Pending
            PurchaseOutcome.NotConfigured -> PremiumActionResult.NotConfigured
            is PurchaseOutcome.Failed -> PremiumActionResult.Failed(outcome.failure)
        }
    }

    /** Re-queries the store without granting anything if the provider is unavailable. */
    suspend fun refreshEntitlement(): PremiumActionResult {
        if (!billingProvider.isConfigured) return PremiumActionResult.NotConfigured
        return verifyExistingPurchases()
    }

    private suspend fun activateVerified(purchase: PurchaseRecord): PremiumActionResult {
        val verification = billingProvider.verifyPurchase(purchase)
        if (verification.pending) return PremiumActionResult.Pending
        if (!verification.valid) return PremiumActionResult.VerificationFailed
        val now = System.currentTimeMillis()
        val startedAt = purchase.purchaseTime
            .takeIf { it in 1..now }
            ?: now
        val expiresAt = startedAt + PREMIUM_DURATION_MS
        if (expiresAt <= now) return PremiumActionResult.NoPurchase
        try {
            billingProvider.acknowledgePurchaseIfRequired(purchase)
        } catch (_: Exception) {
            return PremiumActionResult.Failed(
                ir.amiraligrr.salavatcounter.domain.billing.BillingFailure.ACKNOWLEDGEMENT_FAILED,
            )
        }
        entitlementStore.save(
            PremiumEntitlement(
                isActive = true,
                store = billingProvider.store.key,
                verifiedAt = now,
                purchaseToken = purchase.purchaseToken,
                expiresAt = expiresAt,
            ),
        )
        return PremiumActionResult.Activated
    }

    private suspend fun verifyExistingPurchases(): PremiumActionResult {
        val purchases = billingProvider.queryPurchases()
        if (purchases.isEmpty()) {
            return if (entitlementStore.entitlement.firstOrNull()?.isActiveAt(System.currentTimeMillis()) == true) {
                PremiumActionResult.AlreadyActive
            } else {
                PremiumActionResult.NoPurchase
            }
        }
        var pending = false
        for (purchase in purchases) {
            val verification: VerificationResult = billingProvider.verifyPurchase(purchase)
            if (verification.pending) {
                pending = true
                continue
            }
            if (verification.valid) {
                return activateVerified(purchase)
            }
        }
        return if (pending) PremiumActionResult.Pending else PremiumActionResult.VerificationFailed
    }
}

sealed interface PremiumProductState {
    data class Available(val product: ir.amiraligrr.salavatcounter.domain.billing.BillingProduct) : PremiumProductState
    data object NotConfigured : PremiumProductState
    data object Unavailable : PremiumProductState
    data object Failed : PremiumProductState
}
