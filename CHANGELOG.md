# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased]

### Changed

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