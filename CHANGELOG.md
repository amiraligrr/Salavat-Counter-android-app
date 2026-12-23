# Changelog

All notable changes to Salavat Counter are recorded here.

## [1.1.0] — 2026-12-23

### Added

- **ARION integration** with official Android SDK 1.0.0: application registered as `app_3806865a9e19`, public client key in local Gradle properties, `ARION.initialize` in `SalavatApplication`, automatic `app_open` / session lifecycle logging, offline queueing, remote config, error reports, branding and dynamic records.
- **"Powered by ARION"** on the launch intro, loading fallback, Settings (official full `ARIONBrandingView`) and About; exact untranslated wording.
- **Login with ARION** (OAuth 2.0 Authorization Code + PKCE S256) via an in-app WebView browser that forwards `arion-ir.amiraligrr.salavatcounter://oauth/callback` to `MainActivity`; onboarding offers Sign in with ARION or a prominent Continue as guest button. Guest usage is fully logged with `account_mode = guest`.
- **Settings ARION account card** with the user's loaded ARION avatar (`picture`/`avatar_url`, rounded-square, gradient-initial fallback), display name, ARION panel link and sign-out; no phone number or extra personal data shown.
- Complete usage logging: automatic app opens/sessions, screen views for every route, onboarding, counter increments/undo/target reached/session reset/target change, dhikr library CRUD, goals/reminders, history actions, settings/theme/language changes, backup/export/restore/clear, premium purchase/restore outcomes and rewarded previews, ARION login/logout/profile refresh, plus handled error reports. Every event carries language, theme mode/style, premium, signed-in, guest/arion mode and app version context.
- Dynamic record schemas `counter_session` (finished sessions with count, target, completion, mode, duration) and `premium_purchase` (verified outcome only, no payment details or token).
- **Lucky Glass / Aurora Violet-Cyan** theme as the new default: deep navy/black aurora dark palette, independent light palette, layered frosted glass cards/surfaces, radial aurora glows with slow orbs, violet/cyan accents, gradient progress ring, Inter/Vazirmatn ExtraBold typography, glass-framed launch intro with 2s progress and 400ms fade/scale, 4-item floating glass bottom navigation (Counter, Statistics, History, Settings), gradient primary CTA with 5.6s sheen and press scale, reduced-motion support.
- `ui.arion.ArionWebAuthActivity`, `ArionAccountRepository`, `ArionTelemetry`, reusable glass/CTA components, Inter + Vazirmatn ExtraBold fonts and ARION emblem asset.
- 43 unit/Robolectric tests including Persian-first/Lucky Glass defaults and exact ARION attribution wording.

### Changed

- Default theme is now Dark Lucky Glass; Classic emerald and premium Royal Gold remain selectable in Settings.
- History is now a primary bottom-navigation tab; pushed detail screens keep the floating-glass/backdrop layout.
- Version bumped to **1.1.0** (versionCode 2), ARION dashboard version matches.
- Launcher splash background moved to `#090B14` to match the Lucky Glass intro.
- Privacy policy and legal text updated for ARION analytics, optional Login with ARION, avatar/profile fields and guest mode.

### Fixed

- Login with ARION now returns reliably from browsers that ignore custom-scheme redirects (e.g. Qwant on Genymotion) by using the in-app WebView flow with redirect forwarding.
- Persian headings (launch intro, onboarding titles, page headers) no longer wrap mid-word/cut off letters.
- Removed the visible background seam behind the floating bottom navigation by rendering one continuous full-screen aurora backdrop behind the navigation shell.
- ARION branding view is forced LTR as designed, including inside Persian RTL screens.

## [1.0.0] — 2026-12-11

### Added

- Complete offline-first Salavat Counter built with Kotlin, Jetpack Compose and Material 3.
- Premium emerald/gold design system with custom typography (Vazirmatn/Amiri), hand-tuned light and dark palettes.
- Full Persian RTL and English LTR localization, Persian digits and Jalali date presentation.
- Three-page onboarding with persistent first-launch completion.
- Fast circular counter with immediate optimistic UI, Room-backed persistence, undo, finish/reset, custom/preset targets, progress ring and target-completion notification.
- Digital Tasbih bead visualization with synchronized counting.
- Six built-in Dhikr plus custom Dhikr create/edit/archive with bilingual content and targets.
- Dedicated statistics screen: real daily/lifetime totals, goal progress, current/longest streak, 7/30-day views, activity heatmap, per-Dhikr breakdown, best day, records.
- Session history with date grouping, filtering, sorting, details and confirmed deletion.
- Daily goals (overall and per-Dhikr) plus optional WorkManager daily reminder.
- Settings: theme, language, haptics, sound, animations, default counter style/target, notification preferences, data export/backup/restore/clear, About, privacy and open-source notices.
- Glance home-screen widget with real one-tap increment and synchronized data.
- Manual JSON backup/restore and CSV session export through Android's document picker.
- Premium screen with real store-provided price when configured, entitlement verification, pending/cancel/failure states and restore.
- Myket IAB integration with the registered `permium` product, public-key verification, 90-day local access and expired-purchase consumption for repurchase. Bazaar remains an explicit boundary.
- Premium `Royal Gold` theme, gated behind verified entitlement. Ad-free promise and Purchase UI remain honest while billing is unconfigured.
- Tapsell SDK integration with standard banner placement on Statistics and optional rewarded video for a temporary 24-hour Royal Gold theme preview. Ads are never shown to Premium users or on the main counting surface.
- Myket and Cafe Bazaar product flavors; signed Myket APK output produced with a dedicated external release key.
- Persian-first default language with onboarding language/theme selection.
- 41 unit/Robolectric tests covering counter, database, statistics, Jalali dates, localization, entitlement, expiry and ad suppression.
- Privacy policy draft, store integration guide, architecture notes and QA checklist.

### Known integration items

- Cafe Bazaar/Poolakey adapter still awaits registration and credentials.
- A live Myket payment test still requires a device with the Myket store and seller test setup.
- Release signing key is not included (by design).
- Additional premium counter styles and premium-only motion are intentionally not claimed until implemented; the current premium claim is limited to ad removal, the Royal Gold theme, future access and support. The free build uses Tapsell banner/rewarded placements with live public IDs.
