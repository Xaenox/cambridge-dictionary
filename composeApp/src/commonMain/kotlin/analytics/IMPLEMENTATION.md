# Analytics Implementation for Cambridge Dictionary Mobile App

This document describes the current implementation of analytics events for the Cambridge Dictionary mobile application as specified in the [SPECS.md](SPECS.md) file.

## Architecture Overview

The analytics system uses a facade pattern with multiple providers:

- **AnalyticsFacade**: Central coordinator routing events to multiple analytics providers
- **AnalyticsEvents**: Predefined event tracking methods with standardized parameters
- **Platform Providers**: Amplitude (Android/iOS) and Firebase Analytics (Android)
- **User Management**: Automatic user ID management through `AuthRepository`

### Events

| Event Name              | Method                     | Parameters                              | When to Trigger                             |
|-------------------------|----------------------------|-----------------------------------------|---------------------------------------------|
| `word_searched`         | `trackWordSearched`        | `word`, `result_status`, `result_found`, `trigger`, `query_length`, `search_source`, `is_first_search`, `error_type?` | Once per completed search (SPECS.md) |
| `word_details_load_failed` | `trackWordDetailsLoadFailed` | `word`, `search_source`, `result_status`, `error_type?` | Word details could not load |
| `word_opened_from_list` | `trackWordOpenedFromList`  | `word: String`, `source: String`        | When a user opens a word from a saved list  |
| `favorite_added`        | `trackFavoriteAdded`       | `word: String`                          | When a user adds a word to favorites        |
| `favorite_removed`      | `trackFavoriteRemoved`     | `word: String`                          | When a user removes a word from favorites   |
| `pronunciation_played`  | `trackPronunciationPlayed` | `word: String`                          | When a user taps the pronunciation button of a word with audio   |
| `random_word_viewed`    | `trackRandomWordViewed`    | `word: String`                          | When the "word of the day" is viewed        |
| `app_open`              | `trackAppOpen`             | —                                       | Automatically tracked when the app launches |
| `screen_view`           | `trackScreenView`          | `screen_name: String`                   | When a user opens any major screen          |

### User Properties

| Property Name          | Method                  | Type    | Description                                 |
|------------------------|-------------------------|---------|---------------------------------------------|
| `has_favorites`        | `setHasFavorites`       | Boolean | Whether the user has any words in favorites |
| `words_searched_count` | `setWordsSearchedCount` | Integer | Total number of words searched by the user  |
| `app_version`          | —                       | String  | Set automatically by Firebase               |

## User Identification

The analytics system automatically manages user identification:

### Authenticated Users
- **User ID**: Firebase User ID automatically set via `AuthRepository.handleSuccessfulAuth()`
- **Trigger**: When user signs in with Google, Apple, or email/password
- **Implementation**: `analyticsTracker.setUserId(user.id)` in `AuthRepository`

### Anonymous Users  
- **Device ID**: Device-based ID with format `"{deviceId}"` 
- **Trigger**: When user is logged out or first app launch
- **Implementation**: `analyticsTracker.setUserId(null)` in `AuthRepository`

### User State Transitions
- **Logout**: User ID cleared
- **Account Deletion**: User ID cleared

## Device ID Strategy (Android)

Privacy-compliant device identification with fallback chain:

1. **App Set ID**: Google's recommended identifier for analytics (13-month reset cycle)
2. **Advertising ID**: User-resettable, respects opt-out preferences  
3. **Firebase Installation ID**: App-scoped, easily resettable
4. **Random UUID**: Fallback with 'R' prefix per Amplitude convention

## Event Tracking Locations

Events should be triggered at these application points:

1. **word_searched**: `CompletedSearchReporter` (search screen), `WordDetailsComponent` (Home suggestion chips), `TrySearchStepComponent` (onboarding)
2. **word_opened_from_list**: Word tap in favorites/history lists
3. **favorite_added/removed**: Favorite toggle actions
4. **pronunciation_played**: Audio playback button tap
5. **random_word_viewed**: Word of the day display
6. **app_open**: Application launch/foreground
7. **screen_view**: Navigation between major screens

## User Properties Management

Properties are updated automatically:

1. **has_favorites**: Updated when favorites list changes
2. **words_searched_count**: Incremented after each search
3. **app_version**: Set automatically by analytics providers

## Current Implementation Status

### ✅ Completed Components

1. **AnalyticsEvents**: All event tracking methods implemented with proper error handling
2. **AnalyticsFacade**: Multi-provider routing with graceful failure handling  
3. **User Identification**: Automatic management through `AuthRepository`
4. **Device ID Strategy**: Privacy-compliant Android implementation
5. **Anonymous ID Management**: Persistent device-based anonymous IDs
6. **Koin Integration**: Modular dependency injection setup

### 🔄 Platform Status

**Android:**
- ✅ Amplitude SDK with automatic device ID management
- ✅ Firebase Analytics integration
- ✅ Privacy-compliant device identification

**iOS:**
- ⚠️ Amplitude placeholder implementation (logs only)
- ✅ Device ID provider with Vendor ID
- ✅ Koin module setup

### 📋 Integration Requirements

To complete the analytics implementation, add event calls at these locations:

```kotlin
// In search functionality
AnalyticsEvents.trackWordSearched(analytics, searchTerm, resultFound)

// In favorites management  
AnalyticsEvents.trackFavoriteAdded(analytics, word)
AnalyticsEvents.trackFavoriteRemoved(analytics, word)

// In audio playback
AnalyticsEvents.trackPronunciationPlayed(analytics, word)

// In navigation
AnalyticsEvents.trackScreenView(analytics, screenName)
```

### 🔧 Configuration Notes

1. **API Keys**: Set in `local.properties` for AMPLITUDE_API_KEY
2. **Provider Registration**: Analytics providers auto-registered through Koin modules
3. **Error Handling**: All methods include try-catch blocks with Napier logging
4. **User Privacy**: Respects advertising opt-out and uses resettable identifiers

### 🎯 Next Steps

1. **iOS Implementation**: Replace placeholder with actual Amplitude iOS SDK
2. **Event Integration**: Add tracking calls throughout the application
3. **Testing**: Verify events are properly sent to analytics providers
4. **User Property Updates**: Implement automatic property updates based on user actions