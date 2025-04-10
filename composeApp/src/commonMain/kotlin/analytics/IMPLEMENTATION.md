# Analytics Implementation for Cambridge Dictionary Mobile App

This document describes the implementation of analytics events for the Cambridge Dictionary mobile application as specified in the [SPECS.md](SPECS.md) file.

## Events Implementation

All analytics events are implemented in the `AnalyticsEvents` class, which provides methods for tracking each event and setting user properties. The events are tracked using the `AnalyticsTracker` interface, which is implemented by the `AnalyticsFacade` class.

### Events

| Event Name | Method | Parameters | When to Trigger |
|------------|--------|------------|-----------------|
| `word_searched` | `trackWordSearched` | `word: String`, `result_found: Boolean` | When a user performs a word search |
| `word_opened_from_list` | `trackWordOpenedFromList` | `word: String`, `source: String` | When a user opens a word from a saved list |
| `favorite_added` | `trackFavoriteAdded` | `word: String` | When a user adds a word to favorites |
| `favorite_removed` | `trackFavoriteRemoved` | `word: String` | When a user removes a word from favorites |
| `pronunciation_played` | `trackPronunciationPlayed` | `word: String` | When a user taps the pronunciation button |
| `random_word_viewed` | `trackRandomWordViewed` | `word: String` | When the "word of the day" is viewed |
| `app_open` | `trackAppOpen` | — | Automatically tracked when the app launches |
| `screen_view` | `trackScreenView` | `screen_name: String` | When a user opens any major screen |

### User Properties

| Property Name | Method | Type | Description |
|---------------|--------|------|-------------|
| `has_favorites` | `setHasFavorites` | Boolean | Whether the user has any words in favorites |
| `words_searched_count` | `setWordsSearchedCount` | Integer | Total number of words searched by the user |
| `app_version` | — | String | Set automatically by Firebase |

## Where to Trigger Events

To track these events in the application, you should call the appropriate methods in the `AnalyticsEvents` class at the following points:

1. **word_searched**: Call `AnalyticsEvents.trackWordSearched()` in the search functionality when a user submits a search query.

2. **word_opened_from_list**: Call `AnalyticsEvents.trackWordOpenedFromList()` when a user taps on a word in the favorites or history list.

3. **favorite_added**: Call `AnalyticsEvents.trackFavoriteAdded()` when a user adds a word to favorites.

4. **favorite_removed**: Call `AnalyticsEvents.trackFavoriteRemoved()` when a user removes a word from favorites.

5. **pronunciation_played**: Call `AnalyticsEvents.trackPronunciationPlayed()` when a user taps the pronunciation button.

6. **random_word_viewed**: Call `AnalyticsEvents.trackRandomWordViewed()` when the "word of the day" is displayed.

7. **app_open**: Call `AnalyticsEvents.trackAppOpen()` in the application's onCreate or similar initialization method.

8. **screen_view**: Call `AnalyticsEvents.trackScreenView()` when a user navigates to a new screen.

## User Properties

To set user properties, call the appropriate methods in the `AnalyticsEvents` class:

1. **has_favorites**: Call `AnalyticsEvents.setHasFavorites()` whenever the favorites list changes (items added or removed).

2. **words_searched_count**: Call `AnalyticsEvents.setWordsSearchedCount()` after each search or periodically to update the count.

3. **app_version**: This is set automatically by Firebase Analytics.

## Example Usage

```kotlin
// Get the AnalyticsTracker from Koin
val analytics: AnalyticsTracker = get()

// Track a word search
AnalyticsEvents.trackWordSearched(analytics, "example", true)

// Track a word opened from favorites
AnalyticsEvents.trackWordOpenedFromList(analytics, "example", "favorites")

// Set user properties
AnalyticsEvents.setHasFavorites(analytics, true)
AnalyticsEvents.setWordsSearchedCount(analytics, 10)
```

## Assumptions and Edge Cases

1. **Error Handling**: All tracking methods include try-catch blocks to prevent analytics errors from affecting the app's functionality.

2. **Logging**: Debug and error logs are included to help with troubleshooting.

3. **Parameter Validation**: The methods assume that the parameters passed are valid. Additional validation could be added if needed.

4. **Source Parameter**: For `word_opened_from_list`, the `source` parameter should be either "favorites" or "history".

5. **Screen Names**: For `screen_view`, consistent screen names should be used throughout the app.

## Implementation Status

All events and user properties specified in the [SPECS.md](SPECS.md) file have been implemented in the `AnalyticsEvents` class. The actual tracking calls need to be added to the appropriate places in the application code.