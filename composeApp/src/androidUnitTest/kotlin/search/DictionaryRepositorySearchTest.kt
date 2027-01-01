package search

import DictionaryRepository
import error.domain.HttpStatusError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import search.api.Mean
import search.api.Result
import search.api.SearchResponse
import search.api.Word
import search.api.WordWithMean
import storage.CacheStorage
import storage.LocalStorage
import storage.RemoteStorage
import utils.ErrorException
import word.api.Definition
import word.api.Meaning
import word.api.Pronunciation
import word.api.WordDetailsResponse
import java.net.UnknownHostException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DictionaryRepositorySearchTest {
    private val remote = mockk<RemoteStorage>()
    private val cache = mockk<CacheStorage>(relaxed = true)
    private val local = mockk<LocalStorage>(relaxed = true)
    private val repository = DictionaryRepository(local, remote, cache)

    init {
        coEvery { cache.getCachedSearch(any()) } returns null
        coEvery { cache.getCachedWordDetails(any()) } returns null
    }

    @Test
    fun shouldQueryAndCacheWithTheNormalizedWord() = runTest {
        coEvery { remote.search("beautiful") } returns suggestions("beautiful", "beautifully")

        val results = repository.search("  Beautiful ", emptyList())

        assertEquals(listOf("beautiful", "beautifully"), results.list.map { it.word })
        coVerify { cache.cacheSearch("beautiful", any()) }
        coVerify(exactly = 0) { remote.getWordDetails(any(), any()) }
    }

    @Test
    fun shouldPutTheExactWordFirstWhenAutocompleteOmitsIt() = runTest {
        coEvery { remote.search("love") } returns SearchResponse(emptyList())
        coEvery { remote.getWordDetails("love", any()) } returns details("love")

        val results = repository.search("love", emptyList())

        assertEquals(listOf("love"), results.list.map { it.word })
        assertEquals("a strong positive emotion", results.list.single().explanation)
    }

    @Test
    fun shouldReturnNotFoundWhenNoSuggestionsAndExactLookupIs404() = runTest {
        coEvery { remote.search("qwzxqv") } returns SearchResponse(emptyList())
        coEvery { remote.getWordDetails("qwzxqv", any()) } throws HttpStatusError(404)

        val results = repository.search("qwzxqv", emptyList())

        assertTrue(results.list.isEmpty())
        coVerify(exactly = 0) { cache.cacheSearch(any(), any()) }
    }

    @Test
    fun shouldPropagateServerNetworkAndMalformedFailuresWhenThereAreNoSuggestions() = runTest {
        coEvery { remote.search(any()) } returns SearchResponse(emptyList())
        coEvery { remote.getWordDetails("went", any()) } throws HttpStatusError(500)
        coEvery { remote.getWordDetails("the", any()) } throws HttpStatusError(503)
        coEvery { remote.getWordDetails("love", any()) } throws UnknownHostException("offline")
        coEvery { remote.getWordDetails("go", any()) } throws SerializationException("bad json")

        val failures = listOf("went", "the", "love", "go").map { word ->
            assertFailsWith<Exception> { repository.search(word, emptyList()) }.toLookupFailure()
        }

        assertEquals(
            listOf(
                LookupFailure.Error(SearchErrorType.SERVER),
                LookupFailure.Error(SearchErrorType.SERVER),
                LookupFailure.Error(SearchErrorType.NETWORK),
                LookupFailure.Error(SearchErrorType.UNKNOWN),
            ),
            failures,
        )
    }

    @Test
    fun shouldKeepSuggestionsWhenSupplementalExactLookupFails() = runTest {
        coEvery { remote.search("bea") } returns suggestions("beautiful", "beast")
        coEvery { remote.getWordDetails("bea", any()) } throws HttpStatusError(500)

        val results = repository.search("bea", emptyList())

        assertEquals(listOf("beautiful", "beast"), results.list.map { it.word })
    }

    @Test
    fun shouldReturnSuggestionsWhenSupplementalExactLookupHangs() = runTest {
        coEvery { remote.search("bea") } returns suggestions("beautiful", "beast")
        coEvery { remote.getWordDetails("bea", any()) } coAnswers { awaitCancellation() }

        val results = repository.search("bea", emptyList())

        assertEquals(listOf("beautiful", "beast"), results.list.map { it.word })
        assertEquals(EXACT_LOOKUP_TIMEOUT_MS, testScheduler.currentTime)
    }

    @Test
    fun shouldCancelCleanlyDuringSupplementalExactLookup() = runTest {
        coEvery { remote.search("bea") } returns suggestions("beautiful", "beast")
        coEvery { remote.getWordDetails("bea", any()) } coAnswers { awaitCancellation() }

        val search = async { repository.search("bea", emptyList()) }
        advanceTimeBy(EXACT_LOOKUP_TIMEOUT_MS / 2)
        search.cancel()
        advanceUntilIdle()

        assertTrue(search.isCancelled)
        assertFailsWith<CancellationException> { search.await() }
    }

    @Test
    fun shouldTreatEmptyCachedSuggestionsFrom141AsCacheMiss() = runTest {
        coEvery { cache.getCachedSearch("bea") } returns SearchResponse(emptyList())
        coEvery { remote.search("bea") } returns suggestions("beautiful", "beast")
        coEvery { remote.getWordDetails("bea", any()) } throws HttpStatusError(404)

        val results = repository.search("bea", emptyList())

        assertEquals(listOf("beautiful", "beast"), results.list.map { it.word })
        coVerify { cache.cacheSearch("bea", any()) }
    }

    @Test
    fun shouldMoveExactMatchFirstInCachedSuggestionsWithoutRequests() = runTest {
        coEvery { cache.getCachedSearch("beautiful") } returns suggestions("beautifully", "Beautiful", "beauty")

        val results = repository.search("beautiful", emptyList())

        assertEquals(listOf("Beautiful", "beautifully", "beauty"), results.list.map { it.word })
        coVerify(exactly = 0) { remote.search(any()) }
        coVerify(exactly = 0) { remote.getWordDetails(any(), any()) }
    }

    @Test
    fun shouldNormalizeDirectDetailsLookups() = runTest {
        coEvery { remote.getWordDetails("reverie", any()) } returns details("reverie")

        listOf("Reverie", "REVERIE", " reverie ").forEach { repository.getWordDetails(it) }

        coVerify(exactly = 3) { remote.getWordDetails("reverie", any()) }
        coVerify(exactly = 3) { cache.cacheWordDetails("reverie", any()) }
        coVerify(exactly = 0) { remote.getWordDetails(neq("reverie"), any()) }
    }

    @Test
    fun shouldServeNormalizedAndLegacyCacheKeysOffline() = runTest {
        coEvery { remote.getWordDetails(any(), any()) } throws UnknownHostException("offline")
        coEvery { cache.getCachedWordDetails("reverie") } returns details("reverie")
        coEvery { cache.getCachedWordDetails("Serendipity") } returns details("serendipity")

        assertEquals("reverie", repository.getWordDetails("REVERIE").word)
        assertEquals("serendipity", repository.getWordDetails("Serendipity").word)
        coVerify(exactly = 0) { remote.getWordDetails(any(), any()) }
    }

    @Test
    fun shouldPropagateAutocompleteFailures() = runTest {
        coEvery { remote.search("beautiful") } throws UnknownHostException("offline")

        assertFailsWith<UnknownHostException> { repository.search("beautiful", emptyList()) }
    }

    @Test
    fun shouldClassifyLookupFailuresByHttpStatusAndTransport() {
        assertEquals(LookupFailure.NotFound, HttpStatusError(404).toLookupFailure())
        assertEquals(LookupFailure.NotFound, ErrorException("404", "missing", httpStatus = 404).toLookupFailure())
        assertEquals(LookupFailure.Error(SearchErrorType.SERVER), HttpStatusError(500).toLookupFailure())
        assertEquals(LookupFailure.Error(SearchErrorType.SERVER), HttpStatusError(503).toLookupFailure())
        assertEquals(LookupFailure.Error(SearchErrorType.NETWORK), UnknownHostException().toLookupFailure())
        assertEquals(
            LookupFailure.Error(SearchErrorType.NETWORK),
            IllegalStateException("wrapped", java.net.SocketTimeoutException()).toLookupFailure(),
        )
        assertEquals(LookupFailure.Error(SearchErrorType.UNKNOWN), IllegalStateException().toLookupFailure())
    }

    @Test
    fun shouldTrimAndLowercaseQueries() {
        assertEquals("beautiful", normalizeSearchQuery(" BEAUTIFUL  "))
        assertEquals("", normalizeSearchQuery("   "))
        assertEquals("well-known", normalizeSearchQuery("Well-Known"))
    }

    private fun suggestions(vararg words: String) = SearchResponse(
        words.map { Result(WordWithMean(Word(it), Mean("meaning")), emptyList()) }
    )

    private companion object {
        const val EXACT_LOOKUP_TIMEOUT_MS = 3_000L
    }

    private fun details(word: String) = WordDetailsResponse(
        word = word,
        pos = listOf("noun"),
        pronunciation = listOf(Pronunciation("us", "", "ləv")),
        definition = listOf(
            Definition("1", "noun", "wordsapi", Meaning("a strong positive emotion"), null)
        ),
    )
}
