# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased]

### Changed

- Home/Search V2 is enabled for every user in the Android 1.4.1 release.
- Larger primary action buttons and more readable definitions and examples.
- Favorites now use Quire stars; settings use matching gear icons.
- List rows respond with a subtle press, and taps use a lighter haptic after the click completes.
- Feedback form and its loading, error and success states now use Quire.


- Quire design system: screens now read spacing from `QuireSpacing` instead of dp literals.
- Quire design system: destructive UI reads the new `QuireColors.danger` / `onDanger` tokens
  instead of the Material error colour. Rendered colour is unchanged.

### Added

- `QScaffold`, `QBottomSheet` and `QDivider` — aliases over the
  Material `Scaffold`, `ModalBottomSheet` and `HorizontalDivider` so screens carry no Material
  import for structure.
- `QIcons.Mail` and `QIcons.Settings`, replacing the last `androidx.compose.material.icons` uses.
- `QIcons` absorbed the legacy icon package verbatim: `Back`, `ArrowRight`, `Delete`, `CrossFilled`,
  `Favorites`, `FavoritesSelected`, `HomeSelected`, `SettingsSelected` — 34 glyphs in one set.

### Removed

- Dead code: `PrimaryButton`, `SearchTextField`, `SearchTextFieldWithBackButton` and `RippleEffects`
  (deprecated, zero call sites), the `dev.xaenox.uilib.components.icons` package, `utils/Font.kt`,
  and the unreachable `RelatedWords`, `FilterButtons`, `DailyQuiz` and `QuizOptions` composables.

### Fixed

- Developer settings and the Quire Catalog are available only in debug builds.

- Saved favorites from older versions remain readable after updating; one damaged entry no longer hides the rest of the list.
- Favorites can be found and removed regardless of letter case, including older saved entries.
- Startup waits briefly for update requirements and uses saved configuration when offline; a mandatory update received later also blocks access to the app and cannot be dismissed.
- Failed sign-in or registration results now reach the authentication error flow instead of being treated as successful completion.
- Google sign-in provider failures now show the appropriate error or fallback instead of only being logged; cancelling sign-in remains silent.
- Onboarding controls stay above the Android navigation bar and keyboard, with scrollable content kept clear of the bottom actions. Try Search content can scroll on smaller available screens.
- Google sign-in no longer flashes dark grey while its transparent background animates.
- Quick taps on list rows show a brief press before navigation; arrows move smoothly without fighting the row scale.

- Example expansion is animated and only its header toggles the additional examples; sources align to the right.
- Short taps retain brief visual feedback. Scrolling and cancelled taps no longer trigger click haptics.
- Google sign-in keeps its label and normal colours while loading, without an extra press overlay.
- Quire corner radii stay fixed as surfaces grow; motion settings also govern accordions and audio feedback.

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
