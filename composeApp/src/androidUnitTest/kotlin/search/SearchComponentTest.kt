package search

import DictionaryRepository
import analytics.AnalyticsTracker
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.essenty.lifecycle.stop
import error.domain.HttpStatusError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import search.api.SearchResponse
import storage.CacheStorage
import storage.RemoteStorage
import java.net.UnknownHostException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchComponentTest {
    private val dispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val repository = mockk<DictionaryRepository>(relaxed = true)
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)
    private val preferences = mockk<SearchPreferences>(relaxed = true)
    private val searches = mutableListOf<Map<String, Any>>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        lifecycle.resume()
        every { preferences.searchCount } returns 0
        every { preferences.incrementSearchCount() } returns 1
        every { analytics.logEvent("word_searched", any()) } answers { searches += secondArg<Map<String, Any>>() }
        coEvery { repository.search(any(), any()) } answers { results(firstArg()) }
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun shouldSendOneEventWhenTypingLetterByLetterThenTappingResult() = runTest(dispatcher) {
        val component = component()
        listOf("b", "be", "bea", "beau", "beaut", "beauti", "beautif", "beautifu", "beautiful").forEach {
            component.onSearchQueryChanged(it)
            advanceTimeBy(TYPING_GAP_MS)
        }
        advanceUntilIdle()
        assertTrue(searches.isEmpty(), "Settled input alone is not a completed search")

        component.onSearchResultClicked(component.searchResults.value.list.first())

        val event = searches.single()
        assertEquals("beautiful", event["word"])
        assertEquals("found", event["result_status"])
        assertEquals(true, event["result_found"])
        assertEquals("result_tap", event["trigger"])
        assertEquals(9, event["query_length"])
        assertEquals("search_bar", event["search_source"])
    }

    @Test
    fun shouldDropSettledPrefixesAndReportOnlyTheSubmittedQuery() = runTest(dispatcher) {
        val component = component()
        component.onSearchQueryChanged("bea")
        advanceUntilIdle()
        component.onSearchQueryChanged("beautiful")
        advanceUntilIdle()

        component.onSearchSubmitted()
        component.onSearchSubmitted()
        lifecycle.stop()

        assertEquals(listOf("beautiful"), searches.map { it["word"] })
        assertEquals("submit", searches.single()["trigger"])
    }

    @Test
    fun shouldNormalizeCaseAndSurroundingSpaces() = runTest(dispatcher) {
        val component = component()
        component.onSearchQueryChanged("  BeAutiful ")
        advanceUntilIdle()
        component.onSearchQueryChanged("BEAUTIFUL ")
        advanceUntilIdle()
        component.onSearchSubmitted()

        coVerify(exactly = 1) { repository.search("beautiful", any()) }
        assertEquals("beautiful", searches.single()["word"])
    }

    @Test
    fun shouldNotSearchOrReportBlankInput() = runTest(dispatcher) {
        val component = component()
        component.onSearchQueryChanged("   ")
        component.onSearchSubmitted()
        advanceUntilIdle()
        lifecycle.stop()

        coVerify(exactly = 0) { repository.search(any(), any()) }
        assertTrue(searches.isEmpty())
    }

    @Test
    fun shouldSearchImmediatelyOnSubmitAndReportIt() = runTest(dispatcher) {
        val component = component()
        component.onSearchQueryChanged("coffee")
        component.onSearchSubmitted()
        runCurrent()

        assertEquals("submit", searches.single()["trigger"])
        assertEquals("coffee", searches.single()["word"])
    }

    @Test
    fun shouldReportNetworkFailureAsErrorNotNotFound() = runTest(dispatcher) {
        coEvery { repository.search("beautiful", any()) } throws UnknownHostException("offline")
        val component = component()
        component.onSearchQueryChanged("beautiful")
        advanceUntilIdle()

        assertTrue(component.hasError.value)
        assertEquals(SearchErrorType.NETWORK, component.errorType.value)
        component.onSearchCleared()
        assertFalse(component.hasError.value)

        val event = searches.single()
        assertEquals("error", event["result_status"])
        assertEquals("network", event["error_type"])
        assertEquals(false, event["result_found"])
        assertEquals("typing_pause", event["trigger"])
    }

    @Test
    fun shouldReportHttp404AsNotFoundAndHttp500AsError() = runTest(dispatcher) {
        coEvery { repository.search("qwzxqv", any()) } throws HttpStatusError(404)
        coEvery { repository.search("the", any()) } throws HttpStatusError(500)
        val component = component()

        component.onSearchQueryChanged("qwzxqv")
        component.onSearchSubmitted()
        advanceUntilIdle()
        assertFalse(component.hasError.value)

        component.onSearchQueryChanged("the")
        component.onSearchSubmitted()
        advanceUntilIdle()
        assertTrue(component.hasError.value)
        assertEquals(SearchErrorType.SERVER, component.errorType.value, "HTTP 500 is a server error, not offline")

        assertEquals(listOf("not_found", "error"), searches.map { it["result_status"] })
        assertEquals("server", searches.last()["error_type"])
    }

    @Test
    fun shouldReportTheSearchOnScreenOnceWhenLeaving() = runTest(dispatcher) {
        coEvery { repository.search("qwzxqv", any()) } returns SearchResultList.empty()
        val component = component()
        component.onSearchQueryChanged("qwzxqv")
        advanceUntilIdle()

        lifecycle.stop()
        lifecycle.resume()
        lifecycle.stop()

        assertEquals("not_found", searches.single()["result_status"])
        assertEquals("typing_pause", searches.single()["trigger"])
        assertTrue(component.searchResults.value.list.isEmpty())
    }

    @Test
    fun shouldReportUnsubmittedFailureOnRetryThenTheSuccessfulRetryOnce() = runTest(dispatcher) {
        coEvery { repository.search("beautiful", any()) } throws UnknownHostException("offline") andThen
            results("beautiful")
        val component = component()
        component.onSearchQueryChanged("beautiful")
        advanceUntilIdle()
        assertTrue(searches.isEmpty())

        component.onRetryClicked()
        advanceUntilIdle()
        component.onSearchResultClicked(component.searchResults.value.list.first())
        lifecycle.stop()

        assertEquals(listOf("error", "found"), searches.map { it["result_status"] })
        assertEquals(listOf("retry", "submit"), searches.map { it["trigger"] })
    }

    @Test
    fun shouldReportEachFailedRetryExactlyOnce() = runTest(dispatcher) {
        coEvery { repository.search("beautiful", any()) } throws HttpStatusError(503)
        val component = component()
        component.onSearchQueryChanged("beautiful")
        advanceUntilIdle()

        repeat(2) {
            component.onRetryClicked()
            advanceUntilIdle()
        }
        lifecycle.stop()
        component.onSearchCleared()

        assertEquals(listOf("error", "error", "error"), searches.map { it["result_status"] })
        assertEquals(listOf("retry", "submit", "submit"), searches.map { it["trigger"] })
        assertFalse(component.hasError.value)
    }

    @Test
    fun shouldShowAndReportErrorWhenNoSuggestionsAndDictionaryFailsThroughRealRepository() =
        runTest(dispatcher) {
            val remote = mockk<RemoteStorage>()
            val cache = mockk<CacheStorage>(relaxed = true)
            coEvery { cache.getCachedSearch(any()) } returns null
            coEvery { cache.getCachedWordDetails(any()) } returns null
            coEvery { remote.search(any()) } returns SearchResponse(emptyList())
            coEvery { remote.getWordDetails("went", any()) } throws HttpStatusError(500)
            coEvery { remote.getWordDetails("qwzxqv", any()) } throws HttpStatusError(404)
            val component = component(DictionaryRepository(mockk(relaxed = true), remote, cache))

            component.onSearchQueryChanged("went")
            component.onSearchSubmitted()
            advanceUntilIdle()
            assertTrue(component.hasError.value, "A 500 shows the retry state, not \"No results\"")

            component.onSearchQueryChanged("qwzxqv")
            component.onSearchSubmitted()
            advanceUntilIdle()
            assertFalse(component.hasError.value)

            assertEquals(listOf("error", "not_found"), searches.map { it["result_status"] })
            assertEquals("server", searches.first()["error_type"])
        }

    private fun component(dictionaryRepository: DictionaryRepository = repository) = DefaultSearchComponent(
        componentContext = DefaultComponentContext(lifecycle),
        dictionaryRepository = dictionaryRepository,
        mediaController = mockk(relaxed = true),
        errorHandler = mockk(relaxed = true),
        analytics = analytics,
        searchPreferences = preferences,
        reviewManager = mockk(relaxed = true),
        reviewComponent = mockk(relaxed = true),
        settingsRepository = mockk(relaxed = true),
        onOutput = {},
    )

    private fun results(query: String) = SearchResultList(
        listOf(SearchResult(word = query, explanation = "meaning", type = "", pronounceURI = null))
    )

    private companion object {
        const val TYPING_GAP_MS = 300L
    }
}
