---
name: rules-kmp-compose
description: Kotlin Multiplatform + Compose Multiplatform conventions — commonMain purity (no android./platform. imports), expect/actual discipline, SQLDelight for cross-platform persistence, Koin/Ktor multiplatform wiring, Decompose in KMP, iOS deployment target 16.0. EXTENDS rules-android-kotlin — invoke /rules-android-kotlin as well (all its rules and mobile performance apply). Invoke ALWAYS at implementation start when the project is a KMP / Compose-Multiplatform project (shared module / commonMain / iosMain). Triggers on writing or editing commonMain/androidMain/iosMain code, expect/actual declarations, or SQLDelight .sq files. Does NOT trigger for Android-only or non-Kotlin projects.
metadata:
  origin: Xaenox/Agent-template
  upstream: https://github.com/Xaenox/Agent-template/tree/main/skills/rules-kmp-compose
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
| Linter         | detekt + ktlint                           |
| Formatter      | ktlint                                    |
| Test runner    | kotlin.test + JUnit5 (Android)            |
| Mocking        | MockK (commonTest)                        |
| UI tests       | Compose Testing API                       |
| Flow testing   | Turbine                                   |
| Local DB       | SQLDelight                                |
| Build tool     | Gradle (Kotlin DSL)                       |

## Module Structure

```
shared/                           # KMP shared module — maximum code lives here
  src/
    commonMain/
      kotlin/
        core/
          network/                # Ktor client setup, expect/actual engine
          ui/                     # shared Compose components, theme, typography
          utils/                  # extensions, helpers
        feature/
          <feature-name>/
            domain/
              model/              # plain Kotlin models (no platform deps)
              repository/         # repository interfaces
              usecase/            # use cases
            data/
              repository/         # repository implementations
              remote/             # Ktor service, DTOs, mappers
              local/              # expect declarations for local storage
            presentation/
              component/          # Decompose components (interface + DefaultImpl)
              ui/                 # Compose screens and sub-components
    androidMain/
      kotlin/
        # actual implementations for Android (OkHttp engine, DataStore, etc.)
    iosMain/
      kotlin/
        # actual implementations for iOS (Darwin engine, NSUserDefaults, etc.)

androidApp/                       # Android entry point only
  src/main/
    MainActivity.kt               # sets up KoinApplication, calls shared root component
    AndroidApp.kt                 # Application class

iosApp/                           # Xcode project — iOS entry point only
  iosApp/
    iOSApp.swift                  # calls shared root component via ComposeUIViewController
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

- Use **SQLDelight** for cross-platform relational persistence — works on Android and iOS without `expect/actual`
- Use **DataStore** (via `expect/actual`) for simple key-value settings
- Do not use Room in `shared` modules — Room is Android-only and does not compile for iOS targets
- SQLDelight schema files live in `commonMain/sqldelight/`; generated code is available in all source sets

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
- Run: `./gradlew :shared:allTests`

### Android Tests (`androidUnitTest`)

- Same as `rules-android-kotlin` — JUnit5, MockK, Turbine
- Run: `./gradlew :shared:testDebugUnitTest`

### iOS Tests

- Run via Gradle: `./gradlew :shared:iosSimulatorArm64Test`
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
