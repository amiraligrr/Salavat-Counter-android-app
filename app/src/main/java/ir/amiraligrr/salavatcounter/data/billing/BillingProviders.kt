package ir.amiraligrr.salavatcounter.data.billing

import ir.amiraligrr.salavatcounter.BuildConfig
import ir.amiraligrr.salavatcounter.domain.billing.BillingFailure
import ir.amiraligrr.salavatcounter.domain.billing.BillingProduct
import ir.amiraligrr.salavatcounter.domain.billing.PremiumBillingProvider
import ir.amiraligrr.salavatcounter.domain.billing.PurchaseOutcome
import ir.amiraligrr.salavatcounter.domain.billing.PurchaseRecord
import ir.amiraligrr.salavatcounter.domain.billing.StoreChannel
import ir.amiraligrr.salavatcounter.domain.billing.VerificationResult

data class StoreBillingConfig(
    val productId: String,
    val publicKey: String,
) {
    val hasProductId: Boolean get() = productId.isNotBlank()
    val hasPublicKey: Boolean get() = publicKey.isNotBlank()
}

/**
 * Store billing boundary.
 *
 * Product IDs and keys are read from local Gradle properties so no store secret is committed.
 * The actual Poolakey (Cafe Bazaar) and Myket IAB SDK adapters are intentionally not linked yet:
 * this repository has no store credentials or registered product, and unlocking Premium without
 * a real verified transaction would be misleading. When the credentials/SDKs are supplied, only
 * these two provider implementations need to change.
 */
abstract class StoreBillingProvider(
    protected val config: StoreBillingConfig,
) : PremiumBillingProvider {

    // Flipped to true only when the real SDK adapter below is wired and configured. Until then the
    // UI must not present a purchase button that cannot work.
    protected open val integrationReady: Boolean = false

    override val isConfigured: Boolean
        get() = integrationReady && config.hasProductId

    override suspend fun connect(): Boolean = false

    override suspend fun getProductDetails(): BillingProduct? = null

    override suspend fun purchasePremium(): PurchaseOutcome =
        if (!isConfigured) PurchaseOutcome.NotConfigured
        else PurchaseOutcome.Failed(BillingFailure.DEVELOPMENT_ERROR)

    override suspend fun queryPurchases(): List<PurchaseRecord> = emptyList()

    override suspend fun restorePurchases(): PurchaseOutcome =
        if (!isConfigured) PurchaseOutcome.NotConfigured else PurchaseOutcome.NoPurchase

    override suspend fun acknowledgePurchaseIfRequired(purchase: PurchaseRecord) = Unit

    override suspend fun verifyPurchase(purchase: PurchaseRecord): VerificationResult =
        VerificationResult(valid = false, failure = BillingFailure.VERIFICATION_FAILED)
}

/**
 * Myket adapter boundary. Replace the placeholder methods with the official Myket IAB calls.
 * Keep all Myket imports inside this class and never mix them with Poolakey.
 */
class MyketBillingProvider(config: StoreBillingConfig) : StoreBillingProvider(config) {
    override val store: StoreChannel = StoreChannel.MYKET
}

/**
 * Cafe Bazaar adapter boundary. Replace the placeholder methods with the official Poolakey calls
 * (`BillingClient` from `com.github.cafebazaar.Poolakey`) and verify purchases with the store
 * public key. All Poolakey imports must stay inside this class.
 */
class BazaarBillingProvider(config: StoreBillingConfig) : StoreBillingProvider(config) {
    override val store: StoreChannel = StoreChannel.BAZAAR
}

object BillingProviderFactory {
    fun create(): PremiumBillingProvider {
        val config = StoreBillingConfig(
            productId = BuildConfig.PREMIUM_PRODUCT_ID,
            publicKey = BuildConfig.BILLING_PUBLIC_KEY,
        )
        return when (StoreChannel.fromKey(BuildConfig.STORE)) {
            StoreChannel.MYKET -> MyketBillingProvider(config)
            StoreChannel.BAZAAR -> BazaarBillingProvider(config)
        }
    }
}
