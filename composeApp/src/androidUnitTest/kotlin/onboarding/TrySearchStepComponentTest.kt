package onboarding

import DictionaryRepository
import analytics.AnalyticsTracker
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import error.domain.HttpStatusError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import onboarding.steps.DefaultTrySearchStepComponent
import onboarding.steps.TrySearchStepComponent.SearchState
import search.SearchErrorType
import word.WordDetails
import java.net.UnknownHostException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class TrySearchStepComponentTest {
    private val dispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val repository = mockk<DictionaryRepository>()
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)
    private val searches = mutableListOf<Map<String, Any>>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        lifecycle.create()
        every { analytics.logEvent("word_searched", any()) } answers { searches += secondArg<Map<String, Any>>() }
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun shouldShowConnectionErrorAndReportErrorWhenOffline() = runTest(dispatcher) {
        coEvery { repository.getWordDetails("hello") } throws UnknownHostException("offline")
        val component = component()

        component.onSearchQueryChanged(" Hello ")
        component.onSearchSubmit()
        advanceUntilIdle()

        assertEquals(SearchErrorType.NETWORK, assertIs<SearchState.Error>(component.searchState.value).errorType)
        val event = searches.single()
        assertEquals("hello", event["word"])
        assertEquals("error", event["result_status"])
        assertEquals("submit", event["trigger"])
        assertEquals("onboarding_try_search", event["search_source"])
        coVerify { repository.getWordDetails("hello") }
        coVerify(exactly = 0) { repository.storeToLatestSearch(any()) }
    }

    @Test
    fun shouldShowNotFoundForHttp404AndReportSuggestionTap() = runTest(dispatcher) {
        coEvery { repository.getWordDetails("ubiquitous") } throws HttpStatusError(404)
        val component = component()

        component.onSuggestionClicked("ubiquitous")
        advanceUntilIdle()

        assertNull(assertIs<SearchState.Error>(component.searchState.value).errorType, "404 is not found, not an error")
        assertEquals("not_found", searches.single()["result_status"])
        assertEquals("suggestion_tap", searches.single()["trigger"])
    }

    @Test
    fun shouldSaveFoundWordToRecentAndReportOneSearchEvenIfSavingFails() = runTest(dispatcher) {
        coEvery { repository.getWordDetails("hello") } returns mockk(relaxed = true)
        coEvery { repository.storeToLatestSearch("hello") } throws IllegalStateException("disk full")
        val component = component()

        component.onSearchQueryChanged(" Hello ")
        component.onSearchSubmit()
        advanceUntilIdle()

        assertIs<SearchState.Success>(component.searchState.value)
        coVerify(exactly = 1) { repository.storeToLatestSearch("hello") }
        assertEquals(listOf("found"), searches.map { it["result_status"] })
    }

    @Test
    fun shouldShowServerErrorForHttp500AndRetryAsANewSubmittedSearch() = runTest(dispatcher) {
        coEvery { repository.getWordDetails("went") } throws HttpStatusError(500) andThen mockk<WordDetails>(relaxed = true)
        coEvery { repository.storeToLatestSearch(any()) } returns Unit
        val component = component()

        component.onSuggestionClicked("went")
        advanceUntilIdle()
        assertEquals(SearchErrorType.SERVER, assertIs<SearchState.Error>(component.searchState.value).errorType)

        component.onRetryClicked()
        advanceUntilIdle()

        assertIs<SearchState.Success>(component.searchState.value)
        assertEquals(listOf("error", "found"), searches.map { it["result_status"] })
        assertEquals(listOf("suggestion_tap", "submit"), searches.map { it["trigger"] })
        assertEquals("server", searches.first()["error_type"])
    }

    private fun component() = DefaultTrySearchStepComponent(
        componentContext = DefaultComponentContext(lifecycle),
        dictionaryRepository = repository,
        analytics = analytics,
        errorHandler = mockk(relaxed = true),
        onOutput = {},
    )
}
