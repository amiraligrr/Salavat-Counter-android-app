package ir.amiraligrr.salavatcounter.ui.premium

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ir.amiraligrr.salavatcounter.AppContainer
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
            status.value = when (val result = repository.purchase(activity)) {
                PremiumActionResult.Activated, PremiumActionResult.AlreadyActive -> PurchaseUiStatus.IDLE
                PremiumActionResult.Cancelled -> PurchaseUiStatus.CANCELLED
                PremiumActionResult.Pending -> PurchaseUiStatus.PENDING
                PremiumActionResult.NoPurchase -> PurchaseUiStatus.NO_PURCHASE
                PremiumActionResult.NotConfigured -> PurchaseUiStatus.NOT_CONFIGURED
                PremiumActionResult.VerificationFailed -> PurchaseUiStatus.VERIFICATION_FAILED
                is PremiumActionResult.Failed -> PurchaseUiStatus.FAILED
            }
        }
    }

    fun restore() {
        if (status.value == PurchaseUiStatus.PURCHASING || status.value == PurchaseUiStatus.RESTORING) return
        viewModelScope.launch {
            status.value = PurchaseUiStatus.RESTORING
            status.value = when (val result = repository.restore()) {
                PremiumActionResult.Activated, PremiumActionResult.AlreadyActive -> PurchaseUiStatus.IDLE
                PremiumActionResult.Cancelled -> PurchaseUiStatus.CANCELLED
                PremiumActionResult.Pending -> PurchaseUiStatus.PENDING
                PremiumActionResult.NoPurchase -> PurchaseUiStatus.NO_PURCHASE
                PremiumActionResult.NotConfigured -> PurchaseUiStatus.NOT_CONFIGURED
                PremiumActionResult.VerificationFailed -> PurchaseUiStatus.VERIFICATION_FAILED
                is PremiumActionResult.Failed -> PurchaseUiStatus.FAILED
            }
        }
    }

    fun grantRoyalPreview(hours: Int = 24) {
        viewModelScope.launch {
            val until = System.currentTimeMillis() + hours * 60L * 60L * 1000L
            container.preferences.setRoyalPreviewUntil(until)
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
