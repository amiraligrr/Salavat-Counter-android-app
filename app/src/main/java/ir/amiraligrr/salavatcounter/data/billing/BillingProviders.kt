package ir.amiraligrr.salavatcounter.data.billing

import android.app.Activity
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
 * Shared store billing boundary. Myket lives in the myket source set so its AIDL/IabHelper
 * classes never enter the Bazaar APK. Bazaar remains an explicit placeholder until its SDK and
 * store product are registered.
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

    override suspend fun purchasePremium(activity: Activity): PurchaseOutcome =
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
 * Cafe Bazaar adapter boundary. Replace the placeholder methods with the official Poolakey calls
 * (`BillingClient` from `com.github.cafebazaar.Poolakey`) and verify purchases with the store
 * public key. All Poolakey imports must stay inside this class.
 */
class BazaarBillingProvider(config: StoreBillingConfig) : StoreBillingProvider(config) {
    override val store: StoreChannel = StoreChannel.BAZAAR
}

