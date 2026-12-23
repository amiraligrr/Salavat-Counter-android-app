# صلوات‌شمار · Salavat Counter

<div align="center">

**A quiet, offline-first companion for Salawat and daily Dhikr.**

Founded by **Amiraligrr**, for everyone, everywhere.

`Kotlin` · `Jetpack Compose` · `Material 3` · `Room` · `DataStore` · `Glance` · `ARION` · `RTL` · `Offline-first`

</div>

---

## The app

Salavat Counter is a premium Islamic counting app for Android. It focuses on one thing done exceptionally well: a fast, beautiful and dependable counting experience. Around it sits a complete personal practice toolkit — a bilingual Dhikr library, daily goals, session history, real statistics and a home-screen widget.

Your counting data stays on the device, and the counter works fully offline. Signing in with ARION is optional — guests get the full counting experience while anonymous app-open and feature-usage events are logged to ARION for analytics. Login with ARION adds a linked account, avatar and a direct link to the ARION panel across ARION-covered apps.

### Highlights

- **A counter built for real use** — immediate counting, undo, finish/reset, custom targets, progress ring, digital Tasbih mode, haptic and optional sound feedback.
- **Data that survives everything** — every tap is written to Room; active counters, sessions and daily totals survive rotation, backgrounding and process death.
- **Six built-in Dhikr** — Salawat, Subhan Allah, Alhamdulillah, Allahu Akbar, Astaghfirullah and La ilaha illa Allah, with Persian/English names and descriptions.
- **Custom Dhikr** — create, edit, archive and give each Dhikr its own Arabic text, bilingual names, descriptions and target.
- **Real statistics** — today, lifetime, 7/30-day totals, current and longest streak, best day, active days, per-Dhikr breakdown, 12-week activity calendar and personal records. Calculated only from Room data.
- **Sessions & history** — finish a session to archive its count, target, completion state, start/end time and duration; filter, sort, inspect and delete records.
- **Daily goals & reminders** — an overall goal plus per-Dhikr goals, a streak summary, and a single optional quiet daily reminder.
- **Bilingual by design** — complete Persian and English resources, RTL/LTR layouts, Persian digits and Jalali dates in Persian, Gregorian dates in English.
- **Lucky Glass / Aurora Violet-Cyan** — the default theme with frosted glass cards, deep navy aurora dark palette, independent airy light palette, violet–cyan accents, a glass-framed launch intro, floating 4-item glass navigation, gradient primary CTA with sheen and subtle motion. Classic emerald and premium Royal Gold remain available in Settings.
- **Home-screen widget** — Glance widget with Dhikr, current count, target, today's total, progress and a real `+1` action.
- **ARION-connected** — official ARION SDK adds automatic daily app-open/session logs, screen and feature-usage events, schema-validated counter-session records, "Powered by ARION" branding on the intro/Settings/About, and optional Login with ARION (OAuth 2.0 + PKCE S256) with loaded avatar, ARION panel link and sign-out. ARION is displayed with its expansion: **ARION (Amiraligrr Resource & Intelligence Operations Network)**. Guest onboarding is always available and still logged.
- **Private by default** — counting data remains local; no unnecessary permissions. Manual JSON backup and CSV history export via Android's document picker. ARION analytics never receives backup files, payment details or ARION passwords.
- **Freemium architecture** — one app per store; Premium is an in-app purchase inside the installed app, never a second APK. A real `Royal Gold` premium theme is gated by verified entitlement, and a voluntary rewarded video can grant a 24-hour theme preview.
- **Respectful monetization** — a standard Tapsell banner lives only away from the counting surface; optional rewarded videos never gate essential features and never unlock Premium.

<br />

## Screenshots

Both light/dark and Persian/English layouts are part of the product. Captured on the Android 36 emulator.

| Counter · dark · Persian | Digital Tasbih · light · English | Statistics · dark · Persian |
|---|---|---|
| ![Counter](docs/screenshots/counter-dark-fa.webp) | ![Tasbih](docs/screenshots/tasbih-light-en.webp) | ![Statistics](docs/screenshots/stats-dark-fa.webp) |

| Dhikr library · light · English | Settings · light · English | History · dark · Persian |
|---|---|---|
| ![Library](docs/screenshots/library-light-en.webp) | ![Settings](docs/screenshots/settings-light-en.webp) | ![History](docs/screenshots/history-dark-fa.webp) |

| Premium · light · Persian | Onboarding · light · English |
|---|---|
| ![Premium](docs/screenshots/premium-light-fa.webp) | ![Onboarding](docs/screenshots/onboarding-light-en.webp) |

Raw **1080×1920 (9:16)** store-ready screenshots are kept in [`screenshots/9x16/light`](screenshots/9x16/light) and [`screenshots/9x16/dark`](screenshots/9x16/dark).

## Technology

| Area | Choice |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3 |
| Architecture | Presentation → ViewModel → Repository → Room/DataStore, with domain models and pure calculators |
| Persistence | Room 2.7, DataStore Preferences |
| Navigation | Navigation Compose |
| Async | Coroutines, StateFlow, Flow |
| Widget | Jetpack Glance |
| Reminders | WorkManager |
| Build | Gradle Kotlin DSL, version catalog, two store flavors |
| Min / target SDK | 26 / 36 (compile 36) |
| Fonts | Bundled Vazirmatn (incl. ExtraBold), Inter and Amiri (SIL OFL 1.1) |
| Analytics & identity | ARION Android SDK 1.0.0 (analytics, records, remote config, branding, error reports, Login with ARION) |

### Dependency injection

A small manual `AppContainer` is used instead of a DI framework. It keeps the graph explicit and the app light. Every ViewModel receives only the container dependencies it needs through a factory.

## Project structure

```
app/src/main/java/ir/amiraligrr/salavatcounter/
├── core/              settings models, Jalali/date + digit utilities, locale controller
├── data/
│   ├── local/         Room database, DAOs, entities, default Dhikr seed
│   ├── preferences/   DataStore-backed user settings and premium entitlement
│   ├── repository/    counters, Dhikr, statistics, goals, backup, premium
│   ├── arion/         ARION telemetry wrapper and Login with ARION account repository
│   ├── billing/       store-provider boundaries (Myket / Cafe Bazaar)
│   └── ads/           Tapsell banner/rewarded providers and Premium gating policy
├── domain/
│   ├── model/         UI-independent models and pure statistics logic
│   └── billing/       billing contracts, purchase outcomes and verification types
├── notifications/     channels, counter notification, daily WorkManager reminder
├── widget/            Glance widget and its real increment action
└── ui/                Lucky Glass design system + glass components/CTA, ARION account
                       card & WebView OAuth browser, onboarding, counter, library,
                       statistics, history, goals, settings, premium, about, legal, navigation
```

More detail: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Build

### Requirements

- JDK 17
- Android SDK with API 36 platform + build tools
- Internet access for the first Gradle dependency resolution

### Debug builds

```bash
./gradlew :app:assembleMyketDebug
./gradlew :app:assembleBazaarDebug
```

APK output:

```
app/build/outputs/apk/<flavor>/debug/app-<flavor>-debug.apk
```

### Release builds

Create a `keystore.properties` file in the repository root (it is git-ignored) and point it to a private signing key:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Then:

```bash
./gradlew :app:assembleMyketRelease
./gradlew :app:assembleBazaarRelease
```

A copy of the expected shape is in [`keystore.properties.example`](keystore.properties.example). Never commit signing keys or store secrets.

### Store billing configuration

The app compiles and runs with billing disabled. Purchase UI remains honest: no price is invented, no transaction is faked and Premium is never unlocked locally.

When store credentials are available, provide them through Gradle properties (not source control):

```properties
# Public store/ad identifiers are already provided for the Myket build.
SALAVAT_MYKET_PRODUCT_ID=permium
SALAVAT_MYKET_PUBLIC_KEY=...
SALAVAT_BAZAAR_PRODUCT_ID=
SALAVAT_BAZAAR_PUBLIC_KEY=
TAPSELL_APP_KEY=...
TAPSELL_BANNER_ZONE_ID=...
TAPSELL_REWARDED_ZONE_ID=...
# ARION public Android client key + API base (safe to embed; never an owner secret)
ARION_API_KEY=arion_pk_...
ARION_BASE_URL=https://arion.amiraligrr.ir/api/v1
```

The values become `BuildConfig` fields per flavor. `STORE` is set to `myket` or `bazaar` by the product flavor. Myket in-app billing is integrated for the three-month product `permium`; the price is always read from Myket. Bazaar remains an explicit integration boundary until its product key is supplied. See [`docs/STORE_INTEGRATION.md`](docs/STORE_INTEGRATION.md).

## Testing

```bash
./gradlew :app:testMyketDebugUnitTest
./gradlew :app:assembleMyketDebug :app:assembleBazaarDebug
```

Latest executed result: **43 tests, 0 failures, 0 skipped**. Both debug variants and the signed Myket release have been built.

Coverage includes counter semantics, undo/reset/target crosses, rapid concurrent increments, Room CRUD, file persistence, database reopen, goal persistence, daily/weekly/streak calculations, Jalali conversion, Persian/Arabic digit parsing, localization/RTL resources, Persian-first/ Lucky Glass defaults, ARION attribution wording, premium purchase outcomes, verification-before-entitlement and ad suppression for Premium.

See [`docs/TESTING.md`](docs/TESTING.md) for the exact tested surface and the remaining device QA checklist.

## Privacy

No account is required. Counting data stays in the local Room database. The app only accesses exported files through Android's Storage Access Framework when the user explicitly chooses export or restore.

ARION integration logs daily app opens, sessions, screen views, feature-usage events and validated counter-session/purchase summaries to `arion.amiraligrr.ir`. Events carry an anonymous installation ID, app/device metadata and app state (language, theme, premium, guest/arion mode); backups, export files, payment details, purchase tokens and ARION passwords are never sent. Signing in with ARION is optional and uses OAuth 2.0 Authorization Code + PKCE S256; guest mode remains fully usable and is logged with `account_mode = guest`.

Advertising is handled through Tapsell: a banner appears only away from the counter and only while Premium is inactive; optional rewarded videos grant a temporary Royal Gold preview, never Premium. Premium suppresses all ad calls immediately. Store billing, when enabled, is processed by Myket or Cafe Bazaar, and only the verified product/entitlement state is retained.

Full policy: [`docs/PRIVACY.md`](docs/PRIVACY.md); ARION details: [`docs/ARION_INTEGRATION.md`](docs/ARION_INTEGRATION.md).

Full policy draft: [`docs/PRIVACY.md`](docs/PRIVACY.md).

## Branding and icon

The original supplied artwork is preserved as [`Icon.png`](Icon.png). Launcher and in-app assets are derived from it at build time for each density, including adaptive-icon foreground/background layers. The emerald `#075B3D`, deep emerald `#043B2A`, gold `#D9AC52` and ivory `#F5F0E5` palette follows the artwork.

Attribution in the app follows the ARION branding contract: exact **Powered by ARION** plus **ARION (Amiraligrr Resource & Intelligence Operations Network)**, with no extra founder/made-by lines in the connected UI.

## Current integration status

| Item | Status |
|---|---|
| Offline counting, library, stats, history, goals, themes, languages | Implemented and exercised |
| Lucky Glass / Aurora Violet-Cyan theme | Default in dark/light with glass surfaces, aurora backdrop, 4-item floating glass nav, Inter/Vazirmatn ExtraBold, intro and motion; Classic and Royal Gold remain selectable |
| ARION connection | Connected with SDK 1.0.0; analytics, records, remote config, branding and error reports verified; events/records logged; `Powered by ARION` on intro, Settings and About |
| Login with ARION | OAuth 2.0 + PKCE S256 via in-app WebView browser with redirect forwarding; onboarding login/guest, Settings account card with loaded avatar, refresh and logout; live login succeeded on Genymotion |
| Glance widget + increment action | Implemented |
| Local notifications + WorkManager reminder scheduling | Implemented |
| Premium entitlement → verified purchases only | Implemented at repository layer; Myket purchase verification, 90-day expiry and restore/repurchase logic are attached |
| Myket billing | Implemented with the supplied app key/product; 90-day access + repurchase after expiry; live purchase still needs a real Myket device test |
| Cafe Bazaar (Poolakey) billing | Provider boundary ready; awaiting official SDK/product registration |
| Tapsell banner/rewarded | SDK integrated with the supplied app key and zone IDs; standard banner on Statistics; optional rewarded Royal Gold preview. A live rewarded ad was opened in emulator QA; banner fill/completion still need physical-device QA. |
| Signed Myket release | Built and signed locally with a dedicated release key; key is outside the repository |
| Bazaar release APK | Builds and signs with the app release key; Bazaar billing product/SDK is still pending |

This repository does **not** fabricate a successful purchase, a price, an advertisement or store credentials. Those integrations are deliberately isolated so they can be completed without touching the app's data or UI layers.

## Credits

- Fonts: [Vazirmatn](https://github.com/rastikerdar/vazirmatn), [Inter](https://rsms.me/inter/) and [Amiri](https://github.com/aliftype/amiri), SIL Open Font License 1.1. Full texts are bundled under `app/src/main/assets/licenses/`.
- ARION Android SDK 1.0.0: public client key only; integrated under [`docs/ARION_INTEGRATION.md`](docs/ARION_INTEGRATION.md).
- AndroidX / Jetpack libraries: Apache License 2.0.
- Application code and branding: © 2026 Amiraligrr. Third-party components retain their respective licences.
