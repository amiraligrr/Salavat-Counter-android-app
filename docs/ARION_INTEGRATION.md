# ARION integration — Salavat Counter 1.1.0

_Salavat Counter is connected to ARION (`https://arion.amiraligrr.ir`)._

## Registered application

| Item | Value |
|---|---|
| ARION application | Salavat Counter (numeric id `7`) |
| ARION App ID | `app_3806865a9e19` |
| Android package | `ir.amiraligrr.salavatcounter` |
| Version registered | `1.1.0` |
| Base URL | `https://arion.amiraligrr.ir/api/v1` |
| Android SDK | `com.amiraligrr.arion:arion-sdk:1.0.0` (`app/libs/arion-sdk-1.0.0.aar`) |
| Enabled modules | `analytics`, `records`, `remote_config`, `branding`, `error_reports` |
| OAuth client ID | `arion_app_app_3806865a9e19` (public client, no secret) |
| Redirect URI | `arion-ir.amiraligrr.salavatcounter://oauth/callback` |
| OAuth scopes | `openid profile` (phone/city not requested) |

Only the **public client API key** is embedded in the app (`ARION_API_KEY` in the local
`gradle.properties`, surfaced as `BuildConfig.ARION_API_KEY`). Owner/admin credentials, session
cookies, CSRF tokens and OAuth client secrets are never stored in this repository or APK.

The SDK AAR was built from the local `android-sdk/arion-sdk` module
(`./gradlew :arion-sdk:publishToMavenLocal`) so it includes `ARIONIdentity` (Login with ARION) and
the current offline queue/record support.

## Initialization and lifecycle

`SalavatApplication.onCreate()` calls `ARION.initialize(...)` once with:

- `apiKey = BuildConfig.ARION_API_KEY`
- `baseUrl = BuildConfig.ARION_BASE_URL`
- `debugLogging = BuildConfig.DEBUG`
- default `autoTrackSessions = true` and `autoTrackAppOpen = true`

`AppContainer` owns `ArionAccountRepository`, which registers an `ARIONIdentity.AuthListener` and
keeps the reactive account state. The SDK automatically records:

- `app_open` on every launch/foreground return (used for daily open counts and active users)
- `session_start` / `session_end` with `duration_ms`
- `app_close` with `session_duration_ms`

Events are stored in the SDK's private SQLite queue while offline and uploaded in batches with
idempotent UUIDs and exponential backoff. Nothing in ARION blocks the UI or the counter.

## Branding

The exact, untranslated wording **Powered by ARION** is present in:

1. The Lucky Glass cold-start intro (`ArionPoweredGlassBadge` with the official ARION mark).
2. Settings → ARION section (`ArionBrandingFull`, the official `ARIONBrandingView` FULL variant).
3. About screen (`ArionBrandingFull`).

Wherever ARION is shown as a brand, the acronym expansion is displayed too:
**ARION (Amiraligrr Resource & Intelligence Operations Network)**. It appears under the
loading intro badge and inside the official `ARIONBrandingView` FULL panel used in Settings and
About (SDK 1.0.0), and is defined as the non-translatable `arion_acronym` string resource for the
intro caption.

The `ARIONBrandingView` is kept LTR as designed, with its dark/light panel chosen from the active
theme. The fallback loading canvas also shows the ARION branding capsule.

## Login with ARION

`ArionAccountRepository` wraps the SDK OAuth 2.0 Authorization Code + PKCE S256 flow:

1. The user taps **ورود با ARION / Sign in with ARION** in onboarding or Settings.
2. The SDK creates state, nonce and PKCE S256 challenge and builds the authorize URL from
   `/sdk/connect`'s `oauth` block.
3. The app opens `ArionWebAuthActivity` — an in-app WebView browser with a close bar.
   This is launched through `ARIONIdentity.loginWithLauncher(...)` so the redirect returns
   reliably even when the device's system browser (for example Qwant on Genymotion) ignores
   custom-scheme URLs.
4. When `arion-ir.amiraligrr.salavatcounter://oauth/callback` loads, the WebView forwards it to
   `MainActivity` (`singleTask`), whose `onCreate` and `onNewIntent` call
   `ARIONIdentity.handleRedirect(intent)`.
5. The SDK validates state, exchanges the code + verifier, validates/stores tokens privately,
   calls `/oauth/userinfo`, links the installation via `/sdk/identity/link`, and exposes the
   signed-in `ArionUser`.
6. The Settings account card shows the user's **loaded ARION avatar** (`picture`/`avatar_url`,
   resolved against the ARION origin and fetched as a raster image with an ARION-gradient initial
   fallback), display name, a link to the ARION panel (`https://arion.amiraligrr.ir/portal/`)
   and sign-out. No phone number or extra personal data is shown. The onboarding last page offers sign-in with ARION **or** a prominent
   **ورود به‌عنوان مهمان / Continue as guest** button.

Cancelling the WebView calls `ARIONIdentity.cancelLogin()` and reports `cancelled` without
blocking the app. If remote config sets `identity_login_enabled = false`, the sign-in button is
disabled and the guest path remains available.

### Guest mode still logs

Guests are fully usable offline and are still tracked by ARION:
`onboarding_guest_selected` → `onboarding_completed` → `screen_view` → feature events, with
`account_mode = guest` and `signed_in = false` in every event's context. Signed-in users carry
`account_mode = arion` and `signed_in = true`.

## Analytics events

Automatic events:

- `app_open`, `session_start`, `session_end`, `app_close`

Every event also carries the context properties:
`language`, `theme_mode`, `theme_style`, `premium`, `signed_in`, `account_mode`, `app_version`.

Screen events (`screen_view` with `screen`):

`onboarding`, `counter`, `statistics`, `history`, `library`, `goals`, `settings`, `premium`,
`about`, `legal_privacy`, `legal_notices`.

Product events:

| Area | Events |
|---|---|
| Onboarding | `onboarding_step_viewed`, `onboarding_language_selected`, `onboarding_theme_selected`, `onboarding_arion_login_clicked`, `onboarding_guest_selected`, `onboarding_completed` |
| Counter | `counter_increment` (source `app` or `widget`), `counter_undo`, `counter_target_reached`, `counter_mode_changed`, `counter_session_reset`, `target_changed` |
| Library | `dhikr_selected`, `dhikr_created`, `dhikr_updated`, `dhikr_deleted` |
| Goals | `goal_updated`, `daily_reminder_changed`, `daily_reminder_time_changed` |
| History | `history_filter_changed`, `history_sort_changed`, `history_session_deleted` |
| Settings | `theme_mode_changed`, `theme_style_changed`, `language_changed`, `haptics_changed`, `sound_changed`, `animations_changed`, `counter_style_changed`, `default_target_changed`, `counter_notification_changed`, `backup_created`, `history_exported`, `backup_restored`, `data_cleared` |
| Premium | `premium_purchase_started`, `premium_purchase_result`, `premium_restore_started`, `premium_restore_result`, `royal_preview_activated`, `rewarded_preview_started`, `rewarded_preview_completed`, `rewarded_preview_failed` |
| ARION account | `arion_login_started`, `arion_login_success`, `arion_login_failed`, `arion_logout`, `arion_profile_refreshed`, `arion_panel_opened` |
| Errors | `ARION.reportError(...)` for handled backup/export/dhikr/data failures (no secrets or personal content) |

## Dynamic records

Published schemas in ARION and used by `ArionTelemetry.record(...)`:

### `counter_session`

Recorded when a non-empty counting session is finished/reset from the counter.

| Field | Type | Required | Notes |
|---|---|---|---|
| `dhikr_id` | string | no | Built-in or custom dhikr id |
| `dhikr_name` | string | yes | Localized display name |
| `count` | integer | yes | Final session count |
| `target` | integer | yes | Active target (min 1) |
| `completed` | boolean | yes | Count >= target |
| `mode` | enum | yes | `circle` or `tasbih` |
| `duration_ms` | integer | no | Session duration, capped at 24 h |
| `source` | string | no | `app` |

### `premium_purchase`

Recorded for purchase/restore outcomes using the verified store result only (no payment details,
no purchase token). Fields: `product_id` (required), `status` enum
(`success`, `cancelled`, `pending`, `failed`, `verification_failed`, `restored`, `already_active`),
`store`, `plan` (`three_month`).

## Verification performed (2026-12-23, Genymotion Android 15)

- Dashboard shows **Connected**, SDK `1.0.0`, app `1.1.0-debug`, all five enabled modules verified
  (`analytics`, `records`, `remote_config`, `branding`, `error_reports`).
- Live events received and checked via the owner API: `app_open`, `session_start`, `app_close`,
  `session_end`, `onboarding_*`, `screen_view`, theme changes, `counter_increment`,
  `arion_login_started`, `arion_login_success`, `arion_profile_refreshed`.
- Real Login with ARION succeeded in the WebView flow and linked the Genymotion installation.
- Guest onboarding path and subsequent private counting events were verified with
  `account_mode = guest`.
- Real `counter_session` record ingestion succeeded: finishing a 6-count Salawat session created record #49 in schema `counter_session` (fields: dhikr_id, localized name, count=6, target=100, completed=false, mode=circle, duration_ms, source=app).
- The Settings **ARION panel** link (`https://arion.amiraligrr.ir/portal/`) was tapped and opened the ARION portal in the browser.

Live Myket purchase/restore cannot be executed on Genymotion because the Myket store app and a
test account are absent; the code path and record schema remain ready for a real device test.
