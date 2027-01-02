# Changelog

All notable changes to this project will be documented in this file.

## [v1.4.2 b14] - 2027-01-01

Android hotfix on top of the 1.4.1 (build 13) production release.

### Fixed

- Ordinary words are found even when the suggestion service leaves them out (for example "love"), and the exact word is always listed first. Suggestions are not held back for more than 3 seconds while the exact word is checked.
- Empty suggestion lists saved by 1.4.1 are ignored, so a prefix that once returned nothing is asked again.
- Letter case and surrounding spaces no longer change search results ("Beautiful", " beautiful " and "BEAUTIFUL" match "beautiful"). This also applies to words opened from Home, favorites, history and related words.
- An empty search field shows nothing instead of "No results found".
- Connection and server problems show an error with a "Try again" button instead of "No results found", in search and in the onboarding Try Search step. Only a real connection problem asks you to check your connection; when the dictionary service fails (for example HTTP 500) a separate "service is not responding" message is shown. This includes words without suggestions.
- The keyboard search key searches at once, on the on-screen keyboard and with a hardware keyboard Enter, and keeps you on the search screen.
- Favorites no longer show a speaker button for words without audio (tapping it did nothing).
- Parts of speech no longer end with a stray comma ("adjective," or "noun, , verb,"), on the word card and in Favorites, including words saved before this update.
- Recent searches include every word you open, newest first, without repeats pushing older words out. Words found in the onboarding Try Search step are added too.
- Saved favorites from older versions load again; one damaged entry no longer hides the rest of the list. Favorites can be found and removed regardless of letter case.
- Startup waits briefly for update requirements and uses saved configuration when offline; a mandatory update received later also blocks the app and cannot be dismissed.
- Failed sign-in or registration now reaches the authentication error flow instead of being treated as success.

### Analytics

- `word_searched` is sent once per completed search instead of for intermediate input, with new `result_status` (found, not_found, error), `trigger`, `query_length` and `error_type`. `result_found` is kept. Tapping "Try again" reports the failed attempt with `trigger = retry`. Word details load failures are reported as `word_details_load_failed` instead of `word_searched`. `pronunciation_played` is no longer sent from Favorites for words without audio. See `analytics/SPECS.md`; do not compare search metrics across 1.4.1 and 1.4.2.

## [v1.3.0 b9] - 2025-10-03

### Features

#### Localization Framework
- Introduce comprehensive localization framework with platform-specific locale support
- Enhance permission handling and localization
- Localize onboarding flow

#### Onboarding System
- Implement complete onboarding flow with multi-step UI
- Enhance onboarding UI and final step flow
- Add comprehensive onboarding analytics and UI enhancements
- Improve onboarding permissions with enhanced localization and UX
- Update onboarding UI with simplified button layout and descriptions

#### User Interface Improvements
- Add reusable ripple effects and enhanced clickable modifiers
- Replace `clickable` with reusable clickable modifiers
- Add loading state for favorite actions
- Add loading state for Button component
- Introduce skeleton loading UI for `WordDetailsContent`
- Add loading state for pronunciation button with animations

#### Analytics & Tracking
- Track analytics for navigation and screen views
- Add comprehensive onboarding analytics

#### Authentication & Settings
- Add Google auth fallback and enhanced settings handling

#### Network & Performance
- Add HTTP timeout configuration and enhanced error handling in Ktor client

### Refactoring
- Modularize `RootScreen` with extracted composable components

---

## [v1.2.1 b8] - 2025-09-12

Previous version baseline.