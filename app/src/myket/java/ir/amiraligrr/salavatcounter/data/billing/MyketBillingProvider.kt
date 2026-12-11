package ir.amiraligrr.salavatcounter.data.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import ir.amiraligrr.salavatcounter.BuildConfig
import ir.amiraligrr.salavatcounter.domain.billing.BillingFailure
import ir.amiraligrr.salavatcounter.domain.billing.BillingProduct
import ir.amiraligrr.salavatcounter.domain.billing.PREMIUM_DURATION_MS
import ir.amiraligrr.salavatcounter.domain.billing.PremiumBillingProvider
import ir.amiraligrr.salavatcounter.domain.billing.PurchaseOutcome
import ir.amiraligrr.salavatcounter.domain.billing.PurchaseRecord
import ir.amiraligrr.salavatcounter.domain.billing.StoreChannel
import ir.amiraligrr.salavatcounter.domain.billing.VerificationResult
import ir.myket.billingclient.IabHelper
import ir.myket.billingclient.util.IabResult
import ir.myket.billingclient.util.Inventory
import ir.myket.billingclient.util.Purchase
import ir.myket.billingclient.util.Security
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Myket one-time in-app purchase for three months of Premium.
 *
 * Myket does not offer subscriptions in this store configuration. We therefore treat the purchase
 * as a three-month local entitlement and consume the old transaction only when its access period
 * has expired, so the user can buy it again. While a period is active the purchase remains owned,
 * which lets us restore the remaining days after a reinstall.
 *
 * No price is fabricated: the formatted price is read from Myket's SkuDetails. The RSA value is
 * Myket's public store key, not a private signing key.
 */
class MyketBillingProvider(
    private val context: Context,
    private val config: StoreBillingConfig,
) : PremiumBillingProvider {
    override val store: StoreChannel = StoreChannel.MYKET
    override val isConfigured: Boolean
        get() = config.hasProductId && config.hasPublicKey

    private val setupMutex = Mutex()
    private val purchaseMutex = Mutex()

    @Volatile
    private var helper: IabHelper? = null

    @Volatile
    private var connected = false

    @Volatile
    private var productDetails: BillingProduct? = null

    override suspend fun connect(): Boolean {
        if (!isConfigured) return false
        if (!ensureSetup()) return false
        val inventory = queryInventory()
        if (inventory != null) cacheProduct(inventory)
        return true
    }

    override suspend fun getProductDetails(): BillingProduct? {
        if (!isConfigured) return null
        if (productDetails == null) connect()
        return productDetails
    }

    override suspend fun purchasePremium(activity: Activity): PurchaseOutcome {
        if (!isConfigured) return PurchaseOutcome.NotConfigured
        return purchaseMutex.withLock {
            if (!ensureSetup()) return@withLock PurchaseOutcome.Failed(BillingFailure.STORE_UNAVAILABLE)
            val inventory = queryInventory() ?: return@withLock PurchaseOutcome.Failed(BillingFailure.NETWORK)
            cacheProduct(inventory)

            val existing = inventory.getPurchase(config.productId)
            if (existing != null) {
                if (existing.purchaseState == STATE_PURCHASED) {
                    val expiry = purchaseExpiry(existing)
                    if (expiry > System.currentTimeMillis()) {
                        return@withLock PurchaseOutcome.AlreadyOwned
                    }
                    // Expired three-month access: consume it so Myket allows a new purchase.
                    if (!consume(existing)) {
                        return@withLock PurchaseOutcome.Failed(BillingFailure.UNKNOWN)
                    }
                } else if (existing.purchaseState == STATE_PENDING) {
                    return@withLock PurchaseOutcome.Pending
                }
            }
            launchPurchase(activity)
        }
    }

    override suspend fun queryPurchases(): List<PurchaseRecord> {
        if (!isConfigured || !ensureSetup()) return emptyList()
        val inventory = queryInventory() ?: return emptyList()
        val purchase = inventory.getPurchase(config.productId) ?: return emptyList()
        if (purchase.purchaseState != STATE_PURCHASED) return emptyList()
        if (purchaseExpiry(purchase) <= System.currentTimeMillis()) {
            // Do not reactivate an expired three-month purchase. Consume it opportunistically so
            // the next purchase attempt does not fail as already owned.
            consume(purchase)
            return emptyList()
        }
        return listOf(purchase.toRecord())
    }

    override suspend fun restorePurchases(): PurchaseOutcome {
        if (!isConfigured) return PurchaseOutcome.NotConfigured
        if (!ensureSetup()) return PurchaseOutcome.Failed(BillingFailure.STORE_UNAVAILABLE)
        val inventory = queryInventory() ?: return PurchaseOutcome.Failed(BillingFailure.NETWORK)
        cacheProduct(inventory)
        val purchase = inventory.getPurchase(config.productId) ?: return PurchaseOutcome.NoPurchase
        if (purchase.purchaseState == STATE_PENDING) return PurchaseOutcome.Pending
        if (purchase.purchaseState != STATE_PURCHASED) {
            return PurchaseOutcome.Failed(BillingFailure.UNKNOWN)
        }
        if (purchaseExpiry(purchase) <= System.currentTimeMillis()) {
            return if (consume(purchase)) {
                PurchaseOutcome.NoPurchase
            } else {
                PurchaseOutcome.Failed(BillingFailure.UNKNOWN)
            }
        }
        return PurchaseOutcome.Success(purchase.toRecord())
    }

    override suspend fun acknowledgePurchaseIfRequired(purchase: PurchaseRecord) = Unit

    override suspend fun verifyPurchase(purchase: PurchaseRecord): VerificationResult {
        if (purchase.pending) {
            return VerificationResult(valid = false, pending = true)
        }
        if (purchase.productId != config.productId || purchase.purchaseToken.isBlank()) {
            return VerificationResult(valid = false, failure = BillingFailure.VERIFICATION_FAILED)
        }
        val json = purchase.originalJson
        val signature = purchase.signature
        if (json.isNullOrBlank() || signature.isNullOrBlank()) {
            return VerificationResult(valid = false, failure = BillingFailure.VERIFICATION_FAILED)
        }
        val validSignature = runCatching {
            Security.verifyPurchase(config.publicKey, json, signature)
        }.getOrDefault(false)
        return if (validSignature) {
            VerificationResult(valid = true)
        } else {
            VerificationResult(valid = false, failure = BillingFailure.VERIFICATION_FAILED)
        }
    }

    private suspend fun ensureSetup(): Boolean = setupMutex.withLock {
        if (connected && helper != null) return true
        if (!isConfigured) return false
        val created = runCatching {
            IabHelper(context, config.publicKey).also {
                it.enableDebugLogging(BuildConfig.DEBUG)
            }
        }.getOrNull()
        if (created == null) {
            connected = false
            helper = null
            return false
        }
        helper = created
        val success = withTimeoutOrNull(SETUP_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                runCatching {
                    created.startSetup { result ->
                        if (continuation.isActive) continuation.resume(result.isSuccess)
                    }
                }.onFailure {
                    Log.e(TAG, "Myket startSetup threw: ${it.message}", it)
                    if (continuation.isActive) continuation.resume(false)
                }
            }
        } == true
        connected = success
        if (!success) {
            runCatching { created.dispose() }
            helper = null
        }
        success
    }

    private suspend fun queryInventory(): Inventory? {
        val current = helper ?: return null
        return withTimeoutOrNull(QUERY_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                runCatching {
                    current.queryInventoryAsync(
                        true,
                        listOf(config.productId),
                    ) { result: IabResult, inventory: Inventory? ->
                        if (continuation.isActive) {
                            if (result.isSuccess) {
                                continuation.resume(inventory)
                            } else {
                                Log.w(TAG, "Myket inventory failed: ${result.message}")
                                continuation.resume(null)
                            }
                        }
                    }
                }.onFailure {
                    Log.e(TAG, "Myket query threw: ${it.message}", it)
                    if (continuation.isActive) continuation.resume(null)
                }
            }
        }
    }

    private suspend fun consume(purchase: Purchase): Boolean {
        val current = helper ?: return false
        return withTimeoutOrNull(CONSUME_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                runCatching {
                    current.consumeAsync(purchase) { _, result ->
                        if (continuation.isActive) continuation.resume(result.isSuccess)
                    }
                }.onFailure {
                    Log.e(TAG, "Myket consume threw: ${it.message}", it)
                    if (continuation.isActive) continuation.resume(false)
                }
            }
        } == true
    }

    private suspend fun launchPurchase(activity: Activity): PurchaseOutcome {
        val current = helper ?: return PurchaseOutcome.Failed(BillingFailure.STORE_UNAVAILABLE)
        return withTimeoutOrNull(PURCHASE_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                runCatching {
                    current.launchPurchaseFlow(
                        activity,
                        config.productId,
                        { result, purchase ->
                            if (!continuation.isActive) return@launchPurchaseFlow
                            if (!result.isSuccess || purchase == null) {
                                continuation.resume(mapFailure(result))
                            } else {
                                when (purchase.purchaseState) {
                                    STATE_PURCHASED -> continuation.resume(
                                        PurchaseOutcome.Success(purchase.toRecord()),
                                    )
                                    STATE_PENDING -> continuation.resume(PurchaseOutcome.Pending)
                                    else -> continuation.resume(
                                        PurchaseOutcome.Failed(BillingFailure.UNKNOWN),
                                    )
                                }
                            }
                        },
                        "salavat-${System.currentTimeMillis()}",
                    )
                }.onFailure {
                    Log.e(TAG, "Myket purchase launch threw: ${it.message}", it)
                    if (continuation.isActive) {
                        continuation.resume(PurchaseOutcome.Failed(BillingFailure.DEVELOPMENT_ERROR))
                    }
                }
            }
        } ?: PurchaseOutcome.Failed(BillingFailure.NETWORK)
    }

    private fun cacheProduct(inventory: Inventory) {
        val details = inventory.getSkuDetails(config.productId) ?: return
        if (details.price.isBlank()) return
        productDetails = BillingProduct(
            productId = details.sku,
            title = details.title.ifBlank { null },
            formattedPrice = details.price,
        )
    }

    private fun mapFailure(result: IabResult): PurchaseOutcome {
        val response = result.response
        return when {
            response == IabHelper.BILLING_RESPONSE_RESULT_USER_CANCELED ||
                response == IabHelper.IABHELPER_USER_CANCELLED -> PurchaseOutcome.Cancelled
            response == IabHelper.BILLING_RESPONSE_RESULT_ITEM_ALREADY_OWNED ->
                PurchaseOutcome.AlreadyOwned
            response == IabHelper.BILLING_RESPONSE_RESULT_ITEM_UNAVAILABLE ->
                PurchaseOutcome.Failed(BillingFailure.ITEM_UNAVAILABLE)
            response == IabHelper.BILLING_RESPONSE_RESULT_BILLING_UNAVAILABLE ->
                PurchaseOutcome.Failed(BillingFailure.STORE_UNAVAILABLE)
            response == IabHelper.BILLING_RESPONSE_RESULT_DEVELOPER_ERROR ||
                response == IabHelper.IABHELPER_VERIFICATION_FAILED ->
                PurchaseOutcome.Failed(BillingFailure.DEVELOPMENT_ERROR)
            else -> PurchaseOutcome.Failed(BillingFailure.UNKNOWN)
        }
    }

    private fun Purchase.toRecord(): PurchaseRecord = PurchaseRecord(
        productId = sku,
        purchaseToken = token.orEmpty(),
        store = StoreChannel.MYKET,
        purchaseTime = normalizedPurchaseTime(),
        acknowledged = true,
        pending = purchaseState == STATE_PENDING,
        originalJson = originalJson,
        signature = signature,
    )

    private fun Purchase.normalizedPurchaseTime(): Long {
        val raw = purchaseTime
        return when {
            raw <= 0L -> System.currentTimeMillis()
            // Be tolerant of store SDKs that expose seconds rather than milliseconds.
            raw < 10_000_000_000L -> raw * 1000L
            else -> raw
        }
    }

    private fun purchaseExpiry(purchase: Purchase): Long =
        purchase.normalizedPurchaseTime() + PREMIUM_DURATION_MS

    private companion object {
        const val TAG = "SalavatMyketBilling"
        const val STATE_PURCHASED = 0
        const val STATE_PENDING = 4
        const val SETUP_TIMEOUT_MS = 20_000L
        const val QUERY_TIMEOUT_MS = 20_000L
        const val CONSUME_TIMEOUT_MS = 20_000L
        const val PURCHASE_TIMEOUT_MS = 120_000L
    }
}
