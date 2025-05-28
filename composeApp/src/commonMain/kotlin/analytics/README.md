# Analytics System

This package provides a comprehensive analytics system for the Cambridge Dictionary mobile app, supporting multiple analytics platforms through a unified facade pattern.

## Architecture

### Core Components

1. **AnalyticsTracker Interface**: Core interface defining common analytics operations
2. **AnalyticsFacade**: Central facade routing events to multiple analytics providers
3. **AnalyticsEvents**: Event tracking methods with predefined events for the app
4. **DeviceIdProvider**: Platform-specific device identification with privacy compliance

### Platform Implementations

**Android:**
- **AmplitudeAnalyticsAndroid**: Amplitude SDK with privacy-compliant device ID strategy
- **FirebaseAnalyticsImpl**: Firebase Analytics integration

**iOS:**
- **AmplitudeAnalyticsIOS**: Placeholder implementation (logs to console)

### User Identification Strategy

The system uses a sophisticated user identification approach:

**Authenticated Users:**
- Uses Firebase User ID via `setUserId(user.id)`

**Anonymous Users:**
- Uses device ID with format: `"{deviceId}"`
- Managed by `DeviceIdProvider`

**Device ID Priority (Android):**
1. App Set ID (privacy-friendly, resets after 13 months)
2. Advertising ID (user-resettable, respects opt-out)
3. Firebase Installation ID (app-scoped)
4. Random UUID (fallback with 'R' prefix)

## Usage

### Basic Event Tracking

Use the predefined events in `AnalyticsEvents`:

```kotlin
// Get analytics tracker from Koin
val analytics: AnalyticsTracker = get()

// Track word search
AnalyticsEvents.trackWordSearched(analytics, "example", true)

// Track favorite addition
AnalyticsEvents.trackFavoriteAdded(analytics, "example")

// Track screen view
AnalyticsEvents.trackScreenView(analytics, "search")
```

### User Properties

```kotlin
// Set user properties
AnalyticsEvents.setHasFavorites(analytics, true)
AnalyticsEvents.setWordsSearchedCount(analytics, 10)
```

### Predefined Events

All events follow `snake_case` naming:

- `word_searched` - When user searches for a word
- `word_opened_from_list` - When user opens word from favorites/history
- `favorite_added` / `favorite_removed` - Favorite management
- `pronunciation_played` - Audio pronunciation played
- `random_word_viewed` - Word of the day viewed
- `app_open` - App launch
- `screen_view` - Screen navigation

## Configuration

### Koin Module Setup

```kotlin
// Common module
val analyticsModule = module {
    single { AnalyticsFacade() }.binds(arrayOf(AnalyticsFacade::class, AnalyticsTracker::class))
}

// Android module  
val analyticsModuleAndroid = module {
    factory(named("amplitude")) { AmplitudeAnalyticsAndroid(androidContext()) }
    factory(named("firebase")) { FirebaseAnalyticsImpl(androidContext()) }
}
```

### Initialization

Analytics are automatically initialized through `AuthRepository` which:
- Sets user ID for authenticated users
- Sets device ID for logged-out users
- Manages user state transitions

### Privacy Compliance

The system follows Android privacy guidelines:
- Uses user-resettable identifiers
- Respects advertising opt-out preferences
- Falls back to Firebase Installation ID for non-ads use cases
- Implements proper device ID hierarchy per Google recommendations

## Error Handling

- All tracking methods include try-catch blocks
- Failures in one analytics provider don't affect others
- Debug logging via Napier for troubleshooting
- Graceful degradation when services are unavailable
