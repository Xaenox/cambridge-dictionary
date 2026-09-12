---
name: rules-kmp-compose
description: Kotlin Multiplatform + Compose Multiplatform conventions — commonMain purity (no android./platform. imports), expect/actual discipline, DataStore for persistence (no relational store), Koin/Ktor multiplatform wiring, Decompose in KMP, iOS deployment target 16.0. EXTENDS rules-android-kotlin — invoke /rules-android-kotlin as well (all its rules and mobile performance apply). Invoke ALWAYS at implementation start when the project is a KMP / Compose-Multiplatform project (commonMain / androidMain / iosMain). Triggers on writing or editing commonMain/androidMain/iosMain code, expect/actual declarations. Does NOT trigger for Android-only or non-Kotlin projects.
metadata:
  origin: Xaenox/Agent-template
  upstream: https://github.com/Xaenox/Agent-template/tree/main/skills/rules-kmp-compose
  local_changes: adjusted for cambridge-dictionary — `install.sh --force` would overwrite these edits
---

> **Extends [rules-android-kotlin].** All Android/Kotlin rules and mobile performance rules apply on top of these. For a KMP project, invoke `/rules-android-kotlin` as well — it is the base, this skill is the multiplatform delta.

# Stack: KMP / Compose Multiplatform

Extends the `rules-android-kotlin` skill. All its rules apply unless explicitly overridden here — invoke `/rules-android-kotlin` as well for a KMP project.

## Targets

- Android
- iOS

## Tools

| Purpose        | Tool                                      |
|----------------|-------------------------------------------|
| Language       | Kotlin Multiplatform                      |
| UI             | Compose Multiplatform                     |
| Architecture   | Clean Architecture + Decompose            |
| DI             | Koin (koin-compose-multiplatform)         |
| Network        | Ktor Client (OkHttp on Android, Darwin on iOS) |
| Linter         | none — `scripts/*.sh` + `.githooks/pre-commit` |
| Formatter      | none                                      |
| Test runner    | kotlin.test + JUnit5 (Android)            |
| Mocking        | MockK (commonTest)                        |
| UI tests       | Compose Testing API                       |
| Flow testing   | Turbine                                   |
| Local DB       | DataStore (no relational store)           |
| Build tool     | Gradle (Kotlin DSL)                       |

## Module Structure

```
composeApp/                       # the app: shared code AND the Android entry point
  src/
    commonMain/
      kotlin/
        <feature>/                # flat feature packages: home, search, worddetails,
                                  # favorites, onboarding, settings, auth, catalog
          *Component.kt           # Decompose component — state and logic
          *Content.kt             # Compose UI driven by the component
        analytics/                # AnalyticsFacade, trackers, README.md + SPECS.md
        error/domain/             # ErrorHandler
        utils/                    # AppKoinModule, PlatformKoinModule, helpers
        App.kt                    # QuireTheme + root component
    androidMain/
      kotlin/
        MainActivity.kt           # Android entry point, lives in this module
        # actual implementations (OkHttp engine, DataStore, Firebase)
    iosMain/
      kotlin/
        # actual implementations (Darwin engine, NSUserDefaults, Firebase)

uiLib/                            # Quire design system — see the rules-quire-ui skill
  src/commonMain/kotlin/dev/xaenox/uilib/
    theme/                        # QuireTheme + tokens
    components/                   # Q* components

feedback/                         # in-app feedback, delivered by email
  src/{commonMain,androidMain,iosMain}/kotlin/feedback/

iosApp/                           # Xcode project — iOS entry point only
  iosApp/
    iOSApp.swift                  # Swift Bridge + SPM, no CocoaPods
```

## expect / actual Rules

- Use `expect/actual` only for platform-specific APIs with no common abstraction (e.g. file system, permissions, native HTTP engine)
- Platform services are injected into `commonMain` via Koin — never referenced directly in business logic
- Define the interface in `commonMain`; provide platform implementations in `androidMain` / `iosMain`; wire in platform Koin modules

```kotlin
// commonMain
interface LocalStorage {
    suspend fun getString(key: String): String?
    suspend fun putString(key: String, value: String)
}

// androidMain — registered in androidStorageModule
class DataStoreStorage(private val dataStore: DataStore<Preferences>) : LocalStorage { ... }

// iosMain — registered in iosStorageModule
class NSUserDefaultsStorage : LocalStorage { ... }
```

- Never use `actual` inside `domain` — domain stays pure Kotlin

## Local Storage

- Use **DataStore** (via `expect/actual`) for key-value settings and cached payloads — this project has no relational store
- Do not add SQLDelight or Room without an ADR: the app stores small documents, not tables

## File and Module Naming

Same as `rules-android-kotlin` with additions:

- `expect` declarations: `PlatformName.kt` in `commonMain` (e.g. `PlatformContext.kt`)
- `actual` implementations: same filename in `androidMain` / `iosMain`
- Platform Koin modules: `androidPlatformModule`, `iosPlatformModule`

## Testing

### Common Tests (`commonTest`)

- Use `kotlin.test` annotations (`@Test`, `@BeforeTest`) — compatible across all targets
- MockK supports `commonTest` for pure Kotlin classes
- Turbine works in `commonTest` for Flow assertions
- Run: `./gradlew allTests`

### Android Tests (`androidUnitTest`)

- Same as `rules-android-kotlin` — JUnit5, MockK, Turbine
- Run: `./gradlew composeApp:testDebugUnitTest`

### iOS Tests

- Run via Gradle: `./gradlew iosSimulatorArm64Test`
- Or via Xcode for UI tests

### What to Test Where

| Test type                  | Source set         |
|----------------------------|--------------------|
| Use cases, domain logic    | `commonTest`       |
| Repository implementations | `commonTest`       |
| Decompose components       | `commonTest`       |
| Android platform impls     | `androidUnitTest`  |
| Compose UI                 | `androidTest`      |

## Stack-Specific Rules

### Shared Module Discipline

- `commonMain` has zero Android or iOS imports — if an import has `android.` or `platform.` it does not belong in `commonMain`
- All platform dependencies enter `commonMain` through interfaces injected via Koin
- Compose Multiplatform UI lives in `commonMain` — avoid platform-specific `@Composable` functions unless unavoidable

### Decompose in KMP

- Decompose is fully KMP-compatible — component logic lives in `commonMain`
- Use `DefaultComponentContext` on each platform to bootstrap the root component:
  - Android: `defaultComponentContext()` in `MainActivity`
  - iOS: `DefaultComponentContext(lifecycle)` in `iOSApp.swift` via `LifecycleRegistry`
- Never import Android lifecycle classes in `commonMain`

### Koin in KMP

- `commonMain`: define shared modules with all use cases, repositories, services
- `androidMain` / `iosMain`: define platform modules with `actual` implementations
- Bootstrap on Android: `startKoin { modules(sharedModules + androidPlatformModule) }`
- Bootstrap on iOS: `KoinApplication.start(configuration: .init { koin in koin.modules(sharedModules + iosPlatformModule) })`

### Ktor in KMP

- Configure the HTTP engine via platform module, not in `commonMain`:

```kotlin
// commonMain — engine-agnostic
val httpClient = HttpClient { install(ContentNegotiation) { json() } }

// androidMain
actual fun createHttpClient() = HttpClient(OkHttp) { ... }

// iosMain
actual fun createHttpClient() = HttpClient(Darwin) { ... }
```

### Compose Multiplatform

- Use only `androidx.compose.*` APIs available in `commonMain` (check CMP compatibility table)
- Platform-specific UI (e.g. status bar colour, haptics) goes through an interface injected via Koin
- Resources (strings, images): use `compose-multiplatform-resources` (`Res.string.foo`) — never Android `R` class in shared code
- iOS deployment target: set `iosDeploymentTarget = "16.0"` in `build.gradle.kts` for all iOS targets
