package ir.amiraligrr.salavatcounter.data.ads

import android.app.Application
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import ir.amiraligrr.salavatcounter.BuildConfig
import ir.tapsell.sdk.Tapsell
import ir.tapsell.sdk.TapsellAd
import ir.tapsell.sdk.TapsellAdRequestListener
import ir.tapsell.sdk.TapsellAdRequestOptions
import ir.tapsell.sdk.TapsellAdShowListener
import ir.tapsell.sdk.TapsellShowOptions
import ir.tapsell.sdk.bannerads.TapsellBannerType
import ir.tapsell.sdk.bannerads.TapsellBannerView
import ir.tapsell.sdk.bannerads.TapsellBannerViewEventListener
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

interface BannerAdProvider {
    val isConfigured: Boolean
    fun createBannerView(context: Context, onFillChanged: (Boolean) -> Unit): View?
    fun destroyBannerView(view: View)
}

interface RewardedAdProvider {
    val isConfigured: Boolean
    suspend fun show(context: Context): Boolean
}

/**
 * Tapsell SDK initialization is isolated here. It is called once from Application; if no app key
 * is configured, the SDK is never initialized and no ad request can be made.
 */
object TapsellInitializer {
    private const val TAG = "SalavatTapsell"

    fun initialize(application: Application) {
        if (BuildConfig.TAPSELL_APP_KEY.isBlank()) return
        runCatching {
            Tapsell.setDebugMode(application, false)
            Tapsell.initialize(application, BuildConfig.TAPSELL_APP_KEY)
        }.onFailure { error ->
            Log.e(TAG, "Tapsell initialization failed: ${error.message}", error)
        }
    }
}

/**
 * Real Tapsell banner provider. Creates one banner view on demand and reports fill state to the
 * Compose slot. If there is no fill, the slot stays collapsed; no fake creative is shown.
 */
class TapsellBannerAdProvider(
    private val appKey: String = BuildConfig.TAPSELL_APP_KEY,
    private val zoneId: String = BuildConfig.TAPSELL_BANNER_ZONE_ID,
) : BannerAdProvider {
    private val mainHandler = Handler(Looper.getMainLooper())

    override val isConfigured: Boolean
        get() = appKey.isNotBlank() && zoneId.isNotBlank()

    override fun createBannerView(context: Context, onFillChanged: (Boolean) -> Unit): View? {
        if (!isConfigured) return null
        val banner = TapsellBannerView(context, TapsellBannerType.BANNER_320x50, zoneId)
        banner.setBackgroundColor(Color.TRANSPARENT)

        fun postFill(filled: Boolean) {
            mainHandler.post { onFillChanged(filled) }
        }

        var retriedForInit = false
        banner.setEventListener(object : TapsellBannerViewEventListener {
            override fun onNoAdAvailable() {
                Log.w("SalavatTapsell", "Banner: no ad available")
                postFill(false)
            }

            override fun onNoNetwork() {
                Log.w("SalavatTapsell", "Banner: no network")
                postFill(false)
            }
            override fun onError(errorMessage: String) {
                if (!retriedForInit && errorMessage.contains("must be initialized", ignoreCase = true)) {
                    retriedForInit = true
                    mainHandler.postDelayed({
                        runCatching {
                            banner.loadAd(context, zoneId, TapsellBannerType.BANNER_320x50)
                        }.onFailure { postFill(false) }
                    }, 900L)
                } else {
                    postFill(false)
                }
            }

            override fun onRequestFilled() = postFill(true)
            override fun onHideBannerView() = postFill(false)
            override fun onAdClicked() = Unit
        })
        runCatching {
            banner.loadAd(context, zoneId, TapsellBannerType.BANNER_320x50)
        }.onFailure {
            Log.e("SalavatTapsell", "Banner request failed: ${it.message}", it)
            postFill(false)
        }
        return banner
    }

    override fun destroyBannerView(view: View) {
        (view as? TapsellBannerView)?.destroy()
    }
}

/**
 * Real Tapsell rewarded-video provider. A reward is reported only after the SDK says the user
 * completed the video. Failure, cancellation, no-fill and errors all return false; no local
 * shortcut can fake a reward.
 */
class TapsellRewardedAdProvider(
    private val appKey: String = BuildConfig.TAPSELL_APP_KEY,
    private val zoneId: String = BuildConfig.TAPSELL_REWARDED_ZONE_ID,
) : RewardedAdProvider {
    private val mainHandler = Handler(Looper.getMainLooper())

    override val isConfigured: Boolean
        get() = appKey.isNotBlank() && zoneId.isNotBlank()

    override suspend fun show(context: Context): Boolean {
        if (!isConfigured) return false
        return withTimeoutOrNull(REWARDED_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                val finished = AtomicBoolean(false)
                val showing = AtomicBoolean(false)
                var rewarded = false

                fun finish(result: Boolean) {
                    if (finished.compareAndSet(false, true)) continuation.resume(result)
                }

                fun present(adId: String) {
                    if (adId.isBlank() || !showing.compareAndSet(false, true)) return
                    val options = TapsellShowOptions().apply {
                        rotationMode = TapsellShowOptions.ROTATION_LOCKED_PORTRAIT
                        isImmersiveMode = true
                        isBackDisabled = false
                    }
                    runCatching {
                        Tapsell.showAd(
                            context,
                            zoneId,
                            adId,
                            options,
                            object : TapsellAdShowListener() {
                                override fun onRewarded(completed: Boolean) {
                                    if (completed) rewarded = true
                                }

                                override fun onClosed() {
                                    // Tapsell may deliver the reward callback immediately after
                                    // onClosed; give it a short window before deciding.
                                    mainHandler.postDelayed({ finish(rewarded) }, 300L)
                                }

                                override fun onError(message: String) {
                                    finish(false)
                                }
                            },
                        )
                    }.onFailure {
                        Log.e("SalavatTapsell", "Rewarded show failed: ${it.message}", it)
                        finish(false)
                    }
                }

                val requestListener = object : TapsellAdRequestListener() {
                    override fun onAdAvailable(ad: TapsellAd) {
                        present(ad.id)
                    }

                    override fun onAdAvailable(adId: String) {
                        present(adId)
                    }

                    override fun onNoAdAvailable() {
                        Log.w("SalavatTapsell", "Rewarded: no ad available")
                        finish(false)
                    }

                    override fun onNoNetwork() {
                        Log.w("SalavatTapsell", "Rewarded: no network")
                        finish(false)
                    }
                    override fun onError(message: String) {
                        Log.w("SalavatTapsell", "Rewarded request error: $message")
                        finish(false)
                    }
                }

                runCatching {
                    Tapsell.requestAd(
                        context,
                        zoneId,
                        TapsellAdRequestOptions(TapsellAdRequestOptions.CACHE_TYPE_CACHED),
                        requestListener,
                    )
                }.onFailure {
                    Log.e("SalavatTapsell", "Rewarded request failed: ${it.message}", it)
                    finish(false)
                }
            }
        } ?: false
    }

    private companion object {
        const val REWARDED_TIMEOUT_MS = 90_000L
    }
}

class AdManager(
    private val bannerProvider: BannerAdProvider,
    private val rewardedProvider: RewardedAdProvider,
) {
    val bannerConfigured: Boolean get() = bannerProvider.isConfigured
    val rewardedConfigured: Boolean get() = rewardedProvider.isConfigured

    fun shouldShowBanner(isPremium: Boolean): Boolean =
        !isPremium && bannerProvider.isConfigured

    fun canOfferRewardedAd(isPremium: Boolean): Boolean =
        !isPremium && rewardedProvider.isConfigured

    fun createBannerView(
        context: Context,
        isPremium: Boolean,
        onFillChanged: (Boolean) -> Unit,
    ): View? {
        if (!shouldShowBanner(isPremium)) return null
        return bannerProvider.createBannerView(context, onFillChanged)
    }

    fun destroyBannerView(view: View) {
        bannerProvider.destroyBannerView(view)
    }

    suspend fun showRewardedAd(context: Context, isPremium: Boolean): Boolean {
        if (!canOfferRewardedAd(isPremium)) return false
        return rewardedProvider.show(context)
    }
}
