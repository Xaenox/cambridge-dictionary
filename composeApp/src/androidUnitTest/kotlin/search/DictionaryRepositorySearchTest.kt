package search

import DictionaryRepository
import error.domain.HttpStatusError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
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
    fun shouldNotCacheEmptySuggestionsAndIgnoreFailedExactLookup() = runTest {
        coEvery { remote.search("qwzxqv") } returns SearchResponse(emptyList())
        coEvery { remote.getWordDetails("qwzxqv", any()) } throws HttpStatusError(500)

        val results = repository.search("qwzxqv", emptyList())

        assertTrue(results.list.isEmpty())
        coVerify(exactly = 0) { cache.cacheSearch(any(), any()) }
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

    private fun details(word: String) = WordDetailsResponse(
        word = word,
        pos = listOf("noun"),
        pronunciation = listOf(Pronunciation("us", "", "ləv")),
        definition = listOf(
            Definition("1", "noun", "wordsapi", Meaning("a strong positive emotion"), null)
        ),
    )
}
