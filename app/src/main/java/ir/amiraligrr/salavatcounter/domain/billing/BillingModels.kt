package ir.amiraligrr.salavatcounter.domain.billing

import android.app.Activity
import ir.amiraligrr.salavatcounter.core.PremiumEntitlement
import kotlinx.coroutines.flow.Flow

enum class StoreChannel(val key: String, val displayStore: String) {
    MYKET("myket", "Myket"),
    BAZAAR("bazaar", "Cafe Bazaar"),
    ;

    companion object {
        fun fromKey(key: String?): StoreChannel = entries.firstOrNull { it.key == key } ?: MYKET
    }
}

data class BillingProduct(
    val productId: String,
    val title: String?,
    val formattedPrice: String,
)

data class PurchaseRecord(
    val productId: String,
    val purchaseToken: String,
    val store: StoreChannel,
    val purchaseTime: Long = 0L,
    val acknowledged: Boolean = false,
    val pending: Boolean = false,
    val originalJson: String? = null,
    val signature: String? = null,
)

/** One local access period for the store's non-subscription, three-month product. */
const val PREMIUM_DURATION_MS: Long = 90L * 24L * 60L * 60L * 1000L

enum class BillingFailure {
    NETWORK,
    STORE_UNAVAILABLE,
    ITEM_UNAVAILABLE,
    USER_CANCELLED,
    DEVELOPMENT_ERROR,
    ACKNOWLEDGEMENT_FAILED,
    VERIFICATION_FAILED,
    UNKNOWN,
}

sealed interface PurchaseOutcome {
    data class Success(val purchase: PurchaseRecord) : PurchaseOutcome
    data object Cancelled : PurchaseOutcome
    data object Pending : PurchaseOutcome
    data object AlreadyOwned : PurchaseOutcome
    data object NoPurchase : PurchaseOutcome
    data object NotConfigured : PurchaseOutcome
    data class Failed(val failure: BillingFailure) : PurchaseOutcome
}

data class VerificationResult(
    val valid: Boolean,
    val pending: Boolean = false,
    val failure: BillingFailure? = null,
)

interface PremiumBillingProvider {
    val store: StoreChannel
    val isConfigured: Boolean

    suspend fun connect(): Boolean
    suspend fun getProductDetails(): BillingProduct?
    suspend fun purchasePremium(activity: Activity): PurchaseOutcome
    suspend fun queryPurchases(): List<PurchaseRecord>
    suspend fun restorePurchases(): PurchaseOutcome
    suspend fun acknowledgePurchaseIfRequired(purchase: PurchaseRecord)
    suspend fun verifyPurchase(purchase: PurchaseRecord): VerificationResult
}

interface EntitlementStore {
    val entitlement: Flow<PremiumEntitlement>
    suspend fun save(entitlement: PremiumEntitlement)
    suspend fun clear()
}

sealed interface PremiumActionResult {
    data object Activated : PremiumActionResult
    data object AlreadyActive : PremiumActionResult
    data object Cancelled : PremiumActionResult
    data object Pending : PremiumActionResult
    data object NoPurchase : PremiumActionResult
    data object NotConfigured : PremiumActionResult
    data object VerificationFailed : PremiumActionResult
    data class Failed(val failure: BillingFailure) : PremiumActionResult
}
