package ir.amiraligrr.salavatcounter.ui.premium

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ir.amiraligrr.salavatcounter.AppContainer
import ir.amiraligrr.salavatcounter.BuildConfig
import ir.amiraligrr.salavatcounter.data.arion.ArionTelemetry
import ir.amiraligrr.salavatcounter.data.repository.PremiumProductState
import ir.amiraligrr.salavatcounter.domain.billing.BillingProduct
import ir.amiraligrr.salavatcounter.domain.billing.PremiumActionResult
import ir.amiraligrr.salavatcounter.domain.billing.StoreChannel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PurchaseUiStatus {
    IDLE,
    PURCHASING,
    RESTORING,
    CANCELLED,
    PENDING,
    FAILED,
    NO_PURCHASE,
    NOT_CONFIGURED,
    VERIFICATION_FAILED,
}

data class PremiumUiState(
    val isLoading: Boolean = true,
    val isPremium: Boolean = false,
    val store: StoreChannel = StoreChannel.MYKET,
    val billingConfigured: Boolean = false,
    val priceLoading: Boolean = false,
    val product: BillingProduct? = null,
    val status: PurchaseUiStatus = PurchaseUiStatus.IDLE,
    val royalPreviewUntil: Long = 0L,
    val premiumExpiresAt: Long = 0L,
)

class PremiumViewModel(private val container: AppContainer) : ViewModel() {
    private val repository = container.premiumRepository
    private val product = MutableStateFlow<BillingProduct?>(null)
    private val priceLoading = MutableStateFlow(false)
    private val status = MutableStateFlow(PurchaseUiStatus.IDLE)
    private val entitlement = repository.entitlement
    private val royalPreviewUntil = container.preferences.settings
        .map { it.royalPreviewUntil }
        .distinctUntilChanged()

    val uiState: StateFlow<PremiumUiState> = combine(
        entitlement,
        product,
        priceLoading,
        status,
        royalPreviewUntil,
    ) { currentEntitlement, billingProduct, loading, purchaseStatus, previewUntil ->
        PremiumUiState(
            isLoading = false,
            isPremium = currentEntitlement.isActiveAt(System.currentTimeMillis()),
            store = repository.store,
            billingConfigured = repository.isBillingConfigured,
            priceLoading = loading,
            product = billingProduct,
            status = purchaseStatus,
            royalPreviewUntil = previewUntil,
            premiumExpiresAt = currentEntitlement.expiresAt,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PremiumUiState())

    init {
        loadProduct()
        viewModelScope.launch {
            if (!repository.isBillingConfigured) return@launch
            if (!repository.isPremiumNow()) {
                repository.refreshEntitlement()
            }
        }
    }

    fun loadProduct() {
        if (!repository.isBillingConfigured) {
            priceLoading.value = false
            return
        }
        viewModelScope.launch {
            priceLoading.value = true
            val result = repository.getProduct().getOrNull()
            product.value = (result as? PremiumProductState.Available)?.product
            priceLoading.value = false
        }
    }

    fun purchase(activity: Activity) {
        if (status.value == PurchaseUiStatus.PURCHASING || status.value == PurchaseUiStatus.RESTORING) return
        viewModelScope.launch {
            status.value = PurchaseUiStatus.PURCHASING
            ArionTelemetry.event(
                "premium_purchase_started",
                mapOf("store" to repository.store.key, "product_id" to BuildConfig.PREMIUM_PRODUCT_ID),
            )
            val result = repository.purchase(activity)
            status.value = when (result) {
                PremiumActionResult.Activated, PremiumActionResult.AlreadyActive -> PurchaseUiStatus.IDLE
                PremiumActionResult.Cancelled -> PurchaseUiStatus.CANCELLED
                PremiumActionResult.Pending -> PurchaseUiStatus.PENDING
                PremiumActionResult.NoPurchase -> PurchaseUiStatus.NO_PURCHASE
                PremiumActionResult.NotConfigured -> PurchaseUiStatus.NOT_CONFIGURED
                PremiumActionResult.VerificationFailed -> PurchaseUiStatus.VERIFICATION_FAILED
                is PremiumActionResult.Failed -> PurchaseUiStatus.FAILED
            }
            logPurchaseOutcome(result, restored = false)
        }
    }

    fun restore() {
        if (status.value == PurchaseUiStatus.PURCHASING || status.value == PurchaseUiStatus.RESTORING) return
        viewModelScope.launch {
            status.value = PurchaseUiStatus.RESTORING
            ArionTelemetry.event("premium_restore_started", mapOf("store" to repository.store.key))
            val result = repository.restore()
            status.value = when (result) {
                PremiumActionResult.Activated, PremiumActionResult.AlreadyActive -> PurchaseUiStatus.IDLE
                PremiumActionResult.Cancelled -> PurchaseUiStatus.CANCELLED
                PremiumActionResult.Pending -> PurchaseUiStatus.PENDING
                PremiumActionResult.NoPurchase -> PurchaseUiStatus.NO_PURCHASE
                PremiumActionResult.NotConfigured -> PurchaseUiStatus.NOT_CONFIGURED
                PremiumActionResult.VerificationFailed -> PurchaseUiStatus.VERIFICATION_FAILED
                is PremiumActionResult.Failed -> PurchaseUiStatus.FAILED
            }
            logPurchaseOutcome(result, restored = true)
        }
    }

    fun grantRoyalPreview(hours: Int = 24) {
        viewModelScope.launch {
            val until = System.currentTimeMillis() + hours * 60L * 60L * 1000L
            container.preferences.setRoyalPreviewUntil(until)
            ArionTelemetry.event("royal_preview_activated", mapOf("hours" to hours))
        }
    }

    private fun logPurchaseOutcome(result: PremiumActionResult, restored: Boolean) {
        val status = when (result) {
            PremiumActionResult.Activated -> if (restored) "restored" else "success"
            PremiumActionResult.AlreadyActive -> if (restored) "restored" else "already_active"
            PremiumActionResult.Cancelled -> "cancelled"
            PremiumActionResult.Pending -> "pending"
            PremiumActionResult.NoPurchase -> "no_purchase"
            PremiumActionResult.NotConfigured -> "not_configured"
            PremiumActionResult.VerificationFailed -> "verification_failed"
            is PremiumActionResult.Failed -> "failed"
        }
        val eventName = if (restored) "premium_restore_result" else "premium_purchase_result"
        ArionTelemetry.event(
            eventName,
            mapOf("status" to status, "store" to repository.store.key),
        )
        val recordStatus = when (status) {
            "success", "restored", "already_active", "cancelled", "pending", "verification_failed", "failed" ->
                status
            else -> null
        }
        if (recordStatus != null) {
            ArionTelemetry.record(
                "premium_purchase",
                mapOf(
                    "product_id" to BuildConfig.PREMIUM_PRODUCT_ID,
                    "status" to recordStatus,
                    "store" to repository.store.key,
                    "plan" to "three_month",
                ),
            )
        }
    }

    fun clearStatus() {
        if (status.value != PurchaseUiStatus.PURCHASING && status.value != PurchaseUiStatus.RESTORING) {
            status.value = PurchaseUiStatus.IDLE
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { PremiumViewModel(container) }
        }
    }
}

private suspend fun ir.amiraligrr.salavatcounter.data.repository.PremiumRepository.isPremiumNow(): Boolean =
    isPremium.first()
