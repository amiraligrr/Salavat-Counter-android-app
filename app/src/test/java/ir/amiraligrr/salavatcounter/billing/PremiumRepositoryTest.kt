package ir.amiraligrr.salavatcounter.billing

import android.app.Activity
import android.app.Application
import ir.amiraligrr.salavatcounter.core.PremiumEntitlement
import ir.amiraligrr.salavatcounter.data.ads.AdManager
import ir.amiraligrr.salavatcounter.data.ads.BannerAdProvider
import ir.amiraligrr.salavatcounter.data.ads.RewardedAdProvider
import ir.amiraligrr.salavatcounter.data.repository.PremiumRepository
import ir.amiraligrr.salavatcounter.domain.billing.BillingFailure
import ir.amiraligrr.salavatcounter.domain.billing.BillingProduct
import ir.amiraligrr.salavatcounter.domain.billing.EntitlementStore
import ir.amiraligrr.salavatcounter.domain.billing.PremiumActionResult
import ir.amiraligrr.salavatcounter.domain.billing.PremiumBillingProvider
import ir.amiraligrr.salavatcounter.domain.billing.PurchaseOutcome
import ir.amiraligrr.salavatcounter.domain.billing.PurchaseRecord
import ir.amiraligrr.salavatcounter.domain.billing.StoreChannel
import ir.amiraligrr.salavatcounter.domain.billing.VerificationResult
import android.content.Context
import android.view.View
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val samplePurchase = PurchaseRecord(
    productId = "premium",
    purchaseToken = "token-1",
    store = StoreChannel.BAZAAR,
    acknowledged = false,
)

private class FakeEntitlementStore(
    initial: PremiumEntitlement = PremiumEntitlement(),
) : EntitlementStore {
    val state = MutableStateFlow(initial)
    override val entitlement: Flow<PremiumEntitlement> = state
    override suspend fun save(entitlement: PremiumEntitlement) {
        state.value = entitlement
    }

    override suspend fun clear() {
        state.value = PremiumEntitlement()
    }
}

private class FakeBillingProvider(
    override val isConfigured: Boolean = true,
    var purchaseOutcome: PurchaseOutcome = PurchaseOutcome.Success(samplePurchase),
    var restoreOutcome: PurchaseOutcome = PurchaseOutcome.Success(samplePurchase),
    var purchaseRecords: List<PurchaseRecord> = listOf(samplePurchase),
    var verification: VerificationResult = VerificationResult(valid = true),
    var acknowledged: Boolean = false,
    var acknowledgeThrows: Boolean = false,
) : PremiumBillingProvider {
    override val store: StoreChannel = StoreChannel.BAZAAR
    var acknowledgeCount = 0
    var purchaseCount = 0
    var verifyCount = 0

    override suspend fun connect(): Boolean = isConfigured

    override suspend fun getProductDetails(): BillingProduct =
        BillingProduct("premium", "Premium", "120,000 IRT")

    override suspend fun purchasePremium(activity: Activity): PurchaseOutcome {
        purchaseCount += 1
        return purchaseOutcome
    }

    override suspend fun queryPurchases(): List<PurchaseRecord> = purchaseRecords

    override suspend fun restorePurchases(): PurchaseOutcome = restoreOutcome

    override suspend fun acknowledgePurchaseIfRequired(purchase: PurchaseRecord) {
        acknowledgeCount += 1
        if (acknowledgeThrows) throw IllegalStateException("offline")
        acknowledged = true
    }

    override suspend fun verifyPurchase(purchase: PurchaseRecord): VerificationResult {
        verifyCount += 1
        return verification
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class PremiumRepositoryTest {
    private val activity: Activity = Robolectric.buildActivity(Activity::class.java).get()

    private fun activeEntitlement(): PremiumEntitlement = PremiumEntitlement(
        isActive = true,
        store = "bazaar",
        verifiedAt = 10,
        purchaseToken = "token-1",
        expiresAt = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
    )

    @Test
    fun `verified purchase activates premium and persists the store`() = runBlocking {
        val provider = FakeBillingProvider()
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        val result = repository.purchase(activity)

        assertEquals(PremiumActionResult.Activated, result)
        assertTrue(store.state.value.isActive)
        assertEquals(StoreChannel.BAZAAR.key, store.state.value.store)
        assertEquals("token-1", store.state.value.purchaseToken)
        assertEquals(1, provider.verifyCount)
        assertEquals(1, provider.acknowledgeCount)
        assertTrue(store.state.value.verifiedAt > 0)
        assertTrue(store.state.value.expiresAt > System.currentTimeMillis())
    }

    @Test
    fun `cancelled purchase never unlocks premium`() = runBlocking {
        val provider = FakeBillingProvider(purchaseOutcome = PurchaseOutcome.Cancelled)
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.Cancelled, repository.purchase(activity))
        assertFalse(store.state.value.isActive)
        assertEquals(0, provider.verifyCount)
    }

    @Test
    fun `pending purchase stays locked until the store confirms it`() = runBlocking {
        val provider = FakeBillingProvider(purchaseOutcome = PurchaseOutcome.Pending)
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.Pending, repository.purchase(activity))
        assertFalse(store.state.value.isActive)
    }

    @Test
    fun `a failed verification leaves the entitlement inactive`() = runBlocking {
        val provider = FakeBillingProvider(
            verification = VerificationResult(valid = false, failure = BillingFailure.VERIFICATION_FAILED),
        )
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.VerificationFailed, repository.purchase(activity))
        assertFalse(store.state.value.isActive)
        assertEquals(0, provider.acknowledgeCount)
    }

    @Test
    fun `acknowledgement failure does not grant premium`() = runBlocking {
        val provider = FakeBillingProvider(acknowledgeThrows = true)
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        val result = repository.purchase(activity)
        assertEquals(
            PremiumActionResult.Failed(BillingFailure.ACKNOWLEDGEMENT_FAILED),
            result,
        )
        assertFalse(store.state.value.isActive)
    }

    @Test
    fun `restore verifies the stored purchase before activation`() = runBlocking {
        val provider = FakeBillingProvider(
            restoreOutcome = PurchaseOutcome.Success(samplePurchase),
        )
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.Activated, repository.restore())
        assertTrue(store.state.value.isActive)
        assertEquals(1, provider.acknowledgeCount)
    }

    @Test
    fun `restore reports no purchase when nothing is owned`() = runBlocking {
        val provider = FakeBillingProvider(
            restoreOutcome = PurchaseOutcome.NoPurchase,
            purchaseRecords = emptyList(),
        )
        val repository = PremiumRepository(provider, FakeEntitlementStore())

        assertEquals(PremiumActionResult.NoPurchase, repository.restore())
    }

    @Test
    fun `restore keeps an already active entitlement when store is offline`() = runBlocking {
        val provider = FakeBillingProvider(
            restoreOutcome = PurchaseOutcome.NoPurchase,
            purchaseRecords = emptyList(),
        )
        val store = FakeEntitlementStore(activeEntitlement())
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.AlreadyActive, repository.restore())
        assertTrue(store.state.value.isActive)
    }

    @Test
    fun `unconfigured billing never fakes a purchase`() = runBlocking {
        val provider = FakeBillingProvider(isConfigured = false)
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.NotConfigured, repository.purchase(activity))
        assertFalse(store.state.value.isActive)
        assertEquals(0, provider.purchaseCount)
        assertEquals(0, provider.verifyCount)
    }

    @Test
    fun `already-owned purchase is verified through queryPurchases`() = runBlocking {
        val provider = FakeBillingProvider(purchaseOutcome = PurchaseOutcome.AlreadyOwned)
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.Activated, repository.purchase(activity))
        assertTrue(store.state.value.isActive)
    }

    @Test
    fun `purchase failure is surfaced without unlocking`() = runBlocking {
        val provider = FakeBillingProvider(
            purchaseOutcome = PurchaseOutcome.Failed(BillingFailure.NETWORK),
        )
        val store = FakeEntitlementStore()
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.Failed(BillingFailure.NETWORK), repository.purchase(activity))
        assertFalse(store.state.value.isActive)
    }

    @Test
    fun `an expired local entitlement is never treated as active`() = runBlocking {
        val provider = FakeBillingProvider(
            restoreOutcome = PurchaseOutcome.NoPurchase,
            purchaseRecords = emptyList(),
        )
        val expired = activeEntitlement().copy(expiresAt = System.currentTimeMillis() - 1)
        val store = FakeEntitlementStore(expired)
        val repository = PremiumRepository(provider, store)

        assertEquals(PremiumActionResult.NoPurchase, repository.restore())
        assertFalse(expired.isActiveAt(System.currentTimeMillis()))
    }
}

private class FakeBanner(
    override val isConfigured: Boolean,
) : BannerAdProvider {
    override fun createBannerView(context: Context, onFillChanged: (Boolean) -> Unit): View? = null
    override fun destroyBannerView(view: View) = Unit
}

private class FakeRewarded(
    override val isConfigured: Boolean,
) : RewardedAdProvider {
    override suspend fun show(context: Context): Boolean = isConfigured
}

class AdManagerTest {
    @Test
    fun `premium suppresses banners immediately`() {
        val manager = AdManager(FakeBanner(true), FakeRewarded(true))
        assertFalse(manager.shouldShowBanner(isPremium = true))
        assertTrue(manager.shouldShowBanner(isPremium = false))
    }

    @Test
    fun `unconfigured placeholders never show or promise an ad`() {
        val manager = AdManager(FakeBanner(false), FakeRewarded(false))
        assertFalse(manager.shouldShowBanner(isPremium = false))
        assertFalse(manager.canOfferRewardedAd(isPremium = false))
        assertFalse(manager.bannerConfigured)
        assertFalse(manager.rewardedConfigured)
    }

    @Test
    fun `rewarded ads are unavailable to premium users`() {
        val manager = AdManager(FakeBanner(true), FakeRewarded(true))
        assertFalse(manager.canOfferRewardedAd(isPremium = true))
        assertTrue(manager.canOfferRewardedAd(isPremium = false))
    }
}
