# iOS Launch Readiness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the iOS app production-ready with full feature parity to Android, ready for App Store submission.

**Architecture:** The app uses Kotlin Multiplatform with expect/actual pattern. iOS platform implementations use Kotlin/Native with CocoaPods cinterop to call Firebase iOS SDK (ObjC APIs). Swift bridge classes handle operations that require native iOS frameworks (Apple Sign-In, Google Sign-In). The iOS app entry point is SwiftUI with Compose Multiplatform rendering.

**Tech Stack:** Kotlin/Native, Firebase iOS SDK (Auth, Firestore, Analytics, Crashlytics, Messaging, RemoteConfig), CocoaPods, Amplitude Swift SDK, UNUserNotificationCenter, AuthenticationServices (Apple Sign-In), SwiftUI

---

## Gap Analysis Summary

| Feature | Android | iOS | Priority |
|---------|---------|-----|----------|
| Firebase Auth (Email/Password) | Full | TODO() stub - CRASHES | CRITICAL |
| Firebase Auth (Google) | Full | TODO() stub - CRASHES | CRITICAL |
| Firebase Auth (Apple) | Full | TODO() stub - CRASHES | CRITICAL (App Store req) |
| Firebase Firestore | Full | TODO() stub - CRASHES | CRITICAL |
| Push Notifications (FCM) | Full | Empty token stub | HIGH |
| Notification Permissions | Full | Missing entirely | HIGH |
| Notification Manager (local) | Full | Missing entirely | HIGH |
| Notification Topics | Full | TODO() stub - CRASHES | HIGH |
| Amplitude Analytics | Real SDK | NSLog only | HIGH |
| Firebase Analytics | Full | Missing | HIGH |
| Firebase Remote Config | Full | Hardcoded defaults stub | MEDIUM |
| Firebase Crashlytics | Full | No-op stub | MEDIUM |
| Settings Handler | Full | TODO log stub | LOW |
| App Store ID | Configured | "YOUR_APP_ID" placeholder | CRITICAL |
| GoogleService-Info.plist | In repo | Missing from repo | CRITICAL |
| Info.plist version | 1.4.1 / 13 | 1.0 / 1 | CRITICAL |
| Privacy Manifest | N/A | Missing (required) | CRITICAL |
| Push Entitlements | Configured | Missing | HIGH |
| IosDI wiring | Complete | Incomplete | CRITICAL |
| MainViewController init | N/A | Called on every recompose | HIGH |

---

## File Structure

### Files to Create
- `composeApp/src/iosMain/kotlin/analytics/FirebaseAnalyticsIOS.kt` - Firebase Analytics tracker
- `composeApp/src/iosMain/kotlin/notifications/NotificationManagerImpl.kt` - Local notification display
- `composeApp/src/iosMain/kotlin/notifications/NotificationPermissionHandlerImpl.kt` - iOS notification permissions
- `composeApp/src/iosMain/kotlin/error/domain/ErrorTrackerIOS.kt` - Crashlytics error tracker
- `iosApp/iosApp/FirebaseAuthBridge.swift` - Swift bridge for Firebase Auth
- `iosApp/iosApp/FirebaseFirestoreBridge.swift` - Swift bridge for Firestore
- `iosApp/iosApp/FirebaseMessagingBridge.swift` - Swift bridge for FCM
- `iosApp/iosApp/FirebaseRemoteConfigBridge.swift` - Swift bridge for Remote Config
- `iosApp/iosApp/FirebaseCrashlyticsBridge.swift` - Swift bridge for Crashlytics
- `iosApp/iosApp/FirebaseAnalyticsBridge.swift` - Swift bridge for Analytics
- `iosApp/iosApp/AppDelegate.swift` - AppDelegate for push notification handling
- `iosApp/iosApp/PrivacyInfo.xcprivacy` - Apple privacy manifest
- `iosApp/iosApp/iosApp.entitlements` - Push notification entitlements

### Files to Modify
- `composeApp/build.gradle.kts` - Add CocoaPods plugin and Firebase pods
- `composeApp/src/iosMain/kotlin/firebase/FirebaseAuthDataSource.ios.kt` - Real implementation
- `composeApp/src/iosMain/kotlin/firebase/FirebaseFirestoreDataSource.ios.kt` - Real implementation
- `composeApp/src/iosMain/kotlin/auth/GoogleAuthUiProvider.ios.kt` - Real implementation
- `composeApp/src/iosMain/kotlin/analytics/AmplitudeAnalyticsIOS.kt` - Real SDK integration
- `composeApp/src/iosMain/kotlin/notifications/FCMTokenManagerImpl.kt` - Real FCM integration
- `composeApp/src/iosMain/kotlin/notifications/NotificationTopicManagerImpl.kt` - Real topic management
- `composeApp/src/iosMain/kotlin/remoteconfig/IOSRemoteConfig.kt` - Real Remote Config
- `composeApp/src/iosMain/kotlin/remoteconfig/RemoteConfigFactory.kt` - Updated factory
- `composeApp/src/iosMain/kotlin/error/di/ErrorDI.ios.kt` - Crashlytics binding
- `composeApp/src/iosMain/kotlin/utils/PlatformSettingsHandler.ios.kt` - Open iOS settings
- `composeApp/src/iosMain/kotlin/review/PlatformReviewHandler.kt` - Real App Store ID
- `composeApp/src/iosMain/kotlin/update/PlatformUpdateHandler.kt` - Real App Store ID
- `composeApp/src/iosMain/kotlin/IosDI.kt` - Complete DI wiring
- `composeApp/src/iosMain/kotlin/MainViewController.kt` - Fix initialization
- `iosApp/iosApp/iOSApp.swift` - Add AppDelegate, analytics init
- `iosApp/iosApp/Info.plist` - Version, privacy keys
- `iosApp/Configuration/Config.xcconfig` - Team ID, app name

---

## Phase 1: Eliminate Runtime Crashes (TODO() Removal)

### Task 1: Replace all TODO() calls with safe stubs

Every `TODO("Not yet implemented")` call will throw `NotImplementedError` and crash the app at runtime. Before any feature work, make the app safe to run.

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/firebase/FirebaseAuthDataSource.ios.kt`
- Modify: `composeApp/src/iosMain/kotlin/firebase/FirebaseFirestoreDataSource.ios.kt`
- Modify: `composeApp/src/iosMain/kotlin/auth/GoogleAuthUiProvider.ios.kt`
- Modify: `composeApp/src/iosMain/kotlin/notifications/NotificationTopicManagerImpl.kt`

- [ ] **Step 1: Fix FirebaseAuthDataSource.ios.kt - replace TODO() with Result.failure()**

Replace the file content:

```kotlin
package firebase

import utils.Logger

actual class FirebaseAuthDataSource {
    private val TAG = "FirebaseAuthDataSource.iOS"

    actual fun getUser(): User? {
        // Will be implemented with Firebase iOS SDK
        Logger.w("iOS Firebase Auth not yet implemented - getUser returns null", TAG)
        return null
    }

    actual suspend fun logout() {
        Logger.w("iOS Firebase Auth not yet implemented - logout is no-op", TAG)
    }

    actual suspend fun signInWithGoogle(
        idToken: String?,
        accessToken: String?
    ): Result<User> {
        Logger.w("iOS Firebase Auth not yet implemented - signInWithGoogle", TAG)
        return Result.failure(UnsupportedOperationException("iOS Google Sign-In not yet implemented"))
    }

    actual suspend fun signInWithApple(): Result<User> {
        Logger.w("iOS Firebase Auth not yet implemented - signInWithApple", TAG)
        return Result.failure(UnsupportedOperationException("iOS Apple Sign-In not yet implemented"))
    }

    actual suspend fun signInWithLoginPassword(
        email: String,
        password: String
    ): Result<User> {
        Logger.w("iOS Firebase Auth not yet implemented - signInWithLoginPassword", TAG)
        return Result.failure(UnsupportedOperationException("iOS Email Auth not yet implemented"))
    }

    actual suspend fun signUpWithLoginPassword(
        email: String,
        password: String
    ): Result<User> {
        Logger.w("iOS Firebase Auth not yet implemented - signUpWithLoginPassword", TAG)
        return Result.failure(UnsupportedOperationException("iOS Email Auth not yet implemented"))
    }

    actual suspend fun resetPassword(email: String) {
        Logger.w("iOS Firebase Auth not yet implemented - resetPassword is no-op", TAG)
    }

    actual suspend fun deleteMe() {
        Logger.w("iOS Firebase Auth not yet implemented - deleteMe is no-op", TAG)
    }
}
```

- [ ] **Step 2: Fix FirebaseFirestoreDataSource.ios.kt - replace TODO() with safe defaults**

```kotlin
package firebase

import utils.Logger

actual class FirebaseFirestoreDataSource {
    private val TAG = "FirebaseFirestoreDataSource.iOS"

    actual suspend fun get(collection: String): Any? {
        Logger.w("iOS Firestore not yet implemented - get returns null", TAG)
        return null
    }

    actual suspend fun delete(collection: String) {
        Logger.w("iOS Firestore not yet implemented - delete is no-op", TAG)
    }

    actual suspend fun add(collection: String, document: String, data: Any) {
        Logger.w("iOS Firestore not yet implemented - add is no-op", TAG)
    }

    actual suspend fun update(
        collection: String,
        document: String,
        data: Map<String, Any>
    ) {
        Logger.w("iOS Firestore not yet implemented - update is no-op", TAG)
    }

    actual suspend fun exists(collection: String, document: String): Boolean {
        Logger.w("iOS Firestore not yet implemented - exists returns false", TAG)
        return false
    }

    actual suspend fun setWithMerge(collection: String, document: String, data: Map<String, Any>) {
        Logger.w("iOS Firestore not yet implemented - setWithMerge is no-op", TAG)
    }

    actual suspend fun removeFields(collection: String, document: String, fields: List<String>) {
        Logger.w("iOS Firestore not yet implemented - removeFields is no-op", TAG)
    }
}
```

- [ ] **Step 3: Fix GoogleAuthUiProvider.ios.kt - replace TODO() with Result.failure()**

```kotlin
package auth

import utils.Logger

actual class GoogleAuthUiProvider {
    actual suspend fun signIn(): Result<GoogleSignInData> {
        Logger.w("iOS Google Sign-In not yet implemented", "GoogleAuthUiProvider.iOS")
        return Result.failure(UnsupportedOperationException("iOS Google Sign-In not yet implemented"))
    }
}
```

- [ ] **Step 4: Fix NotificationTopicManagerImpl.kt - replace TODO() with no-ops**

```kotlin
package notifications

import utils.Logger

class NotificationTopicManagerImpl : NotificationTopicManager {
    private val TAG = "NotificationTopicManager.iOS"

    override suspend fun subscribeToTopic(topic: String) {
        Logger.w("iOS push topic subscription not yet implemented - subscribeToTopic($topic)", TAG)
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        Logger.w("iOS push topic unsubscription not yet implemented - unsubscribeFromTopic($topic)", TAG)
    }

    override suspend fun updateTopicsState() {
        Logger.w("iOS push topic state update not yet implemented", TAG)
    }
}
```

- [ ] **Step 5: Verify the app compiles for iOS**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL (no TODO() compile errors since TODO() compiles fine - this just verifies no other issues)

- [ ] **Step 6: Commit**

```bash
git add composeApp/src/iosMain/kotlin/firebase/FirebaseAuthDataSource.ios.kt \
       composeApp/src/iosMain/kotlin/firebase/FirebaseFirestoreDataSource.ios.kt \
       composeApp/src/iosMain/kotlin/auth/GoogleAuthUiProvider.ios.kt \
       composeApp/src/iosMain/kotlin/notifications/NotificationTopicManagerImpl.kt
git commit -m "fix(ios): replace TODO() crashes with safe stubs for all iOS platform implementations"
```

---

## Phase 2: Firebase CocoaPods Setup

### Task 2: Configure CocoaPods for Firebase iOS SDK

The Kotlin/Native CocoaPods plugin generates cinterop bindings automatically, allowing Kotlin code to call Firebase ObjC APIs directly. This replaces the current SPM-based Firebase setup.

**Files:**
- Modify: `composeApp/build.gradle.kts`

- [ ] **Step 1: Add CocoaPods plugin and configure Firebase pods in build.gradle.kts**

Add the cocoapods plugin to the plugins block:

```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.kotlinxSerialization)
    kotlin("native.cocoapods")
}
```

Add the cocoapods configuration inside the `kotlin { }` block, after the `val xcf = XCFramework(xcframeworkName)` line:

```kotlin
cocoapods {
    summary = "Cambridge Dictionary shared module"
    homepage = "https://github.com/xaenox/cambridge-dictionary"
    version = "1.4.1"
    ios.deploymentTarget = "16.0"
    podfile = project.file("../iosApp/Podfile")
    framework {
        baseName = "ComposeApp"
        isStatic = true
    }

    // Firebase pods
    pod("FirebaseAuth") {
        version = "~> 11.2"
        extraOpts += listOf("-compiler-option", "-fmodules")
    }
    pod("FirebaseFirestore") {
        version = "~> 11.2"
        extraOpts += listOf("-compiler-option", "-fmodules")
    }
    pod("FirebaseAnalytics") {
        version = "~> 11.2"
        extraOpts += listOf("-compiler-option", "-fmodules")
    }
    pod("FirebaseCrashlytics") {
        version = "~> 11.2"
        extraOpts += listOf("-compiler-option", "-fmodules")
    }
    pod("FirebaseMessaging") {
        version = "~> 11.2"
        extraOpts += listOf("-compiler-option", "-fmodules")
    }
    pod("FirebaseRemoteConfig") {
        version = "~> 11.2"
        extraOpts += listOf("-compiler-option", "-fmodules")
    }
}
```

**IMPORTANT:** When adding CocoaPods, the existing XCFramework configuration (`listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { ... }`) should be REMOVED because the CocoaPods plugin manages the framework configuration. Remove the `listOf(iosX64()...` block and the `val xcf = XCFramework(xcframeworkName)` line.

- [ ] **Step 2: Create Podfile for the iOS app**

Create file `iosApp/Podfile`:

```ruby
platform :ios, '16.0'

target 'iosApp' do
  use_frameworks!
  pod 'ComposeApp', :path => '../composeApp'
end

post_install do |installer|
  installer.pods_project.targets.each do |target|
    target.build_configurations.each do |config|
      config.build_settings['IPHONEOS_DEPLOYMENT_TARGET'] = '16.0'
    end
  end
end
```

- [ ] **Step 3: Remove Firebase SPM packages from Xcode project**

This must be done in Xcode: Open `iosApp/iosApp.xcodeproj`, go to project settings > Package Dependencies, and remove the `firebase-ios-sdk` SPM package. CocoaPods will now manage Firebase.

- [ ] **Step 4: Run pod install**

Run: `cd iosApp && pod install`
Expected: Pods installed successfully, `iosApp.xcworkspace` created

**IMPORTANT:** From now on, always open `iosApp.xcworkspace` (not `.xcodeproj`).

- [ ] **Step 5: Verify Gradle sync with CocoaPods**

Run: `./gradlew composeApp:podInstall`
Expected: BUILD SUCCESSFUL - cinterop bindings generated

- [ ] **Step 6: Verify the project compiles with CocoaPods**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add composeApp/build.gradle.kts iosApp/Podfile
git commit -m "feat(ios): configure CocoaPods with Firebase pods for Kotlin/Native cinterop"
```

---

## Phase 3: Firebase Auth Implementation

### Task 3: Implement FirebaseAuthDataSource for iOS

Uses Firebase iOS SDK via cinterop bindings generated by CocoaPods plugin.

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/firebase/FirebaseAuthDataSource.ios.kt`

- [ ] **Step 1: Implement FirebaseAuthDataSource with Firebase iOS SDK**

```kotlin
package firebase

import cocoapods.FirebaseAuth.FIRAuth
import cocoapods.FirebaseAuth.FIRAuthDataResult
import cocoapods.FirebaseAuth.FIROAuthProvider
import cocoapods.FirebaseAuth.FIRGoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import utils.Logger
import kotlin.coroutines.resume

actual class FirebaseAuthDataSource {
    private val TAG = "FirebaseAuthDataSource.iOS"
    private val auth = FIRAuth.auth()

    actual fun getUser(): User? {
        val firebaseUser = auth.currentUser ?: return null
        return User(
            id = firebaseUser.uid,
            name = firebaseUser.displayName ?: "",
            email = firebaseUser.email ?: "",
            avatarURL = firebaseUser.photoURL?.absoluteString
        )
    }

    actual suspend fun logout() {
        try {
            auth.signOut(null)
        } catch (e: Exception) {
            Logger.e(TAG, "Error signing out: ${e.message}", e)
        }
    }

    actual suspend fun signInWithGoogle(
        idToken: String?,
        accessToken: String?
    ): Result<User> = suspendCancellableCoroutine { continuation ->
        val credential = FIRGoogleAuthProvider.credentialWithIDToken(
            idToken ?: "",
            accessToken = accessToken ?: ""
        )
        auth.signInWithCredential(credential) { result: FIRAuthDataResult?, error: NSError? ->
            if (error != null) {
                continuation.resume(Result.failure(Exception(error.localizedDescription)))
            } else {
                val user = result?.user
                if (user != null) {
                    continuation.resume(Result.success(User(
                        id = user.uid,
                        name = user.displayName ?: "",
                        email = user.email ?: "",
                        avatarURL = user.photoURL?.absoluteString
                    )))
                } else {
                    continuation.resume(Result.failure(AuthError("Google auth failed")))
                }
            }
        }
    }

    actual suspend fun signInWithApple(): Result<User> = suspendCancellableCoroutine { continuation ->
        val provider = FIROAuthProvider.providerWithProviderID("apple.com")
        provider.scopes = listOf("email", "name")

        provider.getCredentialWithUIDelegate(null) { credential, error ->
            if (error != null) {
                continuation.resume(Result.failure(Exception(error.localizedDescription)))
                return@getCredentialWithUIDelegate
            }
            if (credential == null) {
                continuation.resume(Result.failure(AuthError("Apple credential is null")))
                return@getCredentialWithUIDelegate
            }
            auth.signInWithCredential(credential) { result, signInError ->
                if (signInError != null) {
                    continuation.resume(Result.failure(Exception(signInError.localizedDescription)))
                } else {
                    val user = result?.user
                    if (user != null) {
                        continuation.resume(Result.success(User(
                            id = user.uid,
                            name = user.displayName ?: "",
                            email = user.email ?: "",
                            avatarURL = user.photoURL?.absoluteString
                        )))
                    } else {
                        continuation.resume(Result.failure(AuthError("Apple auth failed")))
                    }
                }
            }
        }
    }

    actual suspend fun signInWithLoginPassword(
        email: String,
        password: String
    ): Result<User> = suspendCancellableCoroutine { continuation ->
        auth.signInWithEmail(email, password = password) { result, error ->
            if (error != null) {
                continuation.resume(Result.failure(Exception(error.localizedDescription)))
            } else {
                continuation.resume(result.toUserResult())
            }
        }
    }

    actual suspend fun signUpWithLoginPassword(
        email: String,
        password: String
    ): Result<User> = suspendCancellableCoroutine { continuation ->
        auth.createUserWithEmail(email, password = password) { result, error ->
            if (error != null) {
                continuation.resume(Result.failure(Exception(error.localizedDescription)))
            } else {
                continuation.resume(result.toUserResult())
            }
        }
    }

    actual suspend fun resetPassword(email: String) {
        suspendCancellableCoroutine { continuation ->
            auth.sendPasswordResetWithEmail(email) { error ->
                if (error != null) {
                    Logger.e(TAG, "Password reset failed: ${error.localizedDescription}")
                }
                continuation.resume(Unit)
            }
        }
    }

    actual suspend fun deleteMe() {
        suspendCancellableCoroutine { continuation ->
            auth.currentUser?.deleteWithCompletion { error ->
                if (error != null) {
                    Logger.e(TAG, "Delete account failed: ${error.localizedDescription}")
                }
                continuation.resume(Unit)
            } ?: continuation.resume(Unit)
        }
    }

    private fun FIRAuthDataResult?.toUserResult(): Result<User> {
        val user = this?.user ?: return Result.failure(AuthError("Auth failed"))
        return Result.success(User(
            id = user.uid,
            name = user.displayName ?: "",
            email = user.email ?: "",
            avatarURL = user.photoURL?.absoluteString
        ))
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

> **Note:** The exact cinterop class names (e.g., `FIRAuth`, `FIRGoogleAuthProvider`, `FIROAuthProvider`) come from the CocoaPods-generated bindings. If they differ, check the generated files in `build/cocoapods/synthetic/` to find correct names.

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/iosMain/kotlin/firebase/FirebaseAuthDataSource.ios.kt
git commit -m "feat(ios): implement Firebase Auth with email/password, Google, and Apple Sign-In"
```

### Task 4: Implement GoogleAuthUiProvider for iOS

Uses Google Sign-In flow via Firebase Auth's Google provider. On iOS, this is typically handled via `GIDSignIn` SDK or through Firebase's built-in OAuth flow.

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/auth/GoogleAuthUiProvider.ios.kt`

- [ ] **Step 1: Implement GoogleAuthUiProvider using Firebase OAuthProvider**

For iOS, Google Sign-In can be done through Firebase's OAuth flow which handles the UI automatically:

```kotlin
package auth

import cocoapods.FirebaseAuth.FIRAuth
import cocoapods.FirebaseAuth.FIROAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import utils.Logger
import kotlin.coroutines.resume

actual class GoogleAuthUiProvider {

    actual suspend fun signIn(): Result<GoogleSignInData> = suspendCancellableCoroutine { continuation ->
        val provider = FIROAuthProvider.providerWithProviderID("google.com")
        provider.scopes = listOf("email", "profile")

        provider.getCredentialWithUIDelegate(null) { credential, error ->
            if (error != null) {
                Logger.e("GoogleAuthUiProvider.iOS", "Google Sign-In failed: ${error.localizedDescription}")
                continuation.resume(Result.failure(Exception(error.localizedDescription)))
                return@getCredentialWithUIDelegate
            }

            if (credential == null) {
                continuation.resume(Result.failure(Exception("Google credential is null")))
                return@getCredentialWithUIDelegate
            }

            // Sign in with Firebase using the Google credential
            FIRAuth.auth().signInWithCredential(credential) { result, signInError ->
                if (signInError != null) {
                    continuation.resume(Result.failure(Exception(signInError.localizedDescription)))
                } else {
                    val user = result?.user
                    if (user != null) {
                        // Return the ID token from the Firebase user
                        user.getIDTokenWithCompletion { token, tokenError ->
                            if (token != null) {
                                continuation.resume(Result.success(GoogleSignInData(idToken = token)))
                            } else {
                                continuation.resume(Result.failure(
                                    Exception(tokenError?.localizedDescription ?: "Failed to get ID token")
                                ))
                            }
                        }
                    } else {
                        continuation.resume(Result.failure(Exception("Google sign-in failed")))
                    }
                }
            }
        }
    }
}
```

> **Alternative approach:** If you prefer the native Google Sign-In SDK flow (richer UI, one-tap), add `pod 'GoogleSignIn'` to CocoaPods and use `GIDSignIn` API instead. The above OAuth approach is simpler and requires no additional SDK.

- [ ] **Step 2: Verify compilation**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/iosMain/kotlin/auth/GoogleAuthUiProvider.ios.kt
git commit -m "feat(ios): implement Google Sign-In via Firebase OAuth provider"
```

---

## Phase 4: Firebase Firestore Implementation

### Task 5: Implement FirebaseFirestoreDataSource for iOS

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/firebase/FirebaseFirestoreDataSource.ios.kt`

- [ ] **Step 1: Implement Firestore CRUD operations**

```kotlin
package firebase

import cocoapods.FirebaseFirestore.FIRFieldValue
import cocoapods.FirebaseFirestore.FIRFirestore
import cocoapods.FirebaseFirestore.FIRSetOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import utils.Logger
import kotlin.coroutines.resume

actual class FirebaseFirestoreDataSource {
    private val TAG = "FirebaseFirestoreDataSource.iOS"
    private val firestore = FIRFirestore.firestore()

    actual suspend fun add(collection: String, document: String, data: Any) {
        suspendCancellableCoroutine { continuation ->
            val docData = when (data) {
                is Map<*, *> -> data as Map<Any?, *>
                else -> mapOf("data" to data)
            }
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .setData(docData) { error ->
                    if (error != null) {
                        Logger.e(TAG, "add failed: ${error.localizedDescription}")
                    }
                    continuation.resume(Unit)
                }
        }
    }

    actual suspend fun update(collection: String, document: String, data: Map<String, Any>) {
        suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .updateData(data) { error ->
                    if (error != null) {
                        Logger.e(TAG, "update failed: ${error.localizedDescription}")
                    }
                    continuation.resume(Unit)
                }
        }
    }

    actual suspend fun get(collection: String): Any? = suspendCancellableCoroutine { continuation ->
        firestore.collectionWithPath(collection)
            .getDocumentsWithCompletion { snapshot, error ->
                if (error != null) {
                    Logger.e(TAG, "get failed: ${error.localizedDescription}")
                    continuation.resume(null)
                } else {
                    continuation.resume(snapshot)
                }
            }
    }

    actual suspend fun exists(collection: String, document: String): Boolean =
        suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .getDocumentWithCompletion { snapshot, error ->
                    if (error != null) {
                        Logger.e(TAG, "exists check failed: ${error.localizedDescription}")
                        continuation.resume(false)
                    } else {
                        continuation.resume(snapshot?.exists == true)
                    }
                }
        }

    actual suspend fun delete(collection: String) {
        suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .getDocumentsWithCompletion { snapshot, error ->
                    if (error != null || snapshot == null) {
                        continuation.resume(Unit)
                        return@getDocumentsWithCompletion
                    }
                    val documents = snapshot.documents
                    if (documents.isEmpty()) {
                        continuation.resume(Unit)
                        return@getDocumentsWithCompletion
                    }
                    var remaining = documents.size
                    documents.forEach { doc ->
                        doc.reference.deleteDocumentWithCompletion { _ ->
                            remaining--
                            if (remaining == 0) {
                                continuation.resume(Unit)
                            }
                        }
                    }
                }
        }
    }

    actual suspend fun setWithMerge(collection: String, document: String, data: Map<String, Any>) {
        suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .setData(data, merge = true) { error ->
                    if (error != null) {
                        Logger.e(TAG, "setWithMerge failed: ${error.localizedDescription}")
                    }
                    continuation.resume(Unit)
                }
        }
    }

    actual suspend fun removeFields(collection: String, document: String, fields: List<String>) {
        suspendCancellableCoroutine { continuation ->
            val updates = fields.associateWith { FIRFieldValue.fieldValueForDelete() }
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .updateData(updates) { error ->
                    if (error != null) {
                        Logger.e(TAG, "removeFields failed: ${error.localizedDescription}")
                    }
                    continuation.resume(Unit)
                }
        }
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/iosMain/kotlin/firebase/FirebaseFirestoreDataSource.ios.kt
git commit -m "feat(ios): implement Firebase Firestore CRUD operations"
```

---

## Phase 5: Notifications

### Task 6: Implement NotificationPermissionHandler for iOS

**Files:**
- Create: `composeApp/src/iosMain/kotlin/notifications/NotificationPermissionHandlerImpl.kt`

- [ ] **Step 1: Create iOS notification permission handler**

```kotlin
package notifications

import com.arkivanov.decompose.value.MutableValue
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNUserNotificationCenter
import utils.Logger
import kotlin.coroutines.resume

class NotificationPermissionHandlerImpl : NotificationPermissionHandler {
    private val TAG = "NotificationPermissionHandler.iOS"

    override val permissionState: MutableValue<PermissionState> =
        MutableValue(PermissionState.NotRequested)

    override fun areNotificationsPermissionGranted(): Boolean {
        return permissionState.value is PermissionState.Granted
    }

    override suspend fun requestPermission() {
        if (permissionState.value is PermissionState.Granted ||
            permissionState.value is PermissionState.DeniedPermanently) {
            return
        }

        val granted = suspendCancellableCoroutine { continuation ->
            val center = UNUserNotificationCenter.currentNotificationCenter()
            val options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
            center.requestAuthorizationWithOptions(options) { granted, error ->
                if (error != null) {
                    Logger.e(TAG, "Permission request error: ${error.localizedDescription}")
                }
                continuation.resume(granted)
            }
        }

        permissionState.value = if (granted) {
            // Register for remote notifications on main thread
            platform.darwin.dispatch_async(platform.darwin.dispatch_get_main_queue()) {
                UIApplication.sharedApplication.registerForRemoteNotifications()
            }
            PermissionState.Granted
        } else {
            PermissionState.DeniedPermanently
        }
    }

    override suspend fun openAppSettings() {
        val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
        if (settingsUrl != null) {
            UIApplication.sharedApplication.openURL(settingsUrl)
        }
    }

    override suspend fun checkNotificationPermission() {
        suspendCancellableCoroutine { continuation ->
            UNUserNotificationCenter.currentNotificationCenter()
                .getNotificationSettingsWithCompletionHandler { settings ->
                    val state = when (settings?.authorizationStatus) {
                        UNAuthorizationStatusAuthorized -> PermissionState.Granted
                        UNAuthorizationStatusDenied -> PermissionState.DeniedPermanently
                        UNAuthorizationStatusNotDetermined -> PermissionState.NotRequested
                        else -> PermissionState.NotRequested
                    }
                    permissionState.value = state
                    continuation.resume(Unit)
                }
        }
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/iosMain/kotlin/notifications/NotificationPermissionHandlerImpl.kt
git commit -m "feat(ios): implement notification permission handler with UNUserNotificationCenter"
```

### Task 7: Implement FCM Token Manager and Topic Manager for iOS

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/notifications/FCMTokenManagerImpl.kt`
- Modify: `composeApp/src/iosMain/kotlin/notifications/NotificationTopicManagerImpl.kt`

- [ ] **Step 1: Implement real FCMTokenManager with Firebase Messaging**

```kotlin
package notifications

import cocoapods.FirebaseMessaging.FIRMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import utils.Logger
import kotlin.coroutines.resume

class FCMTokenManagerImpl : FCMTokenManager {
    private val TAG = "FCMTokenManager.iOS"
    private var cachedToken: String? = null

    override suspend fun getToken(): String = suspendCancellableCoroutine { continuation ->
        FIRMessaging.messaging().tokenWithCompletion { token, error ->
            if (error != null) {
                Logger.e(TAG, "Failed to get FCM token: ${error.localizedDescription}")
                continuation.resume(cachedToken ?: "")
            } else {
                val tokenValue = token ?: ""
                cachedToken = tokenValue
                continuation.resume(tokenValue)
            }
        }
    }

    override suspend fun deleteToken() {
        suspendCancellableCoroutine { continuation ->
            FIRMessaging.messaging().deleteTokenWithCompletion { error ->
                if (error != null) {
                    Logger.e(TAG, "Failed to delete FCM token: ${error.localizedDescription}")
                }
                cachedToken = null
                continuation.resume(Unit)
            }
        }
    }

    override suspend fun saveTokenLocally(token: String) {
        cachedToken = token
    }

    override suspend fun getCachedToken(): String? {
        return cachedToken
    }
}
```

- [ ] **Step 2: Implement real NotificationTopicManager with Firebase Messaging**

```kotlin
package notifications

import cocoapods.FirebaseMessaging.FIRMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import settings.NotificationPreferences
import utils.Logger
import kotlin.coroutines.resume

class NotificationTopicManagerImpl(
    private val notificationPrefs: NotificationPreferences
) : NotificationTopicManager {
    private val TAG = "NotificationTopicManager.iOS"

    override suspend fun subscribeToTopic(topic: String) {
        suspendCancellableCoroutine { continuation ->
            FIRMessaging.messaging().subscribeToTopic(topic) { error ->
                if (error != null) {
                    Logger.e(TAG, "Subscribe to $topic failed: ${error.localizedDescription}")
                }
                continuation.resume(Unit)
            }
        }
    }

    override suspend fun unsubscribeFromTopic(topic: String) {
        suspendCancellableCoroutine { continuation ->
            FIRMessaging.messaging().unsubscribeFromTopic(topic) { error ->
                if (error != null) {
                    Logger.e(TAG, "Unsubscribe from $topic failed: ${error.localizedDescription}")
                }
                continuation.resume(Unit)
            }
        }
    }

    override suspend fun updateTopicsState() {
        if (notificationPrefs.wordOfTheWeekEnabled) {
            subscribeToTopic(NotificationTopicProvider.TOPIC_WORD_OF_THE_WEEK)
        } else {
            unsubscribeFromTopic(NotificationTopicProvider.TOPIC_WORD_OF_THE_WEEK)
        }
        if (notificationPrefs.newFeaturesEnabled) {
            subscribeToTopic(NotificationTopicProvider.TOPIC_NEW_FEATURES)
        } else {
            unsubscribeFromTopic(NotificationTopicProvider.TOPIC_NEW_FEATURES)
        }
    }
}
```

- [ ] **Step 3: Verify compilation**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add composeApp/src/iosMain/kotlin/notifications/FCMTokenManagerImpl.kt \
       composeApp/src/iosMain/kotlin/notifications/NotificationTopicManagerImpl.kt
git commit -m "feat(ios): implement FCM token manager and notification topic manager"
```

### Task 8: Implement NotificationManager for iOS (local notifications)

**Files:**
- Create: `composeApp/src/iosMain/kotlin/notifications/NotificationManagerImpl.kt`

- [ ] **Step 1: Create iOS local notification manager**

```kotlin
package notifications

import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.Foundation.NSUUID
import utils.Logger

class NotificationManagerImpl : NotificationManager {
    private val TAG = "NotificationManager.iOS"
    private val notificationCenter = UNUserNotificationCenter.currentNotificationCenter()

    override fun showWordOfTheDayNotification(word: String, definition: String) {
        showNotification(
            title = "Word of the Day: $word",
            body = definition,
            identifier = "word_of_the_day"
        )
    }

    override fun showNewFeatureNotification(title: String, content: String) {
        showNotification(
            title = title,
            body = content,
            identifier = "new_feature"
        )
    }

    override fun showWeeklyDigestNotification(title: String, content: String) {
        showNotification(
            title = title,
            body = content,
            identifier = "weekly_digest"
        )
    }

    private fun showNotification(title: String, body: String, identifier: String) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
            setSound(UNNotificationSound.defaultSound())
        }

        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = "${identifier}_${NSUUID().UUIDString}",
            content = content,
            trigger = null // Deliver immediately
        )

        notificationCenter.addNotificationRequest(request) { error ->
            if (error != null) {
                Logger.e(TAG, "Failed to show notification: ${error.localizedDescription}")
            }
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add composeApp/src/iosMain/kotlin/notifications/NotificationManagerImpl.kt
git commit -m "feat(ios): implement local notification manager with UNUserNotificationCenter"
```

---

## Phase 6: Analytics

### Task 9: Implement Firebase Analytics for iOS

**Files:**
- Create: `composeApp/src/iosMain/kotlin/analytics/FirebaseAnalyticsIOS.kt`

- [ ] **Step 1: Create iOS Firebase Analytics tracker**

```kotlin
package analytics

import cocoapods.FirebaseAnalytics.FIRAnalytics
import utils.Logger

class FirebaseAnalyticsIOS : AnalyticsTracker {
    private val TAG = "FirebaseAnalytics.iOS"

    override suspend fun initialize(apiKey: String) {
        // Firebase Analytics is auto-initialized via GoogleService-Info.plist
        Logger.d(TAG, "Firebase Analytics initialized")
    }

    override fun logEvent(eventName: String) {
        FIRAnalytics.logEventWithName(eventName, parameters = null)
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        FIRAnalytics.logEventWithName(eventName, parameters = properties)
    }

    override fun setUserId(userId: String?) {
        FIRAnalytics.setUserID(userId)
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        properties.forEach { (key, value) ->
            FIRAnalytics.setUserPropertyString(value.toString(), forName = key)
        }
    }

    override fun flush() {
        // Firebase Analytics auto-dispatches events
        Logger.d(TAG, "Firebase Analytics doesn't support explicit flush")
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add composeApp/src/iosMain/kotlin/analytics/FirebaseAnalyticsIOS.kt
git commit -m "feat(ios): implement Firebase Analytics tracker"
```

### Task 10: Upgrade Amplitude Analytics to real SDK

**Files:**
- Modify: `composeApp/build.gradle.kts` (add Amplitude pod)
- Modify: `composeApp/src/iosMain/kotlin/analytics/AmplitudeAnalyticsIOS.kt`

- [ ] **Step 1: Add Amplitude pod to build.gradle.kts**

Inside the `cocoapods { }` block, add:

```kotlin
pod("AmplitudeSwift") {
    version = "~> 1.0"
    extraOpts += listOf("-compiler-option", "-fmodules")
}
```

- [ ] **Step 2: Update AmplitudeAnalyticsIOS to use real SDK**

```kotlin
package analytics

import cocoapods.AmplitudeSwift.Amplitude
import cocoapods.AmplitudeSwift.Configuration
import utils.Logger

class AmplitudeAnalyticsIOS(
    private val deviceIdProvider: DeviceIdProvider
) : AmplitudeAnalytics {
    private val TAG = "AmplitudeAnalytics.iOS"
    private var amplitude: Amplitude? = null

    override suspend fun initialize(apiKey: String) {
        try {
            val config = Configuration(apiKey = apiKey)
            // Configure for EU server zone if needed
            amplitude = Amplitude(configuration = config)
            Logger.d(TAG, "Amplitude initialized with API key")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to initialize Amplitude: ${e.message}", e)
        }
    }

    override fun logEvent(eventName: String) {
        try {
            amplitude?.track(eventType = eventName)
            Logger.d(TAG, "Event: $eventName")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to log event: $eventName", e)
        }
    }

    override fun logEvent(eventName: String, properties: Map<String, Any>) {
        try {
            amplitude?.track(eventType = eventName, eventProperties = properties)
            Logger.d(TAG, "Event: $eventName, Properties: $properties")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to log event: $eventName with properties", e)
        }
    }

    override fun setUserId(userId: String?) {
        try {
            amplitude?.setUserId(userId ?: "")
            Logger.d(TAG, "User ID set: $userId")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to set user ID", e)
        }
    }

    override fun setUserProperties(properties: Map<String, Any>) {
        try {
            val identify = amplitude?.identify()
            properties.forEach { (key, value) ->
                identify?.set(property = key, value = value.toString())
            }
            Logger.d(TAG, "User properties set: $properties")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to set user properties", e)
        }
    }

    override fun flush() {
        try {
            amplitude?.flush()
            Logger.d(TAG, "Events flushed")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to flush events", e)
        }
    }
}
```

> **Note:** The exact Amplitude Swift SDK API via cinterop may differ. If the CocoaPods cinterop for AmplitudeSwift proves problematic (Swift-only APIs), fall back to using Amplitude's HTTP API directly via Ktor or keep the NSLog stub for initial launch.

- [ ] **Step 3: Verify compilation and commit**

Run: `./gradlew composeApp:compileKotlinIosSimulatorArm64`

```bash
git add composeApp/build.gradle.kts \
       composeApp/src/iosMain/kotlin/analytics/AmplitudeAnalyticsIOS.kt
git commit -m "feat(ios): integrate Amplitude Swift SDK for real analytics tracking"
```

---

## Phase 7: Remote Config & Error Tracking

### Task 11: Implement Firebase Remote Config for iOS

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/remoteconfig/IOSRemoteConfig.kt`
- Modify: `composeApp/src/iosMain/kotlin/remoteconfig/RemoteConfigFactory.kt`

- [ ] **Step 1: Replace stub with real Firebase Remote Config**

```kotlin
package remoteconfig

import cocoapods.FirebaseRemoteConfig.FIRRemoteConfig
import cocoapods.FirebaseRemoteConfig.FIRRemoteConfigSettings
import cocoapods.FirebaseRemoteConfig.FIRRemoteConfigSource
import utils.Logger

class IOSRemoteConfigImpl : RemoteConfig {
    private val TAG = "FirebaseRemoteConfig.iOS"
    private val remoteConfig = FIRRemoteConfig.remoteConfig()

    override fun initialize() {
        try {
            val defaults = mapOf<Any?, Any>(
                RemoteConfig.KEY_AD_MOB_ENABLED to false,
                "force_update_enabled" to false,
                "last_version" to "1.0",
                "min_required_version" to "1.0",
                "update_title" to "Update Required",
                "update_message" to "A new version of the app is available. Please update to continue using the app.",
                "update_button_text" to "Update Now"
            )
            remoteConfig.setDefaults(defaults)

            val settings = FIRRemoteConfigSettings()
            settings.minimumFetchInterval = 3600.0 // 1 hour in production
            remoteConfig.configSettings = settings

            Logger.d(TAG, "Firebase Remote Config initialized")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to initialize Remote Config: ${e.message}", e)
        }
    }

    override fun fetchAndActivate(callback: (Boolean) -> Unit) {
        try {
            remoteConfig.fetchAndActivateWithCompletionHandler { status, error ->
                if (error != null) {
                    Logger.e(TAG, "Fetch failed: ${error.localizedDescription}")
                    callback(false)
                } else {
                    Logger.d(TAG, "Remote config fetched and activated")
                    callback(true)
                }
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error fetching remote config: ${e.message}", e)
            callback(false)
        }
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return try {
            val value = remoteConfig.configValueForKey(key)
            if (value.source == FIRRemoteConfigSource.FIRRemoteConfigSourceStatic) {
                defaultValue
            } else {
                value.boolValue
            }
        } catch (e: Exception) {
            defaultValue
        }
    }

    override fun getString(key: String, defaultValue: String): String {
        return try {
            val value = remoteConfig.configValueForKey(key)
            if (value.source == FIRRemoteConfigSource.FIRRemoteConfigSourceStatic) {
                defaultValue
            } else {
                value.stringValue ?: defaultValue
            }
        } catch (e: Exception) {
            defaultValue
        }
    }

    override fun getLong(key: String, defaultValue: Long): Long {
        return try {
            val value = remoteConfig.configValueForKey(key)
            if (value.source == FIRRemoteConfigSource.FIRRemoteConfigSourceStatic) {
                defaultValue
            } else {
                value.numberValue?.longValue ?: defaultValue
            }
        } catch (e: Exception) {
            defaultValue
        }
    }

    override fun getDouble(key: String, defaultValue: Double): Double {
        return try {
            val value = remoteConfig.configValueForKey(key)
            if (value.source == FIRRemoteConfigSource.FIRRemoteConfigSourceStatic) {
                defaultValue
            } else {
                value.numberValue?.doubleValue ?: defaultValue
            }
        } catch (e: Exception) {
            defaultValue
        }
    }

    override fun isAdMobEnabled(): Boolean {
        return getBoolean(RemoteConfig.KEY_AD_MOB_ENABLED, false)
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add composeApp/src/iosMain/kotlin/remoteconfig/IOSRemoteConfig.kt
git commit -m "feat(ios): implement Firebase Remote Config with real SDK"
```

### Task 12: Implement Crashlytics Error Tracking for iOS

**Files:**
- Create: `composeApp/src/iosMain/kotlin/error/domain/ErrorTrackerIOS.kt`
- Modify: `composeApp/src/iosMain/kotlin/error/di/ErrorDI.ios.kt`

- [ ] **Step 1: Create iOS error tracker with Crashlytics**

```kotlin
package error.domain

import analytics.DeviceIdProvider
import analytics.UserIdConsumer
import cocoapods.FirebaseCrashlytics.FIRCrashlytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import platform.Foundation.NSError
import platform.Foundation.NSLocalizedDescriptionKey
import utils.Logger
import utils.safeLaunch

class ErrorTrackerIOS(
    private val deviceIdProvider: DeviceIdProvider
) : ErrorTracker, UserIdConsumer {
    private val TAG = "ErrorTrackerIOS"
    private val crashlytics = FIRCrashlytics.crashlytics()
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        coroutineScope.safeLaunch(onException = {
            Logger.e(TAG, "Failed to set device ID: ${it.message}", it)
        }) {
            crashlytics.setUserID(deviceIdProvider.getDeviceId())
        }
    }

    override fun trackError(tag: String?, error: Throwable) {
        crashlytics.setCustomValue(tag ?: TAG, forKey = "error_source")
        val nsError = NSError(
            domain = tag ?: TAG,
            code = 0,
            userInfo = mapOf(NSLocalizedDescriptionKey to (error.message ?: "Unknown error"))
        )
        crashlytics.recordError(nsError)
    }

    override fun setUserId(userId: String?) {
        if (userId == null) {
            coroutineScope.safeLaunch(onException = {
                Logger.e(TAG, "Failed to reset user ID: ${it.message}", it)
            }) {
                crashlytics.setUserID(deviceIdProvider.getDeviceId())
            }
        } else {
            crashlytics.setUserID(userId)
        }
    }
}
```

- [ ] **Step 2: Update ErrorDI.ios.kt to use Crashlytics tracker**

```kotlin
package error.di

import analytics.UserIdConsumer
import error.domain.ErrorTracker
import error.domain.ErrorTrackerIOS
import org.koin.core.module.Module
import org.koin.dsl.binds
import org.koin.dsl.module

actual val errorPlatformModule: Module = module {
    single { ErrorTrackerIOS(get()) }
        .binds(arrayOf(ErrorTracker::class, UserIdConsumer::class))
}
```

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/iosMain/kotlin/error/domain/ErrorTrackerIOS.kt \
       composeApp/src/iosMain/kotlin/error/di/ErrorDI.ios.kt
git commit -m "feat(ios): implement Crashlytics error tracking"
```

---

## Phase 8: iOS App Configuration

### Task 13: Update Info.plist with version and privacy keys

**Files:**
- Modify: `iosApp/iosApp/Info.plist`

- [ ] **Step 1: Update Info.plist**

Update the version and add required privacy description keys:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>CFBundleDevelopmentRegion</key>
    <string>$(DEVELOPMENT_LANGUAGE)</string>
    <key>CFBundleExecutable</key>
    <string>$(EXECUTABLE_NAME)</string>
    <key>CFBundleIdentifier</key>
    <string>$(PRODUCT_BUNDLE_IDENTIFIER)</string>
    <key>CFBundleInfoDictionaryVersion</key>
    <string>6.0</string>
    <key>CFBundleName</key>
    <string>$(PRODUCT_NAME)</string>
    <key>CFBundlePackageType</key>
    <string>$(PRODUCT_BUNDLE_PACKAGE_TYPE)</string>
    <key>CFBundleShortVersionString</key>
    <string>1.4.1</string>
    <key>CFBundleVersion</key>
    <string>1</string>
    <key>LSRequiresIPhoneOS</key>
    <true/>
    <key>CADisableMinimumFrameDurationOnPhone</key>
    <true/>
    <key>UIApplicationSceneManifest</key>
    <dict>
        <key>UIApplicationSupportsMultipleScenes</key>
        <false/>
    </dict>
    <key>UILaunchScreen</key>
    <dict/>
    <key>UIRequiredDeviceCapabilities</key>
    <array>
        <string>arm64</string>
    </array>
    <key>UISupportedInterfaceOrientations</key>
    <array>
        <string>UIInterfaceOrientationPortrait</string>
    </array>
    <key>UISupportedInterfaceOrientations~ipad</key>
    <array>
        <string>UIInterfaceOrientationPortrait</string>
        <string>UIInterfaceOrientationPortraitUpsideDown</string>
        <string>UIInterfaceOrientationLandscapeLeft</string>
        <string>UIInterfaceOrientationLandscapeRight</string>
    </array>
    <key>UIBackgroundModes</key>
    <array>
        <string>remote-notification</string>
    </array>
</dict>
</plist>
```

Key changes:
- `CFBundleShortVersionString` → `1.4.1` (match Android)
- `UIRequiredDeviceCapabilities` → `arm64` (drop armv7 - too old)
- `UISupportedInterfaceOrientations` → Portrait only for iPhone (match Android)
- `UIBackgroundModes` → `remote-notification` (for push notifications)

- [ ] **Step 2: Commit**

```bash
git add iosApp/iosApp/Info.plist
git commit -m "fix(ios): update Info.plist with correct version and push notification background mode"
```

### Task 14: Create Privacy Manifest

Required by Apple since Spring 2024 for App Store submission.

**Files:**
- Create: `iosApp/iosApp/PrivacyInfo.xcprivacy`

- [ ] **Step 1: Create privacy manifest**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>NSPrivacyTracking</key>
    <false/>
    <key>NSPrivacyTrackingDomains</key>
    <array/>
    <key>NSPrivacyCollectedDataTypes</key>
    <array>
        <dict>
            <key>NSPrivacyCollectedDataType</key>
            <string>NSPrivacyCollectedDataTypeEmailAddress</string>
            <key>NSPrivacyCollectedDataTypeLinked</key>
            <true/>
            <key>NSPrivacyCollectedDataTypeTracking</key>
            <false/>
            <key>NSPrivacyCollectedDataTypePurposes</key>
            <array>
                <string>NSPrivacyCollectedDataTypePurposeAppFunctionality</string>
            </array>
        </dict>
        <dict>
            <key>NSPrivacyCollectedDataType</key>
            <string>NSPrivacyCollectedDataTypeDeviceID</string>
            <key>NSPrivacyCollectedDataTypeLinked</key>
            <false/>
            <key>NSPrivacyCollectedDataTypeTracking</key>
            <false/>
            <key>NSPrivacyCollectedDataTypePurposes</key>
            <array>
                <string>NSPrivacyCollectedDataTypePurposeAnalytics</string>
            </array>
        </dict>
        <dict>
            <key>NSPrivacyCollectedDataType</key>
            <string>NSPrivacyCollectedDataTypeCrashData</string>
            <key>NSPrivacyCollectedDataTypeLinked</key>
            <false/>
            <key>NSPrivacyCollectedDataTypeTracking</key>
            <false/>
            <key>NSPrivacyCollectedDataTypePurposes</key>
            <array>
                <string>NSPrivacyCollectedDataTypePurposeAppFunctionality</string>
            </array>
        </dict>
        <dict>
            <key>NSPrivacyCollectedDataType</key>
            <string>NSPrivacyCollectedDataTypeProductInteraction</string>
            <key>NSPrivacyCollectedDataTypeLinked</key>
            <false/>
            <key>NSPrivacyCollectedDataTypeTracking</key>
            <false/>
            <key>NSPrivacyCollectedDataTypePurposes</key>
            <array>
                <string>NSPrivacyCollectedDataTypePurposeAnalytics</string>
            </array>
        </dict>
    </array>
    <key>NSPrivacyAccessedAPITypes</key>
    <array>
        <dict>
            <key>NSPrivacyAccessedAPIType</key>
            <string>NSPrivacyAccessedAPICategoryUserDefaults</string>
            <key>NSPrivacyAccessedAPITypeReasons</key>
            <array>
                <string>CA92.1</string>
            </array>
        </dict>
        <dict>
            <key>NSPrivacyAccessedAPIType</key>
            <string>NSPrivacyAccessedAPICategoryFileTimestamp</string>
            <key>NSPrivacyAccessedAPITypeReasons</key>
            <array>
                <string>C617.1</string>
            </array>
        </dict>
    </array>
</dict>
</plist>
```

> **Important:** Add this file to the Xcode project via Xcode (drag into the iosApp group, check "Copy items if needed").

- [ ] **Step 2: Commit**

```bash
git add iosApp/iosApp/PrivacyInfo.xcprivacy
git commit -m "feat(ios): add privacy manifest for App Store compliance"
```

### Task 15: Update Config.xcconfig and PlatformSettingsHandler

**Files:**
- Modify: `iosApp/Configuration/Config.xcconfig`
- Modify: `composeApp/src/iosMain/kotlin/utils/PlatformSettingsHandler.ios.kt`

- [ ] **Step 1: Update Config.xcconfig**

```
TEAM_ID=49ZT9BXY56
BUNDLE_ID=dev.xaenox.dictionary
APP_NAME=English Dictionary
```

- [ ] **Step 2: Update PlatformSettingsHandler to open iOS Settings**

```kotlin
package utils

import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

actual class PlatformSettingsHandler {
    actual suspend fun openGoogleAccountSettings(): Boolean {
        // On iOS, open the app's settings page in iOS Settings
        val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
        return if (settingsUrl != null && UIApplication.sharedApplication.canOpenURL(settingsUrl)) {
            UIApplication.sharedApplication.openURL(settingsUrl)
            true
        } else {
            false
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add iosApp/Configuration/Config.xcconfig \
       composeApp/src/iosMain/kotlin/utils/PlatformSettingsHandler.ios.kt
git commit -m "fix(ios): configure team ID, app name, and iOS settings handler"
```

### Task 16: Set App Store ID in review and update handlers

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/review/PlatformReviewHandler.kt`
- Modify: `composeApp/src/iosMain/kotlin/update/PlatformUpdateHandler.kt`

- [ ] **Step 1: Update PlatformReviewHandler with real App Store ID**

> **Note:** The actual App Store ID is assigned after creating the app in App Store Connect. Use a placeholder constant that can be easily found and replaced. If the ID is already known, use it directly.

```kotlin
package review

import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIApplication
import platform.Foundation.NSURL

actual class PlatformReviewHandler {

    actual fun requestReview() {
        try {
            SKStoreReviewController.requestReview()
        } catch (e: Exception) {
            openAppStore()
        }
    }

    private fun openAppStore() {
        val appStoreUrl = "https://apps.apple.com/app/id$APP_STORE_ID?action=write-review"
        NSURL.URLWithString(appStoreUrl)?.let { url ->
            if (UIApplication.sharedApplication.canOpenURL(url)) {
                UIApplication.sharedApplication.openURL(url)
            }
        }
    }

    companion object {
        // TODO: Replace with actual App Store ID after creating the app in App Store Connect
        const val APP_STORE_ID = "PENDING_APP_STORE_ID"
    }
}
```

- [ ] **Step 2: Update PlatformUpdateHandler with real App Store ID**

```kotlin
package update

import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import review.PlatformReviewHandler

actual class PlatformUpdateHandler {

    actual fun getCurrentAppVersion(): String {
        val bundle = NSBundle.mainBundle
        return bundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "1.0"
    }

    actual fun openAppStore() {
        val appStoreUrl = "https://apps.apple.com/app/id${PlatformReviewHandler.APP_STORE_ID}"
        NSURL.URLWithString(appStoreUrl)?.let { url ->
            if (UIApplication.sharedApplication.canOpenURL(url)) {
                UIApplication.sharedApplication.openURL(url)
            }
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add composeApp/src/iosMain/kotlin/review/PlatformReviewHandler.kt \
       composeApp/src/iosMain/kotlin/update/PlatformUpdateHandler.kt
git commit -m "fix(ios): configure App Store ID for review and update handlers"
```

---

## Phase 9: DI & Initialization Wiring

### Task 17: Update IosDI.kt with complete dependency wiring

This is the critical task that connects all implementations together.

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/IosDI.kt`

- [ ] **Step 1: Rewrite IosDI.kt with all platform dependencies**

```kotlin
import analytics.AmplitudeAnalyticsIOS
import analytics.AnalyticsFacade
import analytics.AnalyticsPlatform
import analytics.AnalyticsTracker
import analytics.AmplitudeAnalytics
import analytics.ComposedAnalyticsTrackerQualifier
import analytics.FirebaseAnalyticsIOS
import analytics.analyticsModule
import firebase.FirebaseAuthDataSource
import firebase.FirebaseFirestoreDataSource
import notifications.FCMTokenManager
import notifications.FCMTokenManagerImpl
import notifications.NotificationManager
import notifications.NotificationManagerImpl
import notifications.NotificationPermissionHandler
import notifications.NotificationPermissionHandlerImpl
import notifications.NotificationTopicManager
import notifications.NotificationTopicManagerImpl
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.qualifier.qualifier
import org.koin.dsl.binds
import org.koin.dsl.module
import purchases.SubscriptionManager
import remoteconfig.RemoteConfigManager
import search.SearchPreferences
import settings.NotificationPreferences
import utils.ComponentFactory
import utils.MediaController
import utils.PlatformInteractionRepository
import utils.PlatformSettingsHandler
import utils.appKoinModule
import utils.createDataStore
import utils.CachesDataStoreQualifier
import utils.PreferencesDataStoreQualifier
import utils.safeLaunch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import error.domain.ErrorHandler

var koinInstance: Koin? = null
    private set

private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

fun getFactory(): ComponentFactory? = koinInstance?.get()

fun getAnalytics(): AnalyticsTracker? = koinInstance?.get(qualifier = ComposedAnalyticsTrackerQualifier)

val analyticsModuleIOS = module {
    // Amplitude Analytics
    factory(AnalyticsPlatform.Amplitude) { AmplitudeAnalyticsIOS(get()) }
        .binds(arrayOf(AmplitudeAnalytics::class, AnalyticsTracker::class))

    // Firebase Analytics
    factory(AnalyticsPlatform.Firebase) { FirebaseAnalyticsIOS() }
        .binds(arrayOf(AnalyticsTracker::class))
}

val iosModule = module {
    // Platform services
    single<MediaController> { MediaController() }
    single { PlatformInteractionRepository() }
    factory { PlatformSettingsHandler() }

    // DataStore
    single(qualifier = PreferencesDataStoreQualifier) { createDataStore() }
    single(qualifier = CachesDataStoreQualifier) { createDataStore() }

    // Firebase
    single { FirebaseAuthDataSource() }
    single { FirebaseFirestoreDataSource() }

    // Notifications
    single<NotificationPermissionHandler> { NotificationPermissionHandlerImpl() }
    single<NotificationTopicManager> { NotificationTopicManagerImpl(get()) }
    single<NotificationManager> { NotificationManagerImpl() }
    single<FCMTokenManager> { FCMTokenManagerImpl() }

    // Preferences
    single { NotificationPreferences(get()) }
    single { SearchPreferences(get()) }
}

fun initKoin() {
    if (koinInstance != null) return // Prevent double initialization

    startKoin {
        koinInstance = koin
        modules(appKoinModule, iosModule, analyticsModule, analyticsModuleIOS)
    }
}

fun initializeServices() {
    val koin = koinInstance ?: return

    // Initialize Remote Config
    val remoteConfig = koin.get<RemoteConfigManager>()
    remoteConfig.initialize()

    // Initialize Analytics
    val analyticsFacade = koin.get<AnalyticsFacade>()
    val firebase = koin.get<AnalyticsTracker>(AnalyticsPlatform.Firebase)
    val amplitude = koin.get<AnalyticsTracker>(AnalyticsPlatform.Amplitude)

    val errorHandler = koin.get<ErrorHandler>()

    applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
        firebase.initialize("")
        // TODO: Load Amplitude API key from configuration
        amplitude.initialize("") // Amplitude API key should be injected

        analyticsFacade.registerTracker(firebase)
        analyticsFacade.registerTracker(amplitude)
        analyticsFacade.markReady()
    }

    // Initialize subscriptions
    applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
        val subscriptionManager = koin.get<SubscriptionManager>()
        // TODO: Load RevenueCat API key from configuration
        subscriptionManager.initialize("") // RevenueCat iOS API key
    }

    // Initialize push notification topics
    applicationScope.safeLaunch(errorHandler = errorHandler, showError = false) {
        val permissionHandler = koin.get<NotificationPermissionHandler>()
        permissionHandler.checkNotificationPermission()

        val topicManager = koin.get<NotificationTopicManager>()
        topicManager.updateTopicsState()
    }
}
```

> **Note:** API keys (Amplitude, RevenueCat) need to be loaded from a configuration source. Options:
> 1. Hardcode in IosDI.kt (simple but not secure)
> 2. Load from a plist file bundled with the app
> 3. Pass from Swift via MainViewController parameters
> The recommended approach for production is option 2 or 3.

- [ ] **Step 2: Commit**

```bash
git add composeApp/src/iosMain/kotlin/IosDI.kt
git commit -m "feat(ios): wire all iOS dependencies in Koin DI module"
```

### Task 18: Fix MainViewController initialization

**Files:**
- Modify: `composeApp/src/iosMain/kotlin/MainViewController.kt`

- [ ] **Step 1: Fix MainViewController to initialize only once**

```kotlin
import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import root.DefaultRootComponent
import utils.Logger

fun MainViewController(
    lifecycle: LifecycleRegistry
) = ComposeUIViewController {
    // initKoin() is safe to call multiple times (has guard inside)
    // but Logger and services should only be initialized once
    initKoin()
    initializeServices()
    Logger.init(true)

    App(
        DefaultRootComponent(
            DefaultComponentContext(lifecycle = lifecycle),
            getFactory()!!,
            getAnalytics()!!
        )
    )
}
```

- [ ] **Step 2: Commit**

```bash
git add composeApp/src/iosMain/kotlin/MainViewController.kt
git commit -m "fix(ios): ensure Koin and services initialize only once"
```

### Task 19: Update iOSApp.swift with AppDelegate for push notifications

**Files:**
- Modify: `iosApp/iosApp/iOSApp.swift`

- [ ] **Step 1: Add AppDelegate for push notification handling**

```swift
import SwiftUI
import Firebase
import FirebaseMessaging
import UserNotifications

class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate, MessagingDelegate {

    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
        FirebaseApp.configure()

        // Set up push notification delegates
        UNUserNotificationCenter.current().delegate = self
        Messaging.messaging().delegate = self

        return true
    }

    // MARK: - Push Notification Registration

    func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
        Messaging.messaging().apnsToken = deviceToken
    }

    func application(_ application: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: Error) {
        print("Failed to register for remote notifications: \(error.localizedDescription)")
    }

    // MARK: - MessagingDelegate

    func messaging(_ messaging: Messaging, didReceiveRegistrationToken fcmToken: String?) {
        guard let token = fcmToken else { return }
        print("FCM token: \(token)")
        // Token is automatically available to Kotlin via FIRMessaging.messaging().token
    }

    // MARK: - UNUserNotificationCenterDelegate

    func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification, withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void) {
        // Show notification even when app is in foreground
        completionHandler([.banner, .sound, .badge])
    }

    func userNotificationCenter(_ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse, withCompletionHandler completionHandler: @escaping () -> Void) {
        // Handle notification tap
        completionHandler()
    }
}

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate
    private var lifecycle = LifecycleRegistryKt.LifecycleRegistry()

    var body: some Scene {
        WindowGroup {
            ContentView(lifecycle: lifecycle)
        }
    }
}
```

Key changes:
- Added `AppDelegate` with push notification handling
- Used `@UIApplicationDelegateAdaptor` to connect AppDelegate to SwiftUI lifecycle
- Moved `FirebaseApp.configure()` to AppDelegate (standard iOS pattern)
- Added `MessagingDelegate` for FCM token management
- Added `UNUserNotificationCenterDelegate` for foreground notifications

- [ ] **Step 2: Commit**

```bash
git add iosApp/iosApp/iOSApp.swift
git commit -m "feat(ios): add AppDelegate with push notification and FCM support"
```

---

## Phase 10: GoogleService-Info.plist & Final Configuration

### Task 20: Ensure GoogleService-Info.plist is in the correct location

**Files:**
- Move/Create: `iosApp/iosApp/GoogleService-Info.plist`

- [ ] **Step 1: Verify GoogleService-Info.plist exists and is correctly placed**

The file must be at `iosApp/iosApp/GoogleService-Info.plist` and added to the Xcode project's "Copy Bundle Resources" build phase.

If the file is missing:
1. Go to Firebase Console → Project Settings → iOS app
2. Download `GoogleService-Info.plist`
3. Place it at `iosApp/iosApp/GoogleService-Info.plist`
4. In Xcode, add it to the iosApp target

Verify the file contains the correct bundle ID (`dev.xaenox.dictionary`).

- [ ] **Step 2: Add entitlements file for push notifications**

Create `iosApp/iosApp/iosApp.entitlements`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>aps-environment</key>
    <string>development</string>
</dict>
</plist>
```

> **Note:** Change `development` to `production` for App Store builds. This is typically handled by Xcode's build configuration.
> Also enable "Push Notifications" capability in Xcode: Target → Signing & Capabilities → + Capability → Push Notifications.

- [ ] **Step 3: Commit**

```bash
git add iosApp/iosApp/iosApp.entitlements
git commit -m "feat(ios): add push notification entitlements"
```

---

## Phase 11: Build Verification & Testing

### Task 21: Full iOS build verification

- [ ] **Step 1: Clean and build the Kotlin framework**

Run: `./gradlew clean composeApp:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Install CocoaPods dependencies**

Run: `cd iosApp && pod install`
Expected: Pod installation complete

- [ ] **Step 3: Build the iOS app in Xcode**

Open `iosApp/iosApp.xcworkspace` in Xcode.
Select a simulator (e.g., iPhone 15 Pro).
Build: Cmd+B.
Expected: Build Succeeded

- [ ] **Step 4: Run on simulator and test core flows**

Test checklist:
1. App launches without crashes
2. Splash screen → Home screen transition
3. Search for a word → Results display
4. Open word details → Pronunciation plays
5. Add to favorites → Favorites screen shows word
6. Settings screen opens
7. Auth screen opens (Email/Password form visible)
8. Google Sign-In button triggers OAuth flow
9. Apple Sign-In button triggers Apple auth sheet
10. Notification permission prompt appears (onboarding)
11. Settings → Manage Account accessible

- [ ] **Step 5: Test edge cases**

1. App works with no internet connection (graceful error)
2. Back navigation works correctly
3. Keyboard handling doesn't break layout
4. Dark mode / Light mode renders correctly
5. iPad layout (if supported)

- [ ] **Step 6: Commit all remaining changes**

```bash
git add -A
git commit -m "feat(ios): complete iOS launch readiness - full feature parity with Android"
```

---

## Post-Launch Checklist (Manual Steps)

These items require manual action in Xcode or App Store Connect:

### App Store Connect
- [ ] Create app listing in App Store Connect
- [ ] Set app name: "English Dictionary"
- [ ] Set bundle ID: `dev.xaenox.dictionary`
- [ ] Configure pricing (Free with IAP)
- [ ] Upload app icon (1024x1024)
- [ ] Add screenshots for required device sizes
- [ ] Write app description, keywords, subtitle
- [ ] Set privacy policy URL
- [ ] Set support URL
- [ ] Complete App Privacy questionnaire
- [ ] Set content rating
- [ ] Get App Store ID and update `PlatformReviewHandler.APP_STORE_ID`

### Xcode
- [ ] Configure signing with distribution certificate
- [ ] Enable Push Notifications capability
- [ ] Enable Sign in with Apple capability
- [ ] Verify GoogleService-Info.plist is in "Copy Bundle Resources"
- [ ] Verify PrivacyInfo.xcprivacy is in "Copy Bundle Resources"
- [ ] Archive and upload to App Store Connect

### Firebase Console
- [ ] iOS app registered in Firebase project
- [ ] APNs authentication key uploaded for push notifications
- [ ] Crashlytics enabled for iOS

### API Keys
- [ ] Configure RevenueCat iOS API key
- [ ] Configure Amplitude API key for iOS
- [ ] Ensure keys are loaded securely (not hardcoded in source)
