# Amplitude Analytics Adapter

This module provides a cross-platform adapter for Amplitude analytics. It allows you to track events and user properties in both Android and iOS applications using a common API.

## Setup

### Android

In your `MainApplication.kt` file, initialize the Amplitude analytics adapter:

```kotlin
// Initialize Amplitude
AmplitudeAnalyticsFactory.init(this)
AmplitudeAnalyticsHelper.initialize("YOUR_AMPLITUDE_API_KEY")
```

### iOS

In your `iOSApp.swift` file, initialize the Amplitude analytics adapter:

```swift
// Initialize Amplitude
analytics.AmplitudeAnalyticsHelper().initialize(apiKey: "YOUR_AMPLITUDE_API_KEY")
```

## Usage

### Tracking Events

To track an event:

```kotlin
// Track a simple event
AmplitudeAnalyticsHelper.logEvent("Button Clicked")

// Track an event with properties
AmplitudeAnalyticsHelper.logEvent("Purchase Completed", mapOf(
    "product_id" to "123",
    "price" to 9.99,
    "currency" to "USD"
))
```

### Setting User ID

To set the user ID:

```kotlin
AmplitudeAnalyticsHelper.setUserId("user123")
```

### Setting User Properties

To set user properties:

```kotlin
AmplitudeAnalyticsHelper.setUserProperties(mapOf(
    "name" to "John Doe",
    "email" to "john.doe@example.com",
    "plan" to "premium"
))
```

### Flushing Events

To flush events to the server immediately:

```kotlin
AmplitudeAnalyticsHelper.flush()
```

## Implementation Details

The adapter uses a common interface `AmplitudeAnalytics` that is implemented for each platform:

- `AmplitudeAnalyticsAndroid` for Android
- `AmplitudeAnalyticsIOS` for iOS

The `AmplitudeAnalyticsHelper` provides a convenient way to access the adapter from shared code.