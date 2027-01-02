package word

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
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.net.UnknownHostException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class WordDetailsComponentTest {
    private val dispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val repository = mockk<DictionaryRepository>(relaxed = true)
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)
    private val events = mutableListOf<Pair<String, Map<String, Any>>>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        lifecycle.create()
        every { analytics.logEvent(any(), any()) } answers { events += firstArg<String>() to secondArg() }
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun shouldReportLoadFailureSeparatelyFromSearches() = runTest(dispatcher) {
        coEvery { repository.getWordDetails("beautiful") } throws UnknownHostException("offline")

        component(word = "beautiful", source = "search_bar")
        advanceUntilIdle()

        val (name, properties) = events.single()
        assertEquals("word_details_load_failed", name)
        assertEquals("error", properties["result_status"])
        assertEquals("network", properties["error_type"])
        assertEquals("search_bar", properties["search_source"])
        coVerify(exactly = 0) { repository.storeToLatestSearch(any()) }
    }

    @Test
    fun shouldCompleteHomeSuggestionSearchAndRememberOpenedWord() = runTest(dispatcher) {
        coEvery { repository.getWordDetails("coffee") } returns WordDetails.base("coffee")

        component(word = "coffee", source = "home_suggestion")
        advanceUntilIdle()

        val search = events.single { it.first == "word_searched" }.second
        assertEquals("found", search["result_status"])
        assertEquals("suggestion_tap", search["trigger"])
        assertEquals("home_suggestion", search["search_source"])
        coVerify { repository.storeToLatestSearch("coffee") }
    }

    @Test
    fun shouldReportNotFoundForHttp404FromSuggestion() = runTest(dispatcher) {
        coEvery { repository.getWordDetails("qwzxqv") } throws HttpStatusError(404)

        component(word = "qwzxqv", source = "home_suggestion")
        advanceUntilIdle()

        assertEquals("not_found", events.single { it.first == "word_searched" }.second["result_status"])
        verify(exactly = 1) { analytics.logEvent("word_details_load_failed", any()) }
    }

    private fun component(word: String, source: String) = DefaultWordDetailsComponent(
        componentContext = DefaultComponentContext(lifecycle),
        dictionaryRepository = repository,
        word = word,
        fromLocal = false,
        searchSource = source,
        mediaController = mockk(relaxed = true),
        subscriptionManager = mockk(relaxed = true),
        errorHandler = mockk(relaxed = true),
        analytics = analytics,
        reviewManager = mockk(relaxed = true),
        reviewComponent = mockk(relaxed = true),
        settingsRepository = mockk(relaxed = true),
        onOutput = {},
    )
}
