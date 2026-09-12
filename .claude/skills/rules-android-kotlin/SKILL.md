---
name: rules-android-kotlin
description: Android/Kotlin stack conventions — Compose + Clean Architecture + Decompose + Koin + Ktor, Gradle Kotlin DSL, minSdk 26, R8 full mode, no GlobalScope, multi-module feature structure, JUnit5/MockK/Turbine testing, StateFlow/SharedFlow, no !!, plus mobile performance (no main-thread work, LazyColumn/LazyRow, profiling). Invoke ALWAYS at implementation start when the project is an Android/Kotlin project (build.gradle.kts / *.kt, non-multiplatform). Triggers on writing or editing .kt files, Gradle build files, or Compose UI. Does NOT trigger for non-Kotlin projects; for KMP use rules-kmp-compose (which also invokes this).
metadata:
  origin: Xaenox/Agent-template
  upstream: https://github.com/Xaenox/Agent-template/tree/main/skills/rules-android-kotlin
---

# Stack: Android / Kotlin

## Tools

| Purpose        | Tool                              |
|----------------|-----------------------------------|
| Language       | Kotlin                            |
| UI             | Jetpack Compose                   |
| Architecture   | Clean Architecture + Decompose    |
| DI             | Koin                              |
| Network        | Ktor Client                       |
| Linter         | detekt + ktlint                   |
| Formatter      | ktlint                            |
| Test runner    | JUnit5 (android-junit5 plugin)    |
| Mocking        | MockK                             |
| UI tests       | Compose Testing API               |
| Flow testing   | Turbine                           |
| Build tool     | Gradle (Kotlin DSL)               |

## Build Configuration

- `minSdk = 26` (Android 8.0) — minimum for all new projects
- Enable R8 full mode for release builds: `android.enableR8.fullMode=true` in `gradle.properties`
- Add ProGuard keep rules for all domain models and DTOs to prevent obfuscation
- Never use `GlobalScope` — always use `componentCoroutineScope()` from Decompose or an explicitly scoped `CoroutineScope`

## Module Structure

Multi-module project: one Gradle module per feature + shared core modules.

```
app/                        # entry point, DI wiring, navigation root
core/
  network/                  # Ktor client setup, interceptors
  ui/                       # shared Compose components, theme, typography
  domain/                   # shared domain models and base interfaces (if any)
  utils/                    # extensions, helpers
feature/
  <feature-name>/
    domain/
      model/                # domain models (plain Kotlin classes)
      repository/           # repository interfaces
      usecase/              # use cases
    data/
      repository/           # repository implementations
      remote/               # Ktor API service, DTOs, mappers
      local/                # local storage (DataStore, Room if needed)
    presentation/
      component/            # Decompose components (interface + implementation)
      ui/                   # Compose screens and sub-components
```

## File and Module Naming

- Files: `PascalCase.kt` — one top-level class or composable group per file
- Decompose components: `FeatureComponent` (interface) + `DefaultFeatureComponent` (implementation)
- ViewModels (if used without Decompose): `FeatureViewModel`
- Use cases: `GetUserUseCase`, `CreateOrderUseCase` — verb + noun + `UseCase`
- Repositories: `UserRepository` (interface in `domain`) + `UserRepositoryImpl` (implementation in `data`)
- Compose screens: `UserScreen` (full screen), `UserContent` (stateless content), `UserCard` (reusable card)
- DTOs: `UserDto`, mappers in the same file as DTO: `UserDto.toDomain()`
- Modules (Koin): `featureModule`, `networkModule` — camelCase + `Module` suffix

## Testing

- Framework: JUnit5 via `android-junit5` plugin
- Run all unit tests: `./gradlew test`
- Run single module tests: `./gradlew :feature:auth:test`
- Unit tests live in `src/test/` mirroring the source package structure
- UI tests live in `src/androidTest/`

### Unit Test Rules

- Decompose components are tested as plain classes — no instrumentation needed
- Inject dependencies via constructor; swap with MockK fakes in tests
- Test use cases and repositories independently
- Flow / StateFlow assertions via Turbine:

```kotlin
viewModel.state.test {
    val item = awaitItem()
    assertEquals(expected, item)
}
```

### UI Test Rules

- Use Compose Testing API semantics — never hardcode resource IDs
- Test user-visible behaviour, not implementation details
- Use `composeTestRule.setContent { }` for isolated component tests

## Stack-Specific Rules

### Clean Architecture

- `domain` module/package has zero Android dependencies — plain Kotlin only
- Use cases have a single `invoke` operator: `operator fun invoke(): Flow<Result<T>>`
- Domain models are never exposed beyond the `presentation` layer as-is — map to UI models if needed

### Decompose

- Every screen has a `Component` interface defining the contract (state + events)
- `DefaultComponent` holds the business logic and communicates with use cases
- UI (`@Composable`) only calls methods on the component interface — never accesses use cases directly
- Child components are created inside the parent component, never in the UI layer

### Koin

- Define one `module { }` per feature, loaded lazily
- Never use `GlobalContext.get()` in business logic — inject via constructor
- `viewModel { }` / `factory { }` for components with lifecycle; `single { }` for stateless services

### Ktor

- Define one API service interface per feature (`UserApiService`)
- All network calls return `Result<T>` — catch exceptions at the data layer, never propagate to domain
- DTOs map to domain models in the `data` layer; domain layer never sees Ktor types

### Kotlin

- Prefer `data class` for models, `sealed class` for states and events
- Use `StateFlow` for UI state, `SharedFlow` for one-time events
- No `!!` (non-null assertion) — use `?: return`, `?: throw`, or `requireNotNull` with a message
- Coroutine scope in components provided by Decompose's `componentCoroutineScope()`
- No `GlobalScope` — use `componentCoroutineScope()` from Decompose; for non-component classes, inject a `CoroutineScope` via constructor
- **`runCatching` must guard `CancellationException` — without blindly rethrowing it.** `runCatching` catches `Throwable`, and coroutine cancellation arrives as `CancellationException`. If the block suspends or runs inside a coroutine, swallowing cancellation breaks structured concurrency: the parent thinks the child cancelled, but `runCatching` turned it into a `Result.failure` and execution continued. Guard with `currentCoroutineContext().ensureActive()` **as a statement** — it is `suspend`, so it can NOT go inside an `also`/`onFailure` lambda — which rethrows only when *this* coroutine is actually cancelled:
  ```kotlin
  // ✅ robust guard
  val r = runCatching { repo.save(x) }
  currentCoroutineContext().ensureActive()
  if (r.isFailure) handleError()

  // ❌ cancellation becomes a Failure — coroutine can't be cancelled, error handler fires on cancel
  val r = runCatching { repo.save(x) }
  if (r.isFailure) handleError()
  ```
  The `exceptionOrNull() as? CancellationException`-rethrow / `onFailure { if (it is CancellationException) throw it }` shorthand is fine for ordinary suspend calls, but is **wrong for Compose/animation APIs** (`SheetState.hide()`, `Animatable.animateTo`, `MutatorMutex`): they throw `CancellationException` on *interruption* while the coroutine stays active, so an unconditional rethrow terminates a still-live collector. Use `ensureActive()` there.
  ```kotlin
  // ❌ over-rethrow — kills a live coroutine when hide() is merely interrupted by a gesture
  runCatching { sheetState.hide() }.onFailure { if (it is CancellationException) throw it }
  ```
  Pure non-suspend `runCatching` (parsing, enum `valueOf`, file/JNI cleanup that never suspends) is safe as-is. When reviewing/writing a `runCatching`, ask: *does the block suspend? if yes — is cancellation guarded, and could the block throw `CancellationException` on interruption (animation APIs)?*


# Mobile Performance

## Mobile (Android / KMP)

- Avoid work on the main thread: network, disk I/O, and heavy computation go on background dispatchers
- Use `LazyColumn` / `LazyRow` for lists — never render all items at once
- Profile with Android Studio Profiler before shipping UI-heavy screens
