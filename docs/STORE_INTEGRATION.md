# Store and monetization integration

This document defines what is ready in the repository and exactly what remains before publishing a paid upgrade inside the existing free applications.

## Non-negotiable product rules

- One application per store. Premium is unlocked **inside the installed app**.
- Never create a separate Premium application or APK.
- Never hardcode a price or invent a product ID.
- Never unlock Premium from a local preference alone.
- Never fake an advertisement or a successful purchase.
- Never commit private keys, product secrets or server credentials.

## Build variants

| Flavor | BuildConfig.STORE | Target distribution |
|---|---|---|
| `myket` | `"myket"` | Myket |
| `bazaar` | `"bazaar"` | Cafe Bazaar |

Both flavors currently share the release application ID `ir.amiraligrr.salavatcounter`. If a store requires a distinct application ID, change `applicationId` inside the relevant product flavor, not the billing architecture.

Debug builds use `ir.amiraligrr.salavatcounter.debug` and can coexist with a release build.

## Configuration values

Supply these in your personal Gradle properties or CI secrets; defaults are empty strings:

```properties
SALAVAT_PREMIUM_PRODUCT_ID=
SALAVAT_BILLING_PUBLIC_KEY=
TAPSELL_APP_KEY=
TAPSELL_BANNER_ZONE_ID=
TAPSELL_REWARDED_ZONE_ID=
```

`app/build.gradle.kts` maps them to flavor-independent `BuildConfig` fields. `StoreBillingProvider` deliberately keeps `integrationReady = false` until a real SDK adapter is attached. As a result:

- `PremiumBillingProvider.isConfigured` is false,
- no price is shown,
- no purchase attempt is made,
- the UI explains that purchases are not configured.

This is the correct behaviour for a build without store registration.

## Billing contract

`app/src/main/java/.../domain/billing/BillingModels.kt`

```kotlin
interface PremiumBillingProvider {
    val store: StoreChannel
    val isConfigured: Boolean

    suspend fun connect(): Boolean
    suspend fun getProductDetails(): BillingProduct?
    suspend fun purchasePremium(): PurchaseOutcome
    suspend fun queryPurchases(): List<PurchaseRecord>
    suspend fun restorePurchases(): PurchaseOutcome
    suspend fun acknowledgePurchaseIfRequired(purchase: PurchaseRecord)
    suspend fun verifyPurchase(purchase: PurchaseRecord): VerificationResult
}
```

### Myket adapter

Implement `MyketBillingProvider` using the official Myket in-app billing SDK:

1. Initialise the SDK with the store configuration.
2. Connect and request the product details; return the **store-provided formatted price**.
3. Launch the purchase for `BuildConfig.PREMIUM_PRODUCT_ID`.
4. Map the store's result explicitly to the shared `PurchaseOutcome` variants:
   - successful purchase → `Success(PurchaseRecord)`,
   - user cancellation → `Cancelled`,
   - pending transaction → `Pending`,
   - owned item → `AlreadyOwned` or a verifiable `Success`,
   - other errors → `Failed(BillingFailure.X)`.
5. Implement `verifyPurchase` according to Myket's documented verification. If server verification is required, call your backend here; do not embed a private secret in the APK.
6. Implement acknowledgement only if the store requires it.
7. Select it automatically through `BillingProviderFactory` when `BuildConfig.STORE == "myket"`.

Keep all Myket imports inside `MyketBillingProvider`/`data/billing`. Never mix them with Poolakey.

### Cafe Bazaar adapter

Implement `BazaarBillingProvider` using Cafe Bazaar's official **Poolakey** SDK:

1. Create the Poolakey `BillingClient` with the store security parameters.
2. Connect, query the product and return Bazaar's formatted price.
3. Purchase `BuildConfig.PREMIUM_PRODUCT_ID`, mapping results to the shared outcome type.
4. Query owned products for restore.
5. Verify the purchase signature/state according to Bazaar's documentation. If a public key is used, it must come from local configuration or (preferably) server verification, never a hardcoded secret.
6. Consume/acknowledge only if required by the product type.
7. Keep imports isolated inside `BazaarBillingProvider`.

### Premium visibility

`PremiumRepository` is the only class allowed to call `EntitlementStore.save`. It requires:

```
purchase → provider.verifyPurchase() == valid → acknowledgement succeeds → save entitlement
```

`verifyExistingPurchases()` covers "already owned" and restore paths. `refreshEntitlement()` can be called when opening the Premium screen or app foreground; it re-queries the store, but does not revoke a previously verified entitlement just because the device is offline.

`PremiumEntitlement` stores active flag, store key, verification date and purchase token locally. It is deliberately excluded from JSON backups. If a stronger anti-tamper/account model is desired, add server-side entitlement verification before display, while retaining offline grace behaviour.

## Advertising (Tapsell)

The app's `AdManager` and provider interfaces are ready. Tapsell is intentionally not linked yet:

- `TapsellBannerAdProvider.isReady` is false, so `shouldShowBanner()` returns false and no empty ad is displayed.
- `TapsellRewardedAdProvider.show()` returns false and never invokes a reward callback.
- Premium users are suppressed at the `AdManager` policy level before any provider check.
- No placement IDs were invented.

To complete the integration:

1. Add the official Tapsell SDK dependency and any required repositories.
2. Initialise Tapsell once in the Application (only when `TAPSELL_APP_KEY` is configured).
3. Implement banner load/error/ready callbacks in `TapsellBannerAdProvider`.
4. Implement rewarded load/show/closed/reward callbacks in `TapsellRewardedAdProvider`.
5. Add only banner placements that never overlap or interfere with the counter. Use `PremiumRepository.isPremium` → `AdManager` to hide immediately after activation.
6. Only data-driven optional/decorative benefits may be rewarded; never essential counting, history or data export.
7. Update the baked Privacy policy and store data-safety declarations before shipping ads.

No ad request should occur when the build has no Tapsell credentials. The current placeholders meet that requirement.

## Release checklist

- [ ] Register the package in Myket and Cafe Bazaar.
- [ ] Register the one-time Premium product in each store and record its actual product ID.
- [ ] Implement and test Myket billing with a store test account.
- [ ] Implement and test Poolakey billing with a Bazaar test account.
- [ ] Verify valid, cancelled, failed, pending, already-owned and restored purchases on a real device.
- [ ] Confirm Premium hides ads and unlocks the intended extra features immediately.
- [ ] Decide server-side verification if required; host the verification endpoint.
- [ ] Configure Tapsell credentials/placement IDs and test load/failure paths.
- [ ] Update Privacy policy / store disclosures for billing and ads.
- [ ] Create a private release keystore and build signed release APKs/AABs.
- [ ] Test fresh install, upgrade, backup/restore and process death on API 26, 30, 33+.
- [ ] Verify the Persian RTL and English LTR store screenshots.
- [ ] Publish version 1.0.0.
