# Testing and QA

## Automated test suite

Command:

```bash
./gradlew :app:testMyketDebugUnitTest
```

Latest executed result — **2026-12-11**:

| Suite | Tests | Result |
|---|---:|---|
| `CounterRepositoryTest` | 7 | Passed |
| `DatabaseCrudTest` | 3 | Passed |
| `StatisticsSnapshotTest` | 6 | Passed |
| `DateTimeUtilsTest` | 5 | Passed |
| `LocalizationTest` | 5 | Passed |
| `PremiumRepositoryTest` | 12 | Passed |
| `AdManagerTest` | 3 | Passed |
| **Total** | **41** | **41 passed · 0 failures · 0 skipped** |

Build verification:

```bash
./gradlew :app:assembleMyketDebug :app:assembleBazaarDebug
./gradlew :app:assembleMyketRelease :app:assembleBazaarRelease
```

All variants built successfully on 2026-12-11 with Android SDK 36 / AGP 8.13 / JDK 17. The Myket release was signed with a dedicated release keystore kept outside the repository, verified with apksigner and installed on Genymotion. The Bazaar release also builds and is signed with the same app release key, but its store billing product is not configured yet.

## What the automated tests actually cover

### Counter domain and Room persistence

- Increment updates the active counter and today's daily bucket atomically.
- Target completion is reported exactly on the crossing increment, not every increment.
- Undo decrements the correct day bucket and stops at zero.
- Undo after two different days decrements only the most recent increment day.
- Finish/reset archives a completed session snapshot and preserves daily totals.
- Resetting an empty counter does not create a phantom session.
- 50 concurrent increments are all persisted (no lost rapid taps).
- Counter and daily totals survive closing and reopening a file-backed Room database.

### Database

- Dhikr insert, update, query and soft archive.
- Session insert, query, delete.
- Overall and per-Dhikr goals: seed, update, disable and persistence.

### Statistics and dates

- Lifetime / today totals and active days.
- Current streak continuing from yesterday.
- Longest streak with gaps.
- Best day.
- Last-7 / last-30 period totals.
- Daily range zero-filling.
- Calendar range week boundaries.
- Gregorian → Jalali conversions including 1402/1403/Nowruz edge cases.
- Persian and Arabic-Indic digit parsing and grouping separators.
- Persian digit presentation.

### Localization

- English and Persian resource values resolve.
- Persian is RTL; English is LTR.
- A set of critical strings across counter, statistics, history, goals, settings, premium, onboarding, privacy, notifications and widget differ in Persian.
- Persian numbers and Jalali date strings render with Persian digits.

> The full resource parity was also inspected with a resource-key comparison during development. The automated test uses a curated critical-string set to avoid falsely failing intentionally identical items such as the developer name and untranslated URL.

### Monetization safety

- Valid purchase → verify → acknowledge → entitlement saved.
- Cancelled purchase never verifies or unlocks.
- Pending purchase stays locked.
- Invalid verification does not unlock and does not acknowledge.
- Acknowledgement failure does not unlock.
- Restore verifies before activation.
- No purchase reported cleanly.
- Offline restore does not revoke an already verified entitlement.
- Unconfigured billing never issues a purchase call.
- Already-owned flow validates through `queryPurchases()`.
- Failed purchase surfaces an error without local unlocking.
- Premium suppresses banners and rewarded ads immediately.
- Unconfigured ad placeholders never show an ad or invoke a reward.
- Premium users cannot receive a rewarded-ad prompt.

## Manual/device checks performed

On the Android 36 emulator (`Medium_Phone`, 1080×1920) the following were exercised:

- First-launch onboarding and skip to counter.
- Counter tap increments, animated progress ring, undo, target dialog, reset confirmation and archived reset.
- Digital Tasbih mode with bead progression and mode switching.
- Dhikr library rendering, selection state, search field and custom Dhikr editor opening.
- Statistics dashboard with today/goal/streak/records, real data from Room, and live update after counts.
- Settings screen; light theme, dark theme, and app language switching between English and Persian with Activity recreation (no relaunch loop).
- Persian RTL layouts across counter, statistics, history, settings, dialogs and bottom navigation.
- Premium screen and Free vs Premium comparison rendering; Myket three-month product is configured and price is store-driven.
- Finish/reset archives a session; history shows the session and date grouping.
- Persian Jalali date, Persian digits and multi-digit counter rendering (dedicated glyph layout for large numerals).
- The counter notification permission path, Tapsell banner slot, rewarded theme-preview and Myket 90-day entitlement/renewal logic are implemented; runtime ad-fill/permission/live-purchase QA remains in the checklist below.
- Tapsell SDK initialized on the emulator and a live rewarded ad activity opened using the supplied app key/zone IDs. Completion/reward and banner fill were not claimed as passed.
- Myket SDK, public key and product `permium` are configured; the R8-signed Myket APK installs and launches on Genymotion. A real Myket payment was not executed because the Genymotion image has no Myket store account/app.

These are smoke checks, not a substitute for the release checklist below.

## Remaining device QA before store release

- [ ] Persian RTL end-to-end pass (all screens, dialogs, onboarding, editor, bottom nav, system back).
- [ ] Dark theme end-to-end pass and system-theme switching.
- [ ] App-specific language persistence after process death and system-language reset.
- [ ] Font scaling 1.3×/2.0× and display size changes (no clipped critical actions).
- [ ] Fresh install on API 26, 30, 33 and 36.
- [ ] Process death during rapid counting and session recovery.
- [ ] Widget add/resize/tap +1, dark-mode launcher and update after app changes.
- [ ] Notification permission grant/deny on API 33+, counter notification and daily reminder.
- [ ] WorkManager reminder after reboot and at a selected time (allow OS scheduling tolerance).
- [ ] JSON backup → clear data → restore round-trip; CSV export opening in a spreadsheet.
- [ ] Real Myket test purchase (success/cancel/restore/repurchase after 90 days) on a device with the Myket store installed.
- [ ] Cafe Bazaar billing implementation and test purchase.
- [ ] Tapsell banner load/failure and rewarded completion/failure with the live app key and zone IDs on a physical device.
- [x] Release R8 build compiles and launches on the emulator.
- [ ] Release R8 build on a physical device.
- [ ] Signed release APK/AAB installation and store upload.

## Database migrations

The application is at schema version 1 and has not shipped a prior schema, so `AppDatabase.ALL_MIGRATIONS` is empty and there is no migration to execute yet. Destructive fallback is deliberately not enabled; the next schema change must add:

1. a `Migration(1, 2)` with explicit SQL,
2. the new exported schema JSON in `app/schemas`,
3. a Room migration test before publishing.
