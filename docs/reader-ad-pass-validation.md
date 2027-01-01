# Reader and ad-free pass fixes

## Changed behavior
- Reader requests cancel their OkHttp calls and reject stale results. Errors clear the old chapter and offer Try Again.
- Cache filenames use novel/chapter IDs. Temporary files are promoted only after successful writes; existing Room-recorded legacy paths remain readable.
- Current chapter and scroll position survive Activity recreation.
- Closing the pass dialog cancels pending rewarded loads. Stale callbacks cannot show an ad. Started ads still deliver an earned reward.
- All full-screen ad formats share one ownership gate.
- Banner/native placement IDs survive pass activation, so visible placements can load again on expiry or Activity resume.
- Settings opens the same pass dialog to show saved credits and remaining time. Duplicate dialogs are suppressed.
- Existing AdMob IDs, Firebase switch, credit preferences, and Room schema version are preserved.

## Verification
Regression test sources: ChapterFileStoreTest (complete, truncated, empty, cancelled and failed writes; ID isolation; legacy paths), FullScreenAdGateTest (exclusive ownership and release).
The repository currently contains app/ only: no root settings/build file, Gradle wrapper or version catalog. JVM tests and debug/release builds must be run after those project files are supplied. XML parsing passed for all three changed XML files, including duplicate-ID/string checks and reader/settings binding-ID checks. Source integration was reviewed. JVM tests, Android builds and device/ad-SDK flows were not executed.

## Device acceptance checks
1. On slow internet, rapidly switch Next/Previous; the last selected chapter must be the displayed text.
2. Rotate after navigating to another chapter; chapter and scroll should be retained.
3. Interrupt a download or exhaust storage: show retry, retain complete downloads, never expose a .part file.
4. Open an existing downloaded chapter offline after upgrading; its recorded path must still work.
5. Watch Ad, then close the dialog while loading: the eventual load callback must not show an ad. Reopen and try again.
6. Background the app while a credit ad is loading: cancel that pending attempt. A reward earned from an already shown ad must still be saved exactly once.
7. Earn five credits, activate, verify existing ads disappear, reopen Settings to inspect remaining time.
8. In a test build shorten the pass duration, keep the reader open through expiry, and verify banner/native placement requests resume. Restore 24 hours before release.
9. Navigate while a fullscreen ad is already showing: another fullscreen format must not acquire its slot.
10. Repeat offline-to-online recovery tests from the preceding configuration commit.

## Still requires backend/product setup
Credits and expiry still use the existing local SharedPreferences and wall clock. This change does not provide secure time or server-side reward verification.
A deployed backend plus a stable user identity is needed for AdMob SSV verification, transaction deduplication, atomic credit redemption and server-authoritative expiry.
Premium entitlement is not currently implemented in this repository. Connect a verified entitlement source to AdEligibility before selling Premium. Do not treat a local toggle as a paid entitlement.
