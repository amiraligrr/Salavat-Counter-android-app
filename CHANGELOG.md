# Changelog

All notable changes to Salavat Counter are recorded here.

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
