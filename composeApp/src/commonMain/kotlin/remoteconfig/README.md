# Remote Config and A/B Testing

This module provides a cross-platform implementation of Firebase Remote Config for fetching configuration values and implementing A/B testing.

## Features

- Fetch configuration values from Firebase Remote Config
- A/B testing support with the `ad_mob_enabled` variant
- Cross-platform implementation (Android and iOS)
- Easy integration with Koin for dependency injection

## Android 1.4.1 behavior

Home/Search V2 ships to every user. The app no longer reads `home_search_v2_enabled`, and changing that Firebase parameter does not select the old interface. Analytics records `home_ui_variant = "v2"`; `"v1"` is a historical value, not an active experiment cohort. The separate `ad_mob_enabled` setting remains available.

Startup coordinates update checks through `RemoteConfigManager.awaitInitialFetch()`:

- Wait at most five seconds for the initial fetch; splash also has a one-second minimum display time, running concurrently with the fetch wait.
- On fetch failure or timeout, evaluate the already activated/cached values or built-in defaults. A fresh offline install cannot enforce a server requirement it has never received.
- Keep the fetch callback active after the wait times out. If a successful late fetch requires an update, `UpdateComponent` blocks the entire root content, including onboarding and authentication. Mandatory updates cannot be dismissed; optional updates remain dismissible.

Update settings are `force_update_enabled`, `min_required_version`, `last_version`, `update_title`, `update_message`, and `update_button_text`. An update is mandatory only when force updates are enabled and the installed version is below `min_required_version`.

## Usage

### Initialization

Initialize the Remote Config system early in your app's lifecycle:

```kotlin
// In your app initialization code
val remoteConfigManager: RemoteConfigManager = get() // Using Koin to get the instance
remoteConfigManager.initialize()

// Fetch and activate remote config values
remoteConfigManager.fetchAndActivate { success ->
    if (success) {
        println("Remote config values fetched and activated successfully")
    } else {
        println("Failed to fetch remote config values")
    }
}
```

### Accessing Remote Config Values

Use the `RemoteConfigManager` to access remote config values:

```kotlin
// Check if AdMob is enabled (A/B testing)
val isAdMobEnabled = remoteConfigManager.isAdMobEnabled()

// Get other remote config values
val someBoolean = remoteConfigManager.getBoolean("some_key", false)
val someString = remoteConfigManager.getString("some_key", "default_value")
val someLong = remoteConfigManager.getLong("some_key", 0L)
val someDouble = remoteConfigManager.getDouble("some_key", 0.0)
```

## A/B Testing

The `ad_mob_enabled` variant is configured for A/B testing:

- Baseline group: `false` (AdMob disabled)
- A group: `true` (AdMob enabled)

This allows you to test the impact of enabling AdMob on user engagement, retention, and revenue.

## Implementation Details

The implementation follows Clean Architecture and SOLID principles, with a clear separation of concerns between the domain, data, and presentation layers.

### Domain Layer

#### RemoteConfigRepository Interface

The `RemoteConfigRepository` interface defines the methods for accessing remote config values:

```kotlin
interface RemoteConfigRepository {
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun getString(key: String, defaultValue: String): String
    fun getLong(key: String, defaultValue: Long): Long
    fun getDouble(key: String, defaultValue: Double): Double
}
```

#### Use Cases

The domain layer includes use cases for each operation:

- `InitializeRemoteConfigUseCase`: Initialize the remote config system
- `FetchAndActivateRemoteConfigUseCase`: Fetch and activate remote config values
- `IsAdMobEnabledUseCase`: Check if ad mob is enabled
- `GetBooleanConfigUseCase`: Get a boolean value from remote config
- `GetStringConfigUseCase`: Get a string value from remote config
- `GetLongConfigUseCase`: Get a long value from remote config
- `GetDoubleConfigUseCase`: Get a double value from remote config

### Data Layer

#### RemoteConfigDataSource Interface

The `RemoteConfigDataSource` interface defines the methods for initializing and fetching remote config values:

```kotlin
interface RemoteConfigDataSource {
    fun initialize()
    fun fetchAndActivate(callback: (Boolean) -> Unit)
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun getString(key: String, defaultValue: String): String
    fun getLong(key: String, defaultValue: Long): Long
    fun getDouble(key: String, defaultValue: Double): Double
}
```

#### RemoteConfigRepositoryImpl

The `RemoteConfigRepositoryImpl` class implements the `RemoteConfigRepository` interface and uses the `RemoteConfigDataSource` to access remote config values.

#### RemoteConfigAdapter

The `RemoteConfigAdapter` class adapts the existing `RemoteConfig` interface to the new `RemoteConfigDataSource` interface, allowing us to reuse the existing platform-specific implementations.

### Platform-Specific Implementations

- Android: `FirebaseRemoteConfigImpl` - Uses Firebase Remote Config SDK
- iOS: `IOSRemoteConfigImpl` - Stub implementation (can be extended to use Firebase iOS SDK)

### Factory Pattern

The `RemoteConfigFactory` provides the appropriate implementation based on the platform:

```kotlin
expect object RemoteConfigFactory {
    fun getRemoteConfig(): RemoteConfig
}
```

### Facade Pattern

The `RemoteConfigManager` class provides a clean API for accessing remote config values. It uses the use cases to access remote config values and follows the Facade pattern.

### Dependency Injection

The `remoteConfigModule` registers all the components with Koin:

```kotlin
val remoteConfigModule = module {
    // Platform-specific RemoteConfig implementation
    single<RemoteConfig> { RemoteConfigFactory.getRemoteConfig() }

    // Data layer
    single<RemoteConfigDataSource> { RemoteConfigAdapter(get()) }
    single<RemoteConfigRepository> { RemoteConfigRepositoryImpl(get()) }

    // Use cases
    factory { InitializeRemoteConfigUseCase(get()) }
    factory { FetchAndActivateRemoteConfigUseCase(get()) }
    factory { IsAdMobEnabledUseCase(get()) }
    factory { GetBooleanConfigUseCase(get()) }
    factory { GetStringConfigUseCase(get()) }
    factory { GetLongConfigUseCase(get()) }
    factory { GetDoubleConfigUseCase(get()) }

    // Manager
    single { RemoteConfigManager(get(), get(), get(), get(), get(), get(), get()) }
}
```

## Firebase Console Configuration

To configure the A/B testing in Firebase Console:

1. Go to Firebase Console > Remote Config
2. Add a parameter named `ad_mob_enabled` with default value `false`
3. Create an A/B test:
   - Target: All users (or specific segment)
   - Variants:
     - Baseline: `ad_mob_enabled` = `false`
     - Variant A: `ad_mob_enabled` = `true`
   - Goal: Select appropriate conversion event (e.g., retention, revenue)
   - Duration: Set appropriate test duration
