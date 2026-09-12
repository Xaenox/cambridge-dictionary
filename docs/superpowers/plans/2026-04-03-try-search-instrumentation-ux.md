# Try Search Step: Instrumentation, Error Separation, Anti-Freeze UX & Cancellation Fix

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the onboarding Try Search step fully observable in analytics, show users the real error (not "word not found" for network issues), prevent UI freeze on slow networks, and stop false `result_found=false` events on coroutine cancellation.

**Architecture:** Introduce a `SearchErrorType` enum shared between analytics and UI. Wrap the search in `withTimeoutOrNull` for a client-side 20s cap. Add a `SlowSearch` state after 3s. Track 5 new granular events with `attempt_id`/`entry_id` UUIDs. Fix cancellation by catching `CancellationException` before the generic catch block in `performSearch`.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Decompose, Koin, Ktor, kotlinx-datetime, kotlin-uuid

---

## File Map

| File | Action | Responsibility |
|------|--------|---------------|
| `composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepComponent.kt` | Modify | Add error type classification, timeout, slow-search state, attempt/entry IDs, granular analytics |
| `composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepContent.kt` | Modify | Separate error UIs (not_found vs network), add Retry button, slow-search indicator |
| `composeApp/src/commonMain/kotlin/onboarding/OnboardingComponent.kt` | Modify | Track `onboarding_try_search_exit` with `exit_reason` |
| `composeApp/src/commonMain/kotlin/analytics/AnalyticsEvents.kt` | Modify | Add 5 new event tracking methods + new param constants |
| `composeApp/src/commonMain/kotlin/localization/AppStrings.kt` | Modify | Add new string references for error types and slow search |
| `composeApp/src/commonMain/composeResources/values/strings.xml` | Modify | Add English strings |
| `composeApp/src/commonMain/composeResources/values-ru/strings.xml` | Modify | Add Russian strings |
| `composeApp/src/commonMain/composeResources/values-es/strings.xml` | Modify | Add Spanish strings |
| `composeApp/src/commonMain/kotlin/analytics/SPECS.md` | Modify | Document new events and parameters |
| `composeApp/src/commonMain/kotlin/analytics/README.md` | Modify | Add usage examples for new events |

---

## Task 1: Add `SearchErrorType` enum and refactor `SearchState` in TrySearchStepComponent

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepComponent.kt`

- [ ] **Step 1: Add `SearchErrorType` enum and `SlowSearch` state to the interface**

In `TrySearchStepComponent.kt`, replace the current `SearchState` sealed class and add `SearchErrorType` and a `retrySearch()` method:

```kotlin
// Add inside TrySearchStepComponent interface, replacing existing SearchState:

enum class SearchErrorType {
    NOT_FOUND,
    NETWORK,
    TIMEOUT,
    SERVER,
    CANCELLED,
    UNKNOWN;

    val analyticsName: String get() = name.lowercase()
}

sealed class SearchState {
    data object Idle : SearchState()
    data object Loading : SearchState()
    data class SlowSearch(val query: String) : SearchState()
    data class Success(val wordDetails: WordDetails) : SearchState()
    data class Error(val errorType: SearchErrorType, val query: String) : SearchState()
}
```

Also add to the interface:

```kotlin
fun retrySearch()
```

- [ ] **Step 2: Update `DefaultTrySearchStepComponent` fields — add IDs, timeout constants, retry support**

At the top of `DefaultTrySearchStepComponent`, add imports and new fields:

```kotlin
// New imports at file top:
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

// Inside the class, add:
companion object {
    private const val SEARCH_TIMEOUT_MS = 20_000L
    private const val SLOW_SEARCH_THRESHOLD_MS = 3_000L
}

@OptIn(ExperimentalUuidApi::class)
private val entryId: String = Uuid.random().toString()

@OptIn(ExperimentalUuidApi::class)
private var currentAttemptId: String = Uuid.random().toString()

private var retryCount = 0
private var currentSearchJob: Job? = null
private var lastQuery: String = ""
```

Replace `lastSearchedWord` with `lastQuery` (already added above). Update `onContinueClicked()` to use `lastQuery` instead of `lastSearchedWord`.

- [ ] **Step 3: Implement `retrySearch()`**

```kotlin
override fun retrySearch() {
    val query = lastQuery
    if (query.isBlank()) return
    retryCount++
    performSearch(query)
}
```

- [ ] **Step 4: Rewrite `performSearch` with timeout, slow-search indicator, error classification, and cancellation safety**

Replace the entire `performSearch` method:

```kotlin
@OptIn(ExperimentalUuidApi::class)
private fun performSearch(query: String) {
    // Cancel any in-flight search
    currentSearchJob?.cancel()

    currentAttemptId = Uuid.random().toString()
    lastQuery = query
    _searchState.update { TrySearchStepComponent.SearchState.Loading }

    val attemptId = currentAttemptId
    val searchStartTime = Clock.System.now().toEpochMilliseconds()

    // Track request started
    AnalyticsEvents.trackOnboardingTrySearchRequestStarted(
        analytics = analytics,
        attemptId = attemptId,
        entryId = entryId,
        queryLength = query.length,
        method = searchMethod,
        retryCount = retryCount
    )

    // Launch slow-search indicator after threshold
    val slowSearchJob = componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
        delay(SLOW_SEARCH_THRESHOLD_MS)
        // Only show if still loading (not cancelled/completed)
        val currentState = _searchState.value
        if (currentState is TrySearchStepComponent.SearchState.Loading) {
            _searchState.update { TrySearchStepComponent.SearchState.SlowSearch(query) }
        }
    }

    currentSearchJob = componentScope.safeLaunch(errorHandler = errorHandler, showError = false) {
        try {
            val result = withTimeoutOrNull(SEARCH_TIMEOUT_MS) {
                dictionaryRepository.getWordDetails(query)
            }

            slowSearchJob.cancel()
            val latencyMs = Clock.System.now().toEpochMilliseconds() - searchStartTime

            if (result != null) {
                _searchState.update { TrySearchStepComponent.SearchState.Success(result) }
                hasCompletedSearch = true

                AnalyticsEvents.trackOnboardingTrySearchRequestFinished(
                    analytics = analytics,
                    attemptId = attemptId,
                    entryId = entryId,
                    success = true,
                    latencyMs = latencyMs,
                    errorType = null,
                    retryCount = retryCount
                )

                AnalyticsEvents.trackWordSearched(
                    analytics = analytics,
                    word = query,
                    resultFound = true,
                    searchSource = "onboarding_try_search"
                )
            } else {
                // withTimeoutOrNull returned null => timeout
                val errorType = TrySearchStepComponent.SearchErrorType.TIMEOUT
                _searchState.update {
                    TrySearchStepComponent.SearchState.Error(errorType, query)
                }

                AnalyticsEvents.trackOnboardingTrySearchRequestFinished(
                    analytics = analytics,
                    attemptId = attemptId,
                    entryId = entryId,
                    success = false,
                    latencyMs = latencyMs,
                    errorType = errorType.analyticsName,
                    retryCount = retryCount
                )

                AnalyticsEvents.trackOnboardingTrySearchErrorShown(
                    analytics = analytics,
                    attemptId = attemptId,
                    entryId = entryId,
                    errorType = errorType.analyticsName
                )
            }
        } catch (e: CancellationException) {
            slowSearchJob.cancel()
            // Don't track anything — coroutine was cancelled (user navigated away or started new search)
            throw e
        } catch (e: Exception) {
            slowSearchJob.cancel()
            val latencyMs = Clock.System.now().toEpochMilliseconds() - searchStartTime
            val errorType = classifyError(e)

            _searchState.update {
                TrySearchStepComponent.SearchState.Error(errorType, query)
            }

            AnalyticsEvents.trackOnboardingTrySearchRequestFinished(
                analytics = analytics,
                attemptId = attemptId,
                entryId = entryId,
                success = false,
                latencyMs = latencyMs,
                errorType = errorType.analyticsName,
                retryCount = retryCount
            )

            AnalyticsEvents.trackOnboardingTrySearchErrorShown(
                analytics = analytics,
                attemptId = attemptId,
                entryId = entryId,
                errorType = errorType.analyticsName
            )

            // Only track word_searched for not_found (real search result), not for infra errors
            if (errorType == TrySearchStepComponent.SearchErrorType.NOT_FOUND) {
                AnalyticsEvents.trackWordSearched(
                    analytics = analytics,
                    word = query,
                    resultFound = false,
                    searchSource = "onboarding_try_search"
                )
            }
        }
    }
}
```

- [ ] **Step 5: Add `classifyError` helper**

```kotlin
private fun classifyError(e: Exception): TrySearchStepComponent.SearchErrorType {
    return when {
        e is error.domain.DnsResolutionError || e is error.domain.NoInternetError -> 
            TrySearchStepComponent.SearchErrorType.NETWORK
        e is error.domain.NetworkError || e.isNetworkError() || e.isDnsError() -> 
            TrySearchStepComponent.SearchErrorType.NETWORK
        e is error.domain.ApiError -> 
            TrySearchStepComponent.SearchErrorType.SERVER
        else -> TrySearchStepComponent.SearchErrorType.NOT_FOUND
    }
}
```

Add these imports at the top of the file:

```kotlin
import error.domain.isNetworkError
import error.domain.isDnsError
```

- [ ] **Step 6: Update `onContinueClicked` to use `lastQuery`**

Replace `lastSearchedWord` reference:

```kotlin
override fun onContinueClicked() {
    if (hasCompletedSearch) {
        val timeOnStep = Clock.System.now().toEpochMilliseconds() - stepStartTime
        onOutput(TrySearchStepComponent.Output.SearchCompleted(
            word = lastQuery,
            method = searchMethod,
            suggestionPosition = suggestionPosition,
            timeOnStepMs = timeOnStep
        ))
    }
}
```

Remove the old `private var lastSearchedWord: String = ""` line.

- [ ] **Step 7: Update `onSuggestionClicked` to reset retry count**

```kotlin
override fun onSuggestionClicked(word: String) {
    _searchQuery.update { word }
    searchMethod = "suggestion_tap"
    suggestionPosition = _suggestedWords.value.indexOf(word).takeIf { it >= 0 }
    retryCount = 0
    performSearch(word)
}
```

Also update `onSearchSubmit`:

```kotlin
override fun onSearchSubmit() {
    val query = _searchQuery.value.trim()
    if (query.isBlank()) return
    searchMethod = "typed"
    suggestionPosition = null
    retryCount = 0
    performSearch(query)
}
```

- [ ] **Step 8: Update preview components for the new interface**

In `TrySearchStepContent.kt`, update the preview objects to implement `retrySearch()`:

```kotlin
// In each preview object (PreviewTrySearchStepComponent, 
// PreviewTrySearchStepComponentLoading, PreviewTrySearchStepComponentError), add:
override fun retrySearch() {}
```

Also update `PreviewTrySearchStepComponentError` to use the new Error type:

```kotlin
override val searchState: Value<TrySearchStepComponent.SearchState> = MutableValue(
    TrySearchStepComponent.SearchState.Error(
        TrySearchStepComponent.SearchErrorType.NOT_FOUND,
        "xyz123"
    )
)
```

- [ ] **Step 9: Verify build compiles**

Run: `./gradlew composeApp:compileKotlinMetadata`
Expected: BUILD SUCCESSFUL

- [ ] **Step 10: Commit**

```bash
git add composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepComponent.kt \
       composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepContent.kt
git commit -m "feat(onboarding): add SearchErrorType, timeout, slow-search state, cancellation-safe tracking"
```

---

## Task 2: Add new analytics event methods to AnalyticsEvents

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/analytics/AnalyticsEvents.kt`

- [ ] **Step 1: Add new event name constants**

After the existing `EVENT_ONBOARDING_TRY_SEARCH_SKIPPED` constant, add:

```kotlin
private const val EVENT_ONBOARDING_TRY_SEARCH_REQUEST_STARTED = "onboarding_try_search_request_started"
private const val EVENT_ONBOARDING_TRY_SEARCH_REQUEST_FINISHED = "onboarding_try_search_request_finished"
private const val EVENT_ONBOARDING_TRY_SEARCH_ERROR_SHOWN = "onboarding_try_search_error_shown"
private const val EVENT_ONBOARDING_TRY_SEARCH_CTA_ENABLED = "onboarding_try_search_cta_enabled"
private const val EVENT_ONBOARDING_TRY_SEARCH_EXIT = "onboarding_try_search_exit"
```

- [ ] **Step 2: Add new parameter name constants**

After existing onboarding parameter constants, add:

```kotlin
private const val PARAM_ATTEMPT_ID = "attempt_id"
private const val PARAM_ENTRY_ID = "entry_id"
private const val PARAM_QUERY_LENGTH = "query_length"
private const val PARAM_SUCCESS = "success"
private const val PARAM_LATENCY_MS = "latency_ms"
private const val PARAM_RETRY_COUNT = "retry_count"
private const val PARAM_EXIT_REASON = "exit_reason"
```

Note: `PARAM_ERROR_TYPE` and `PARAM_METHOD` already exist.

- [ ] **Step 3: Add `trackOnboardingTrySearchRequestStarted`**

Add this method in the Onboarding Analytics section (after `trackOnboardingTrySearchSkipped`):

```kotlin
fun trackOnboardingTrySearchRequestStarted(
    analytics: AnalyticsTracker,
    attemptId: String,
    entryId: String,
    queryLength: Int,
    method: String,
    retryCount: Int
) {
    try {
        analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_REQUEST_STARTED, mapOf(
            PARAM_ATTEMPT_ID to attemptId,
            PARAM_ENTRY_ID to entryId,
            PARAM_QUERY_LENGTH to queryLength,
            PARAM_METHOD to method,
            PARAM_RETRY_COUNT to retryCount
        ))
        Napier.d("Tracked onboarding_try_search_request_started: attempt=$attemptId, query_length=$queryLength, method=$method")
    } catch (e: Exception) {
        Napier.e("Failed to track onboarding_try_search_request_started: ${e.message}", e)
    }
}
```

- [ ] **Step 4: Add `trackOnboardingTrySearchRequestFinished`**

```kotlin
fun trackOnboardingTrySearchRequestFinished(
    analytics: AnalyticsTracker,
    attemptId: String,
    entryId: String,
    success: Boolean,
    latencyMs: Long,
    errorType: String?,
    retryCount: Int
) {
    try {
        val params = mutableMapOf<String, Any>(
            PARAM_ATTEMPT_ID to attemptId,
            PARAM_ENTRY_ID to entryId,
            PARAM_SUCCESS to success,
            PARAM_LATENCY_MS to latencyMs,
            PARAM_RETRY_COUNT to retryCount
        )
        errorType?.let { params[PARAM_ERROR_TYPE] = it }

        analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_REQUEST_FINISHED, params)
        Napier.d("Tracked onboarding_try_search_request_finished: attempt=$attemptId, success=$success, latency=${latencyMs}ms")
    } catch (e: Exception) {
        Napier.e("Failed to track onboarding_try_search_request_finished: ${e.message}", e)
    }
}
```

- [ ] **Step 5: Add `trackOnboardingTrySearchErrorShown`**

```kotlin
fun trackOnboardingTrySearchErrorShown(
    analytics: AnalyticsTracker,
    attemptId: String,
    entryId: String,
    errorType: String
) {
    try {
        analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_ERROR_SHOWN, mapOf(
            PARAM_ATTEMPT_ID to attemptId,
            PARAM_ENTRY_ID to entryId,
            PARAM_ERROR_TYPE to errorType
        ))
        Napier.d("Tracked onboarding_try_search_error_shown: attempt=$attemptId, error_type=$errorType")
    } catch (e: Exception) {
        Napier.e("Failed to track onboarding_try_search_error_shown: ${e.message}", e)
    }
}
```

- [ ] **Step 6: Add `trackOnboardingTrySearchCtaEnabled`**

This fires when the "Next" button becomes enabled after a successful search:

```kotlin
fun trackOnboardingTrySearchCtaEnabled(
    analytics: AnalyticsTracker,
    attemptId: String,
    entryId: String
) {
    try {
        analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_CTA_ENABLED, mapOf(
            PARAM_ATTEMPT_ID to attemptId,
            PARAM_ENTRY_ID to entryId
        ))
        Napier.d("Tracked onboarding_try_search_cta_enabled: attempt=$attemptId")
    } catch (e: Exception) {
        Napier.e("Failed to track onboarding_try_search_cta_enabled: ${e.message}", e)
    }
}
```

- [ ] **Step 7: Add `trackOnboardingTrySearchExit`**

```kotlin
fun trackOnboardingTrySearchExit(
    analytics: AnalyticsTracker,
    entryId: String,
    exitReason: String,
    timeOnStepMs: Long
) {
    try {
        analytics.logEvent(EVENT_ONBOARDING_TRY_SEARCH_EXIT, mapOf(
            PARAM_ENTRY_ID to entryId,
            PARAM_EXIT_REASON to exitReason,
            PARAM_TIME_ON_STEP_MS to timeOnStepMs
        ))
        Napier.d("Tracked onboarding_try_search_exit: entry=$entryId, reason=$exitReason, time=${timeOnStepMs}ms")
    } catch (e: Exception) {
        Napier.e("Failed to track onboarding_try_search_exit: ${e.message}", e)
    }
}
```

- [ ] **Step 8: Verify build compiles**

Run: `./gradlew composeApp:compileKotlinMetadata`
Expected: BUILD SUCCESSFUL

- [ ] **Step 9: Commit**

```bash
git add composeApp/src/commonMain/kotlin/analytics/AnalyticsEvents.kt
git commit -m "feat(analytics): add 5 new onboarding try search tracking events"
```

---

## Task 3: Wire `cta_enabled` and `exit` events in TrySearchStepComponent and OnboardingComponent

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepComponent.kt`
- Modify: `composeApp/src/commonMain/kotlin/onboarding/OnboardingComponent.kt`

- [ ] **Step 1: Fire `cta_enabled` event when search succeeds**

In `TrySearchStepComponent.kt`, inside `performSearch`, right after setting `hasCompletedSearch = true`, add:

```kotlin
AnalyticsEvents.trackOnboardingTrySearchCtaEnabled(
    analytics = analytics,
    attemptId = attemptId,
    entryId = entryId
)
```

- [ ] **Step 2: Add `entryId` and `stepStartTime` to TrySearchStepComponent.Output**

Update the `Output` sealed class to pass `entryId` through all outputs:

```kotlin
sealed class Output {
    data class SearchCompleted(
        val word: String,
        val method: String,
        val suggestionPosition: Int? = null,
        val timeOnStepMs: Long = 0L,
        val entryId: String = ""
    ) : Output()
    data class SkipClicked(
        val timeOnStepMs: Long = 0L,
        val entryId: String = ""
    ) : Output()
    data object ContinueClicked : Output()
}
```

- [ ] **Step 3: Pass `entryId` through outputs**

Update `onSkipClicked` in `DefaultTrySearchStepComponent`:

```kotlin
override fun onSkipClicked() {
    val timeOnStep = Clock.System.now().toEpochMilliseconds() - stepStartTime
    onOutput(TrySearchStepComponent.Output.SkipClicked(timeOnStep, entryId))
}
```

Update `onContinueClicked`:

```kotlin
override fun onContinueClicked() {
    if (hasCompletedSearch) {
        val timeOnStep = Clock.System.now().toEpochMilliseconds() - stepStartTime
        onOutput(TrySearchStepComponent.Output.SearchCompleted(
            word = lastQuery,
            method = searchMethod,
            suggestionPosition = suggestionPosition,
            timeOnStepMs = timeOnStep,
            entryId = entryId
        ))
    }
}
```

- [ ] **Step 4: Track `exit` event in OnboardingComponent**

Update `onTrySearchStepOutput` in `OnboardingComponent.kt`:

```kotlin
private fun onTrySearchStepOutput(output: TrySearchStepComponent.Output) {
    when (output) {
        is TrySearchStepComponent.Output.SearchCompleted -> {
            AnalyticsEvents.trackOnboardingTrySearchExit(
                analytics = analytics,
                entryId = output.entryId,
                exitReason = "next",
                timeOnStepMs = output.timeOnStepMs
            )
            AnalyticsEvents.trackOnboardingTrySearchCompleted(
                analytics = analytics,
                word = output.word,
                method = output.method,
                suggestionPosition = output.suggestionPosition,
                timeOnStepMs = output.timeOnStepMs
            )
            nextStep()
        }

        is TrySearchStepComponent.Output.SkipClicked -> {
            AnalyticsEvents.trackOnboardingTrySearchExit(
                analytics = analytics,
                entryId = output.entryId,
                exitReason = "skip",
                timeOnStepMs = output.timeOnStepMs
            )
            AnalyticsEvents.trackOnboardingTrySearchSkipped(analytics, output.timeOnStepMs)
            nextStep()
        }

        TrySearchStepComponent.Output.ContinueClicked -> nextStep()
    }
}
```

- [ ] **Step 5: Track `exit` with `back` reason when user navigates back from try_search**

In `OnboardingComponent.kt`, update `previousStep()` to detect try_search back navigation:

```kotlin
override fun previousStep() {
    if (childStack.value.backStack.isNotEmpty()) {
        val currentConfig = childStack.value.active.configuration as Config
        val currentStepName = getStepName(currentConfig)

        // Track exit for try_search when going back
        if (currentConfig == Config.TrySearch) {
            val currentChild = childStack.value.active.instance
            if (currentChild is OnboardingComponent.Child.TrySearch) {
                // We don't have direct access to entryId, so use step timing
                val timeOnStep = Clock.System.now().toEpochMilliseconds() - currentStepStartTime
                AnalyticsEvents.trackOnboardingTrySearchExit(
                    analytics = analytics,
                    entryId = "", // Not available from outside component
                    exitReason = "back",
                    timeOnStepMs = timeOnStep
                )
            }
        }

        AnalyticsEvents.trackOnboardingNavigationClicked(
            analytics,
            "back",
            currentStepName,
            "previous_step"
        )

        stackNavigation.pop()
    }
}
```

Note: `entryId` is empty for back navigation since it's tracked from outside. This is acceptable — the `exit_reason=back` combined with `step_viewed(try_search)` timing provides enough correlation. Alternatively, we could expose `entryId` via the interface, but that adds complexity for a low-frequency case.

- [ ] **Step 6: Verify build compiles**

Run: `./gradlew composeApp:compileKotlinMetadata`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepComponent.kt \
       composeApp/src/commonMain/kotlin/onboarding/OnboardingComponent.kt
git commit -m "feat(onboarding): wire cta_enabled and exit tracking events"
```

---

## Task 4: Separate error UIs in TrySearchStepContent and add localized strings

**Files:**
- Modify: `composeApp/src/commonMain/composeResources/values/strings.xml`
- Modify: `composeApp/src/commonMain/composeResources/values-ru/strings.xml`
- Modify: `composeApp/src/commonMain/composeResources/values-es/strings.xml`
- Modify: `composeApp/src/commonMain/kotlin/localization/AppStrings.kt`
- Modify: `composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepContent.kt`

- [ ] **Step 1: Add English string resources**

In `values/strings.xml`, replace the single `onboarding_try_search_error` with:

```xml
    <string name="onboarding_try_search_error_not_found">Word not found. Try another one!</string>
    <string name="onboarding_try_search_error_network">No internet connection. Check your connection and try again.</string>
    <string name="onboarding_try_search_error_timeout">The search timed out. Please try again.</string>
    <string name="onboarding_try_search_error_server">Something went wrong. Please try again.</string>
    <string name="onboarding_try_search_slow">This is taking longer than usual...</string>
    <string name="onboarding_try_search_retry">Retry</string>
```

Keep the old `onboarding_try_search_error` line as-is for backwards compatibility (it may be referenced elsewhere). It won't be used in the new code.

- [ ] **Step 2: Add Russian string resources**

In `values-ru/strings.xml`, replace with:

```xml
    <string name="onboarding_try_search_error_not_found">Слово не найдено. Попробуйте другое!</string>
    <string name="onboarding_try_search_error_network">Нет подключения к интернету. Проверьте соединение и попробуйте снова.</string>
    <string name="onboarding_try_search_error_timeout">Время поиска истекло. Попробуйте ещё раз.</string>
    <string name="onboarding_try_search_error_server">Что-то пошло не так. Попробуйте ещё раз.</string>
    <string name="onboarding_try_search_slow">Поиск занимает больше времени, чем обычно...</string>
    <string name="onboarding_try_search_retry">Повторить</string>
```

- [ ] **Step 3: Add Spanish string resources**

In `values-es/strings.xml`, replace with:

```xml
    <string name="onboarding_try_search_error_not_found">Palabra no encontrada. &#161;Prueba con otra!</string>
    <string name="onboarding_try_search_error_network">Sin conexi&#243;n a internet. Comprueba tu conexi&#243;n e int&#233;ntalo de nuevo.</string>
    <string name="onboarding_try_search_error_timeout">La b&#250;squeda tard&#243; demasiado. Int&#233;ntalo de nuevo.</string>
    <string name="onboarding_try_search_error_server">Algo sali&#243; mal. Int&#233;ntalo de nuevo.</string>
    <string name="onboarding_try_search_slow">Esto est&#225; tardando m&#225;s de lo habitual...</string>
    <string name="onboarding_try_search_retry">Reintentar</string>
```

- [ ] **Step 4: Add AppStrings references**

In `AppStrings.kt`, in the `OnboardingStrings` section, replace `trySearchError` and add new entries:

```kotlin
val trySearchErrorNotFound = StringDesc.resource(Res.string.onboarding_try_search_error_not_found)
val trySearchErrorNetwork = StringDesc.resource(Res.string.onboarding_try_search_error_network)
val trySearchErrorTimeout = StringDesc.resource(Res.string.onboarding_try_search_error_timeout)
val trySearchErrorServer = StringDesc.resource(Res.string.onboarding_try_search_error_server)
val trySearchSlow = StringDesc.resource(Res.string.onboarding_try_search_slow)
val trySearchRetry = StringDesc.resource(Res.string.onboarding_try_search_retry)
```

Keep `trySearchError` if it's referenced by other code; otherwise remove it.

- [ ] **Step 5: Update Error state UI in TrySearchStepContent**

Replace the `is TrySearchStepComponent.SearchState.Error` block in `TrySearchStepContent.kt`:

```kotlin
is TrySearchStepComponent.SearchState.Error -> {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        val errorMessage = when (state.errorType) {
            TrySearchStepComponent.SearchErrorType.NOT_FOUND ->
                String(AppStrings.onboarding.trySearchErrorNotFound)
            TrySearchStepComponent.SearchErrorType.NETWORK ->
                String(AppStrings.onboarding.trySearchErrorNetwork)
            TrySearchStepComponent.SearchErrorType.TIMEOUT ->
                String(AppStrings.onboarding.trySearchErrorTimeout)
            else ->
                String(AppStrings.onboarding.trySearchErrorServer)
        }

        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )

        // Show Retry button for non-not_found errors
        if (state.errorType != TrySearchStepComponent.SearchErrorType.NOT_FOUND) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { component.retrySearch() }
            ) {
                Text(String(AppStrings.onboarding.trySearchRetry))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Show suggestions again on error
        Text(
            text = String(AppStrings.onboarding.trySearchSuggestionHint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            suggestedWords.forEach { word ->
                SuggestionChip(
                    onClick = { component.onSuggestionClicked(word) },
                    label = {
                        Text(
                            text = word,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            textAlign = TextAlign.Center
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
```

Add import for `OutlinedButton`:

```kotlin
import androidx.compose.material3.OutlinedButton
```

- [ ] **Step 6: Add SlowSearch state UI**

Add a new `when` branch for `SlowSearch` in the `AnimatedContent` block, right after the `Loading` state:

```kotlin
is TrySearchStepComponent.SearchState.SlowSearch -> {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = String(AppStrings.onboarding.trySearchSlow),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
```

- [ ] **Step 7: Verify build compiles**

Run: `./gradlew composeApp:compileKotlinMetadata`
Expected: BUILD SUCCESSFUL

- [ ] **Step 8: Commit**

```bash
git add composeApp/src/commonMain/composeResources/values/strings.xml \
       composeApp/src/commonMain/composeResources/values-ru/strings.xml \
       composeApp/src/commonMain/composeResources/values-es/strings.xml \
       composeApp/src/commonMain/kotlin/localization/AppStrings.kt \
       composeApp/src/commonMain/kotlin/onboarding/steps/TrySearchStepContent.kt
git commit -m "feat(onboarding): separate error UIs for not_found vs network/timeout/server with retry button"
```

---

## Task 5: Update SPECS.md and README.md

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/analytics/SPECS.md`
- Modify: `composeApp/src/commonMain/kotlin/analytics/README.md`

- [ ] **Step 1: Update SPECS.md — add new events table**

In `SPECS.md`, replace the existing try search rows in the Onboarding Flow Events table and add after the `onboarding_try_search_skipped` row:

```markdown
| `onboarding_try_search_request_started` | `attempt_id: String`, `entry_id: String`, `query_length: Int`, `method: String`, `retry_count: Int` | When user submits a search on the Try Search step |
| `onboarding_try_search_request_finished` | `attempt_id: String`, `entry_id: String`, `success: Boolean`, `latency_ms: Long`, `error_type: String?`, `retry_count: Int` | When search request completes (success or failure) |
| `onboarding_try_search_error_shown` | `attempt_id: String`, `entry_id: String`, `error_type: String` | When an error message is displayed to user |
| `onboarding_try_search_cta_enabled` | `attempt_id: String`, `entry_id: String` | When Next button becomes enabled after successful search |
| `onboarding_try_search_exit` | `entry_id: String`, `exit_reason: String`, `time_on_step_ms: Long` | When user leaves the Try Search step |
```

- [ ] **Step 2: Add new parameters documentation to SPECS.md**

In the Onboarding Parameters section, add:

```markdown
- `attempt_id`: UUID generated per search attempt (typed or suggestion tap)
- `entry_id`: UUID generated when user enters the Try Search step (one per step visit)
- `query_length`: Length of the search query string
- `success`: Whether the search returned a valid result (Boolean)
- `latency_ms`: Time from request start to response in milliseconds
- `error_type`: Type of error (`"not_found"`, `"network"`, `"timeout"`, `"server"`, `"cancelled"`, `"unknown"`)
- `retry_count`: Number of retry attempts for this query (0 = first attempt)
- `exit_reason`: How user left the step (`"next"`, `"skip"`, `"back"`)
```

- [ ] **Step 3: Add Note on Error Type ↔ UI mapping**

After the existing "Note on Try Search Analytics" section, add:

```markdown
**Error Type → UI Mapping:**
- `not_found` → "Word not found. Try another one!" + suggestion chips
- `network` → "No internet connection..." + Retry button + suggestion chips
- `timeout` → "The search timed out..." + Retry button + suggestion chips
- `server` → "Something went wrong..." + Retry button + suggestion chips
- `cancelled` → No UI change (logged in `request_finished` only, never shown to user)

**Cancellation Handling:**
- `CancellationException` is caught separately and re-thrown — no analytics events are fired
- `error_type=cancelled` is not used in practice (cancellation exits the coroutine before tracking)
- This prevents false `result_found=false` events when user navigates away mid-search

**Anti-Freeze Behavior:**
- Client-side timeout: 20 seconds. After timeout, `error_type=timeout` is shown.
- After 3 seconds of loading, "This is taking longer than usual..." message appears.
- Skip button is always available in the navigation bar.
```

- [ ] **Step 4: Update README.md with usage examples**

In the "Track onboarding flow" section of `README.md`, add:

```markdown
// Track try search instrumentation
AnalyticsEvents.trackOnboardingTrySearchRequestStarted(analytics, attemptId = "uuid", entryId = "uuid", queryLength = 5, method = "typed", retryCount = 0)
AnalyticsEvents.trackOnboardingTrySearchRequestFinished(analytics, attemptId = "uuid", entryId = "uuid", success = true, latencyMs = 450L, errorType = null, retryCount = 0)
AnalyticsEvents.trackOnboardingTrySearchErrorShown(analytics, attemptId = "uuid", entryId = "uuid", errorType = "network")
AnalyticsEvents.trackOnboardingTrySearchCtaEnabled(analytics, attemptId = "uuid", entryId = "uuid")
AnalyticsEvents.trackOnboardingTrySearchExit(analytics, entryId = "uuid", exitReason = "next", timeOnStepMs = 12000L)
```

- [ ] **Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/analytics/SPECS.md \
       composeApp/src/commonMain/kotlin/analytics/README.md
git commit -m "docs(analytics): document 5 new try search events, error types, and anti-freeze behavior"
```

---

## Task 6: Final verification and integration test

**Files:**
- All modified files from Tasks 1-5

- [ ] **Step 1: Full build check**

Run: `./gradlew build`
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Verify Android debug APK builds**

Run: `./gradlew composeApp:assembleDebug`
Expected: BUILD SUCCESSFUL, APK generated

- [ ] **Step 3: Review the complete flow manually by reading the code path**

Verify these scenarios are covered by reading through the code:

1. **Happy path**: User types word → Loading → (3s) → Success → CTA enabled → Next click → exit(next)
   - Events: `request_started` → `request_finished(success=true)` → `cta_enabled` → `try_search_completed` → `exit(next)`

2. **Not found**: User types gibberish → Loading → Error(not_found) → suggestions shown
   - Events: `request_started` → `request_finished(success=false, error_type=not_found)` → `error_shown(not_found)` → `word_searched(result_found=false)`

3. **Network error**: No internet → Loading → Error(network) → Retry button shown
   - Events: `request_started` → `request_finished(success=false, error_type=network)` → `error_shown(network)`
   - No `word_searched` event (not a real search result)

4. **Timeout**: Slow network → Loading → (3s) SlowSearch shown → (20s) Error(timeout) → Retry shown
   - Events: `request_started` → `request_finished(success=false, error_type=timeout)` → `error_shown(timeout)`

5. **Cancel (navigate away)**: User taps Back during Loading → no error events
   - Events: `request_started` → (nothing else — CancellationException re-thrown)

6. **Skip**: User skips without searching → exit(skip)
   - Events: `try_search_skipped` → `exit(skip)`

7. **Retry**: Error shown → user taps Retry → new search with retry_count=1
   - Events: `request_started(retry_count=1)` → ...

- [ ] **Step 4: Commit any fixes from review**

If any issues found, fix and commit:

```bash
git add -A
git commit -m "fix(onboarding): address issues from integration review"
```
