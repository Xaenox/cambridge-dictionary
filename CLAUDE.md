# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Kotlin Multiplatform Mobile (KMM) dictionary application using Cambridge Dictionary API. The app supports Android and iOS platforms with shared business logic in `commonMain` and platform-specific implementations in `androidMain`/`iosMain`.

## Commands

### Development
- `./gradlew build` - Build the project for all platforms
- `./gradlew composeApp:assembleDebug` - Build Android debug APK
- `./gradlew composeApp:assembleRelease` - Build Android release APK

### Dependency Management
When adding new dependencies to `gradle/libs.versions.toml` or `build.gradle.kts`, perform a Gradle sync to download them before implementing code that uses those dependencies.

## Architecture

### Core Structure
- **`commonMain/kotlin/`** - Shared business logic, UI components, and platform interfaces
- **`androidMain/kotlin/`** - Android-specific implementations and platform code  
- **`iosMain/kotlin/`** - iOS-specific implementations and platform code

### Dependency Injection
Uses Koin for dependency injection with modular setup:
- `utils/AppKoinModule.kt` - Core shared dependencies
- `analytics/AnalyticsModule.kt` - Analytics framework
- Platform-specific modules in each platform's directory
- Initialize with `startKoin { modules(...) }` in platform applications

### Analytics System
Multi-platform analytics facade supporting multiple providers:
- **Interface**: `AnalyticsTracker` defines common operations
- **Facade**: `AnalyticsFacade` routes to multiple analytics providers
- **Implementations**: Amplitude (both platforms), Firebase (Android)
- **Device ID Strategy**: Privacy-compliant identifiers (App Set ID → Advertising ID → Firebase Installation ID → UUID)
- Register analytics providers with facade during Koin initialization

### Authentication & User Management  
- Firebase Auth integration with Google Sign-In
- Anonymous user support with device-based IDs (`AnonymousIdManager`)
- User state managed in `AuthRepository` with analytics integration

### API Integration
- Cambridge Dictionary API: `https://cambridge-dictionary-api-mauve.vercel.app/api/dictionary/en/{word}`
- Ktor HTTP client for network requests
- Repository pattern with caching (`DictionaryRepository`)

### Platform Code Patterns
- **Expected/Actual Pattern**: Common interfaces in `commonMain`, platform implementations in platform directories
- **Platform Modules**: `PlatformKoinModule.kt` for platform-specific dependencies
- **Data Storage**: Platform-specific DataStore implementations

### UI Architecture  
- Compose Multiplatform for shared UI
- Decompose for navigation and component lifecycle
- Component pattern: `*Component.kt` (business logic) + `*Content.kt` (UI)

## Key Configuration Files
- `local.properties` - Contains API keys and sensitive configuration (use `local.properties.template`)
- `google-services.json` - Firebase configuration for Android
- `gradle/libs.versions.toml` - Centralized dependency version management

## Development Workflows
- When adding or changing analytics events, properties, and other things, also update analytics/README.md and analytics/SPECS.md
- Необходимо всегда обрабатывать ошибки для блоков catch в том или инном виде. Также для обработки ошибок необходимо стараться использовать ErrorHandler, кроме случаев, когда это затруднительно.
## Agent skills

### Issue tracker

Issues live in GitHub Issues on `Xaenox/cambridge-dictionary`, managed via the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

The five canonical triage labels, used verbatim: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `CONTEXT.md` at the repo root, ADRs in `docs/adr/`. See `docs/agents/domain.md`.
