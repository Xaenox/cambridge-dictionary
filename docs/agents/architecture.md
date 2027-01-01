# Architecture

## Modules

| Module | Holds |
|---|---|
| `composeApp` | The app: screens, navigation, repositories, analytics, auth, onboarding, the Quire catalog |
| `uiLib` | Quire design system — see the `rules-quire-ui` skill |
| `feedback` | In-app feedback, delivered by email; platform senders via `expect`/`actual` |

Each module splits into `commonMain` (shared) and `androidMain` / `iosMain` (platform). Common code declares an interface or `expect`; each platform supplies the `actual`, wired through that platform's `PlatformKoinModule`.

## Navigation and screens

Decompose drives navigation and component lifecycle. Every screen is a pair:

- `*Component.kt` — state and business logic, survives configuration change
- `*Content.kt` — the composable, driven by the component's state

The pair is the unit: a new screen adds both, and logic that creeps into `*Content.kt` belongs in the component.

## Dependency injection

Koin, assembled from modules and started with `startKoin { modules(...) }` in each platform's entry point:

- `composeApp/src/commonMain/kotlin/utils/AppKoinModule.kt` — core shared dependencies
- `composeApp/src/commonMain/kotlin/analytics/AnalyticsModule.kt` — analytics providers
- `feedback/src/commonMain/kotlin/feedback/di/FeedbackModule.kt`
- `composeApp/src/commonMain/kotlin/utils/PlatformKoinModule.kt` and its `.ios` / Android actuals

## Analytics

A facade fanning out to several providers:

- `AnalyticsTracker` — the interface each provider implements
- `AnalyticsFacade` — routes one event to every registered provider, buffering until they are ready
- Providers: Amplitude (both platforms), Firebase (Android)
- Device ID falls back in order: App Set ID → Advertising ID → Firebase Installation ID → UUID

Providers register with the facade during Koin startup. The event catalogue and its contract live beside the code, in `composeApp/src/commonMain/kotlin/analytics/README.md` and `SPECS.md`.

## Data

- Cambridge Dictionary API: `https://cambridge-dictionary-api-mauve.vercel.app/api/dictionary/en/{word}`
- Ktor client, with DNS-over-HTTPS resolution and retry with exponential backoff
- `DictionaryRepository` — repository pattern with caching
- Platform DataStore implementations for local storage. Favorites supply defaults for fields absent in older records; invalid records are skipped individually and reported through `ErrorHandler` without their stored JSON. Favorite lookup and removal are case-insensitive.
- Firebase Auth with Google and Apple Sign-In; user state in `AuthRepository`. Sign-in and registration `Result.failure` values propagate to the caller; `AuthError` extends `Exception` so existing error handlers can process them.
- Firebase Remote Config supplies update requirements and feature settings such as `ad_mob_enabled`. Splash waits up to five seconds for the initial fetch, then checks activated/cached values or defaults. A late mandatory-update result blocks the root content and cannot be dismissed.
- Android 1.4.1 ships Home/Search V2 to every user. `home_search_v2_enabled` is no longer read; `home_ui_variant` is always `v2`, with `v1` retained only for historical analytics comparisons.

## Errors

`ErrorHandler` (`composeApp/src/commonMain/kotlin/error/domain/`) is where a caught error goes. Every `catch` does something deliberate with what it caught — report it, map it to a UI state, retry — and reaches for `ErrorHandler` to do so.
