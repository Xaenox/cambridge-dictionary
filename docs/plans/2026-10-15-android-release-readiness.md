# Android 1.4.1 release readiness

Date: 2026-10-15. Scope: Android only; iOS is not part of this release. Home/Search V2 ships to every user, as confirmed by the product owner. This checklist records implementation and outstanding verification separately; unchecked items are not evidence of a defect or a successful test.

## Changes prepared

1. **Favorites compatibility.** Default values cover optional fields absent from older saved favorites. Decode each record independently so one corrupt record does not hide valid words. Report decode failures through `ErrorHandler` without the saved word, raw JSON, or the original payload-bearing exception. Lookup, duplicate detection, and removal ignore letter case.
2. **Startup update check.** Wait for the initial Remote Config fetch for at most five seconds before evaluating update requirements. Keep the one-second minimum splash duration concurrent with that wait. On timeout or failure, use activated/cached configuration or defaults. A fresh offline install cannot know an unfetched server requirement.
3. **Late mandatory updates.** If a later successful fetch requires an update, replace the entire root content with the update screen. Mandatory updates cannot be dismissed; optional updates remain dismissible.
4. **Authentication failures.** Propagate failed sign-in and registration `Result` values before running successful-auth handling. `AuthError` extends `Exception`, allowing existing component catches and `ErrorHandler` flows to handle it. `AuthComponent` also unwraps failed Google UI provider results: generic errors reach `ErrorHandler`, recognized fallback errors keep their fallback flow, and cancellation remains silent.
5. **V2 rollout.** Keep Home/Search V2 enabled for everyone. Remove the unused Home/Search Remote Config switch and its platform defaults. Retain `home_ui_variant = "v2"` for comparisons with older versions; `"v1"` is historical, not an active A/B control group.
6. **Onboarding layout.** Separate the step content from fixed bottom controls, respect navigation-bar and keyboard insets, and allow Try Search content to scroll. Welcome content remains reachable by scrolling rather than sitting behind the CTA.

## Automated verification

The Android verification passed with these counts (composeApp rerun after the final onboarding layout change):

| Module | Debug unit tests | Release unit tests | Reports |
|---|---|---|---|
| `composeApp` | 22 passed | 22 passed | `composeApp/build/test-results/testDebugUnitTest/` and `testReleaseUnitTest/` |
| `uiLib` | 14 passed | 14 passed | `uiLib/build/test-results/testDebugUnitTest/` and `testReleaseUnitTest/` |

`feedback:allTests` reported `NO-SOURCE`; the three fake-sender feedback component tests are included in the 22 `composeApp` tests, not an additional feedback-module suite. Both `composeApp:assembleDebug` and `composeApp:assembleRelease` passed; the release APK is unsigned. After the onboarding layout change, debug and release builds and both composeApp test variants passed again. The debug APK and a release copy signed only for testing were installed in redroid.

Behavior verified by the focused test suites:

- [x] Legacy favorite records decode when newer optional fields are absent.
- [x] A corrupt favorite does not prevent valid favorites from loading; the reporting code excludes saved payload content (reviewed separately).
- [x] Mixed-case favorites can be found, replaced, and removed without duplicates.
- [x] Initial Remote Config completion, failure, and timeout produce a bounded startup wait; a late result still reaches the update check.
- [x] Mandatory update state cannot be dismissed; optional update state can be dismissed.
- [x] Failed authentication results propagate without successful-auth side effects.
- [x] Android debug/release unit tests passed with the counts and report paths above, including the final composeApp rerun.
- [x] `composeApp:assembleDebug` passed, including a repeat after the onboarding layout change.
- [x] Google provider failure reaches the error flow, cancellation remains silent, and success completes navigation.
- [x] Feedback loading, failure/retry, and success were exercised by three fake-sender component tests without sending real email.
- [x] `git diff --check` passed for the final changes.

See [checks and builds](../agents/checks.md) for repository commands. Passing unit tests or a debug build does not complete the device and release-install checks below.

## Android device acceptance

Use a test account and controlled configuration; do not change production Remote Config solely to exercise these cases.

Confirmed partial device evidence: the updated debug build was installed in **redroid running Android 15**. Before the onboarding layout fix, screenshots showed Back/Skip underneath the navigation bar and content cards behind the CTA. After the fix, controls are above the navigation bar and all welcome text is accessible by scrolling. This confirms the observed welcome-screen regression is fixed. The final evidence section below records the subsequent Try Search, favorites, release smoke, feedback and large-font checks; real authentication, physical haptics and production-signed upgrade installation remain pending.

- [x] **Welcome layout on Android 15 redroid:** navigation controls clear the navigation bar; scrolling exposes all welcome text without hiding it behind the CTA.
- [ ] **Remaining onboarding layouts:** check Try Search scrolling with the keyboard open and closed, every onboarding step, and large system font.
- [ ] **Upgrade favorites:** install the previous published Android version, save several words, then update without clearing data. The list remains populated; saved articles open and survive restart. Include a mixed-case saved key in a controlled legacy fixture.
- [x] **Favorites interactions:** added and opened a test word, retained it after a short swipe, deleted it after a full swipe, and confirmed deletion after restart.
- [ ] **Startup update check:** exercise immediate, slow, failed, and absent network responses. Loading ends after the bounded wait; activated mandatory requirements still block when offline. A mandatory result arriving after five seconds blocks the active screen, including onboarding or auth. Back/dismiss must not reveal app content. The update button opens the store.
- [ ] **Google authentication:** success, picker cancellation, retry after cancellation, and network error. The loader stops in each case; errors/cancellation must not advance navigation or emit a success event.
- [ ] **Email authentication:** successful login/registration, invalid password, and offline submission. Error handling preserves the form and ends loading; a retry can succeed. Check sign-out and subsequent sign-in.
- [ ] **Home/Search V2:** fresh install and existing user both see V2; search, clipboard paste, recent searches, and empty-history suggestions work. Confirm the analytics user property is `v2`.
- [ ] **Article and Quire:** open several example sections, expand/collapse independently, read long definitions, play audio, and tap quickly. Check clipping and reachable controls with a large system font; check haptics and cancelled presses/scroll gestures.
- [x] **Feedback:** loading, failure, retry, and success passed fake-sender component tests. Empty/filled form, keyboard and Back were checked on the device; no real email was sent.
- [ ] **End-to-end:** clean install → onboarding/Try Search → Home/Search → article → audio → favorite → restart; repeat the critical path as an existing user.

## Release gate still open

- [ ] Build the signed Android release artifact with the release configuration and verify its version name/code and signing identity.
- [ ] Install that release artifact over the published version using compatible signing; confirm favorites and settings survive.
- [ ] Complete a clean install of the release artifact and the critical end-to-end journey.
- [ ] Record remaining device failures and fix/retest them before marking the Android release ready.

Signed release generation, upgrade installation, and device acceptance remain unresolved until actual evidence is recorded. No iOS build, iOS acceptance, publication, or store upload is included in this work.

## Final verification evidence — 2026-10-15

- After the onboarding layout fix, `:composeApp:testDebugUnitTest :composeApp:testReleaseUnitTest :composeApp:assembleRelease` passed. composeApp has 22 tests per Android variant (44 executions), including the three feedback tests with a fake sender. The prior complete `:uiLib:allTests :feedback:allTests` run passed; uiLib has 14 tests per Android variant, feedback has no tests of its own. Logs: `/tmp/android-release-final-checks.log`, `/tmp/android-release-layout-checks.log`.
- Android 15 redroid (`127.0.0.1:5599`, 720×1280) was reached through the mobile MCP. Its host can read this repository through the host checkout; `/workspaces/cambridge-dictionary` is the container-only path. The local ADB server had no attached devices.
- Installed the rebuilt debug APK without clearing data. Completed Welcome → Try Search (typed `hello`, obtained result, closed keyboard) → Permissions → Final → Home V2. Bottom controls now stay above the Android navigation bar; welcome content is fully reachable by scrolling. This was an existing installation with onboarding incomplete, not a verified clean install of the published release.
- Added `serendipity` to favorites. Installed a copy of the release APK signed with the standard debug key over that debug installation. Favorite and completed onboarding persisted; the saved article opened. A short 60px swipe retained the test word, a full 600px swipe removed it, and deletion persisted after restart. The release smoke APK is for local testing only; this does not verify upgrade from the published version or production signing.
- Release Settings → Sign in → Google showed `serverClientId should not be empty`. Loading ended and navigation stayed on authentication. The build lacks `GOOGLE_AUTH_SERVER_ID`; real Google success/cancel/retry remains blocked on the configured OAuth build parameters and a suitable Google-enabled device/account. Failure, cancellation and retry transitions are covered by component tests, not claimed as real-provider success.
- Release Help center: empty Send is disabled; typing a test message enables it; keyboard dismissal and Back work. No email was sent. Sending/error/retry/success behavior passed the fake-sender tests; a real email-app handoff was not exercised.
- Set Android's font-size control from its original value `1` to maximum `6`. Home V2, Settings and the `hello` article remained readable; long text wrapped, the example/source were reachable by scrolling, and the favorite action stayed visible. Restored the original value `1`. This is a focused large-font check, not a full accessibility matrix.
- Article data returned zero examples for `serendipity` and one for `hello`; multiple-example expansion and audible pronunciation were not verified in this pass. Physical haptic acceptance on OPPO remains pending.

Remaining release gates: provide configured OAuth build parameters for real sign-in testing; verify production signing/version against the store and upgrade from the published APK; perform clean release installation and remaining audio/multiple-example/haptic acceptance. No store upload, publication, production Remote Config change, or iOS build was performed.

## Developer settings visibility — 2026-10-15

- Android `PlatformAppInfoProvider.isDebugBuild` reads the app module's `BuildConfig.DEBUG`. Shared code defaults developer tools off unless a platform explicitly enables them.
- `SettingsComponent` owns catalog visibility and refuses catalog-open actions when developer tools are disabled. Release UI renders neither the Developer section nor the catalog overlay.
- `:composeApp:assembleDebug :composeApp:assembleRelease :composeApp:testDebugUnitTest :composeApp:testReleaseUnitTest` passed (22 tests per variant). Log: `/tmp/android-developer-section-checks.log`.
- Rebuilt release APK reports `BuildConfig.DEBUG=false`, version 1.4.1/build 13. Installed its test-signed copy on Android 15 redroid and inspected the entire Settings page: Account, Settings, About and Sign in remain; Developer/Quire Catalog are absent.
- User requested a clean reinstall on OPPO A55 (physical device). OPPO is visible through mobile-mac, but that host cannot read the container/Linux-host APK path. Local ADB has no devices and Mac's ADB server port is not exposed. Transfer/ADB connection details are pending; the OPPO installation has not been removed, so it is not left without a reinstallable APK.
