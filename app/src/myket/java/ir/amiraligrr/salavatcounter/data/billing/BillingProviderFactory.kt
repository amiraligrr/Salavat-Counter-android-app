package ir.amiraligrr.salavatcounter.data.billing

import android.content.Context
import ir.amiraligrr.salavatcounter.BuildConfig
import ir.amiraligrr.salavatcounter.domain.billing.PremiumBillingProvider

object BillingProviderFactory {
    fun create(context: Context): PremiumBillingProvider {
        val config = StoreBillingConfig(
            productId = BuildConfig.PREMIUM_PRODUCT_ID,
            publicKey = BuildConfig.BILLING_PUBLIC_KEY.trim(),
        )
        return MyketBillingProvider(context.applicationContext, config)
    }
}
