# Architecture

## Overview

Salavat Counter follows a pragmatic MVVM / clean-layer split. The UI depends on domain models and repository contracts, while Room and DataStore stay in the data layer. A single `AppContainer` owns the object graph.

```
UI (Compose) ── ViewModel (StateFlow) ── Repository ── Room / DataStore / Store SDK boundary
     ▲                    │                   │
     └── pure formatting ─┴── pure statistics / date rules
```

The app is offline-first. Counting, history, goals and statistics never require a network connection. ARION analytics queues events locally and Login with ARION is optional; the app remains fully usable as a guest or offline. Store billing and advertising are optional boundaries that report unavailability cleanly when unconfigured.

## Threading

- UI work always happens on the main thread.
- Room writes and backups use IO dispatchers.
- Counter writes are serialized through a `Mutex` in `CounterViewModel`; each tap updates local UI state immediately and persists atomically in Room.
- Statistics are derived from Room flows; no counters are fabricated in the UI.

## Persistence model

### Room — `salavat_counter.db` version 1

| Table | Purpose |
|---|---|
| `dhikrs` | built-in and custom Dhikr records; soft-archived custom entries keep history intact |
| `counter_states` | exactly one active counter per Dhikr: count, target, session start, last increment day, target-reached marker |
| `daily_counts` | aggregate per (`dhikrId`, local `epochDay`) used for all statistics |
| `sessions` | immutable snapshots of finished sessions with names captured at archive time |
| `goals` | one overall goal + optional per-Dhikr goals |
| `achievements` | reserved local achievement records (no cloud dependency) |

`sessions` uses name snapshots so deleting or archiving a custom Dhikr cannot corrupt history. Deleting a history record does not rewrite daily totals, by design; daily totals are the source of truth for personal statistics.

Migrations are explicit: `AppDatabase.ALL_MIGRATIONS` is intentionally empty at schema version 1. Before a schema change, add a `Migration` and a migration test; destructive fallback is not used.

### DataStore — `user_preferences`

Theme, language, sound/haptics/animations, counter style, default target, selected Dhikr, onboarding flag, reminder settings, counter-notification preference and the **verified** Premium entitlement are persisted. Premium can only be written by `PremiumRepository` after a provider returns a valid verification; it is never included in user backups.

## Counter write path

1. The tap updates the local `StateFlow` immediately for a responsive count.
2. A coroutine takes the counter `Mutex` and performs one transaction:
   - increment `counter_states.count` (and set `targetReachedAt` on the crossing),
   - increment the `daily_counts` row for today,
   - read the authoritative post-write state.
3. The repository returns whether the target was just reached; only that transition triggers the completion notification.
4. Undo decrements the same daily bucket that supplied the most recent increment.
5. Finish/reset archives a session snapshot, then clears only the active counter. Daily totals and streak stay intact.

The widget action uses the same repository transaction, so widget taps and in-app taps share one data source.

## ARION integration

```
SalavatApplication → ARION.initialize (public client key, base URL)
AppContainer → ArionAccountRepository (OAuth PKCE state, avatar/profile state)
UI → ArionTelemetry → ARION SDK (events + records + errors, offline SQLite queue)
MainActivity/ArionWebAuthActivity → ARIONIdentity.handleRedirect(intent)
```

- `ArionTelemetry` is a defensive fire-and-forget wrapper; failures never affect the counter.
- Every event merges app context (`language`, `theme_mode`, `theme_style`, `premium`, `signed_in`, `account_mode`, `app_version`).
- `ArionAccountRepository` owns Login with ARION via `loginWithLauncher` and `ArionWebAuthActivity`; the WebView forwards the custom-scheme redirect to `MainActivity`, and `onCreate`/`onNewIntent` call `ARIONIdentity.handleRedirect`.
- The SDK automatically records `app_open`, `session_start`, `session_end` and `app_close`; no manual duplicate app-open is sent.
- Dynamic records are schema-validated: `counter_session` on finishing a non-empty session and `premium_purchase` on verified store outcomes. Purchase tokens and personal data are never put in event properties or records.
- The public client key lives in `gradle.properties`/`BuildConfig`; owner credentials, cookies and OAuth secrets are never in the repo or APK.

## Statistics

`StatisticsSnapshot` contains only real aggregated daily data. Pure functions calculate current and longest streak, active days, best day and period totals. Per-Dhikr totals are grouped from daily rows; sessions provide the history count.

Persian dates use a port of the jalaali-js astronomical break-year algorithm (not the oversimplified 33-year formula), including the 1403 leap edge case. Persian numbers are converted at the presentation layer.

## Premium entitlement

```
PremiumScreen → PremiumViewModel → PremiumRepository → PremiumBillingProvider
                                                   └── EntitlementStore (DataStore)
```

- `isConfigured == false` → no product, no invented price, no purchase attempt.
- A store response is only a candidate. `verifyPurchase()` must return valid before entitlement is saved.
- Acknowledge is called where the store requires it; failure does not unlock Premium.
- Cancelled and pending purchases never unlock.
- Restore re-queries/verifies store purchases.
- `refreshEntitlement()` does not revoke an existing verified entitlement merely because the device is offline.
- Billing secrets must stay server-side or in local Gradle properties; none are committed.
- The `Royal Gold` visual palette is selected only when the verified entitlement (or rewarded preview) is active; otherwise the app falls back to Lucky Glass.

## Advertising

`AdManager` combines a banner provider and rewarded-video provider with Premium entitlement:

- Premium → banners and rewarded prompts are unavailable immediately.
- Not configured → providers report unavailable; no placeholder creative is shown and no SDK call is made.
- Rewarded benefits are optional/decorative only; core counting is never gated behind an ad.

Tapsell SDK imports remain inside `data/ads`; the UI receives only a banner view handle through `AdManager`, and rewarded completion returns a boolean. Premium entitlement is evaluated before a banner view is created or a rewarded request is made.

## Widget and reminders

- `CounterWidget` reads the selected Dhikr, active counter and today's total, then renders a Glance layout with a real `+1` action. It re-renders on action and when the app leaves the foreground; Android's own 30-minute widget update limit is respected.
- Reminders use WorkManager unique periodic work. Enabling/disabling or changing the time reschedules it. The notification is optional and checks runtime notification permission each run.
- Counter notifications are low-importance, silent, dismissible and updated with a light throttle. The feature defaults off.

## Localization and theming

- `values/strings.xml` is English; `values-fa/strings.xml` is a complete Persian translation.
- Persian month names live in string arrays; the user-facing layout direction follows the selected locale automatically.
- Language selection is persisted in DataStore and applied synchronously through a wrapped configuration context (`LocaleController`), defaulting fresh installs to Persian. An explicit system choice follows device locale.
- **Lucky Glass / Aurora Violet-Cyan** is the default theme style: deep navy aurora dark palette, independent light palette, layered glass surfaces, floating 4-item glass navigation, animated orbs respecting reduced motion, and gradient CTA/progress accents.
- Classic emerald/gold and premium Royal Gold are alternative `ThemeStyle` values in Settings.
- Typography uses bundled Vazirmatn (with ExtraBold) and Inter (switchable by Persian/English locale in Lucky Glass) plus Amiri for Arabic Dhikr calligraphy.
- The cold-start intro is a Compose overlay with fixed dark aurora, glass logo frame, `Powered by ARION` capsule, 2s gradient progress and 400ms fade/scale-out.
