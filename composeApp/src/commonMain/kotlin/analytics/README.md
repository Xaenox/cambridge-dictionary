# Analytics Facade

This package provides a unified facade for tracking analytics events to different systems. It allows you to easily track events to multiple analytics platforms with a single API call.

## Architecture

The analytics facade consists of the following components:

1. **AnalyticsTracker Interface**: The core interface that defines the common operations for analytics tracking.
2. **AmplitudeAnalytics Interface**: Extends AnalyticsTracker and defines the operations specific to Amplitude.
3. **AnalyticsFacade**: A facade class that implements the AnalyticsTracker interface and delegates to registered analytics trackers.
4. **Platform-specific Implementations**:
   - **AmplitudeAnalyticsAndroid**: Android implementation of AmplitudeAnalytics.
   - **AmplitudeAnalyticsIOS**: iOS implementation of AmplitudeAnalytics.
   - **FirebaseAnalyticsImpl**: Android implementation of AmplitudeAnalytics for Firebase Analytics.

## Usage

### Initialization

Initialize the analytics facade in your application's initialization code using Koin:

```kotlin
// In your Koin module
val analyticsModule = module {
    // Register AnalyticsFacade as a singleton
    single<AnalyticsTracker> { AnalyticsFacade() }
}

val analyticsModuleAndroid = module {
    // Register platform-specific trackers
    factory(named("amplitude")) { AmplitudeAnalyticsAndroid(androidContext()) }
    factory(named("firebase")) { FirebaseAnalyticsImpl(androidContext()) }

    // Register trackers with the AnalyticsFacade
    factory {
        val analyticsFacade = get<AnalyticsTracker>() as AnalyticsFacade
        val amplitudeTracker = get<AmplitudeAnalytics>(named("amplitude"))
        val firebaseTracker = get<AmplitudeAnalytics>(named("firebase"))

        analyticsFacade.registerTracker(amplitudeTracker)
        analyticsFacade.registerTracker(firebaseTracker)

        analyticsFacade
    }
}

// In your Application class
startKoin {
    androidContext(this@MainApplication)
    modules(analyticsModule, analyticsModuleAndroid)
}

// Initialize the Analytics Facade with your API key
val analyticsFacade = get<AnalyticsTracker>() as AnalyticsFacade
analyticsFacade.initialize("YOUR_API_KEY")
```

### Tracking Events

Track events using the AnalyticsTracker interface:

```kotlin
// Get the AnalyticsTracker from Koin
val analytics: AnalyticsTracker = get()

// Track a simple event
analytics.logEvent("button_clicked")

// Track an event with properties
analytics.logEvent("purchase_completed", mapOf(
    "product_id" to "123",
    "price" to 9.99,
    "currency" to "USD"
))
```

### User Identification

Set user ID and properties:

```kotlin
// Get the AnalyticsTracker from Koin
val analytics: AnalyticsTracker = get()

// Set user ID
analytics.setUserId("user123")

// Set user properties
analytics.setUserProperties(mapOf(
    "name" to "John Doe",
    "email" to "john@example.com",
    "premium" to true
))
```

### Adding a New Analytics System

To add a new analytics system:

1. Create a new class that implements the AnalyticsTracker interface.
2. Register your implementation in your Koin module:

```kotlin
// In your Koin module
val yourAnalyticsModule = module {
    // Register your analytics implementation
    factory(named("your_analytics")) { YourAnalyticsImpl(androidContext()) }

    // Register your tracker with the AnalyticsFacade
    factory {
        val analyticsFacade = get<AnalyticsTracker>() as AnalyticsFacade
        val yourTracker = get<AnalyticsTracker>(named("your_analytics"))

        analyticsFacade.registerTracker(yourTracker)

        analyticsFacade
    }
}

// Add your module to Koin
startKoin {
    modules(analyticsModule, analyticsModuleAndroid, yourAnalyticsModule)
}
```

## Benefits

- **Single API**: Use a single API to track events to multiple analytics systems.
- **Scalable**: Easily add or remove analytics systems without changing your tracking code.
- **Error Handling**: Built-in error handling ensures that failures in one analytics system don't affect others.
- **Cross-Platform**: Works on both Android and iOS platforms.
