package ir.amiraligrr.salavatcounter.data.ads

import ir.amiraligrr.salavatcounter.BuildConfig

/**
 * Advertising boundary. These placeholders deliberately report "not available" instead of
 * pretending to show an ad. When Tapsell credentials and zone IDs are supplied, the SDK-backed
 * implementations can be attached here without touching screens or the entitlement logic.
 */
interface BannerAdProvider {
    val isConfigured: Boolean
    val isReady: Boolean
}

interface RewardedAdProvider {
    val isConfigured: Boolean
    val isReady: Boolean
    suspend fun show(onReward: (RewardedBenefit) -> Unit): Boolean
}

enum class RewardedBenefit {
    TEMPORARY_THEME,
    DECORATIVE_STYLE,
}

/**
 * Tapsell banner placeholder. No SDK request is made and no fake creative is displayed.
 * Integration point: load a Tapsell banner with TAPSELL_BANNER_ZONE_ID into a host view.
 */
class TapsellBannerAdProvider(
    private val appKey: String = BuildConfig.TAPSELL_APP_KEY,
    private val zoneId: String = BuildConfig.TAPSELL_BANNER_ZONE_ID,
) : BannerAdProvider {
    override val isConfigured: Boolean = appKey.isNotBlank() && zoneId.isNotBlank()
    override val isReady: Boolean = false // requires the real Tapsell adapter
}

/**
 * Tapsell rewarded-video placeholder. Rewarded benefits are optional and decorative only; the app
 * never gates essential counting behind an ad. Premium suppresses every call from AdManager.
 */
class TapsellRewardedAdProvider(
    private val appKey: String = BuildConfig.TAPSELL_APP_KEY,
    private val zoneId: String = BuildConfig.TAPSELL_REWARDED_ZONE_ID,
) : RewardedAdProvider {
    override val isConfigured: Boolean = appKey.isNotBlank() && zoneId.isNotBlank()
    override val isReady: Boolean = false

    override suspend fun show(onReward: (RewardedBenefit) -> Unit): Boolean = false
}

class AdManager(
    private val bannerProvider: BannerAdProvider,
    private val rewardedProvider: RewardedAdProvider,
) {
    fun shouldShowBanner(isPremium: Boolean): Boolean =
        !isPremium && bannerProvider.isConfigured && bannerProvider.isReady

    fun canOfferRewardedAd(isPremium: Boolean): Boolean =
        !isPremium && rewardedProvider.isConfigured && rewardedProvider.isReady

    suspend fun showRewardedAd(isPremium: Boolean, onReward: (RewardedBenefit) -> Unit): Boolean {
        if (!canOfferRewardedAd(isPremium)) return false
        return rewardedProvider.show(onReward)
    }
}
