package storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import favorites.Favorites
import error.domain.ErrorHandler
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LocalStorageTest {
    private val errors = mockk<ErrorHandler>(relaxed = true)
    @Test
    fun shouldReadFavoritesSavedByPreviousVersion() = runTest {
        val storage = storageWith("hello" to LEGACY_WORD)

        val favorite = storage.getAllFavorites().single()

        assertEquals("hello", favorite.word)
        assertEquals("noun", favorite.type)
        assertEquals("audio.mp3", favorite.pronounceURI)
        assertEquals(emptyList(), favorite.explanation)
    }

    @Test
    fun shouldKeepValidFavoritesWhenAnotherRecordIsCorrupt() = runTest {
        val storage = storageWith("broken" to "{invalid", "hello" to LEGACY_WORD)

        assertEquals(listOf("hello"), storage.getAllFavorites().map { it.word })
        assertNull(storage.getFavoriteByWord("broken"))
        coVerify(exactly = 2) { errors.handle(any(), "LocalStorage", any(), false) }
    }

    @Test
    fun shouldReadLegacyMixedCaseIndexAndRemoveWordRegardlessOfCase() = runTest {
        val store = InMemoryPreferences(preferencesOf(
            FAVORITES_KEY to setOf("Hello"),
            stringPreferencesKey("hello") to LEGACY_WORD,
        ))
        val storage = LocalStorage(store, InMemoryPreferences(), errors)

        assertEquals("hello", storage.getAllFavorites().single().word)
        assertTrue(storage.checkIsInFavorites("HELLO"))
        assertEquals("hello", storage.getFavoriteByWord("Hello")?.word)

        storage.removeFromFavorites("HELLO")

        assertFalse(storage.checkIsInFavorites("hello"))
        assertTrue(storage.getAllFavorites().isEmpty())
        assertNull(storage.getFavoriteByWord("hello"))
    }

    @Test
    fun shouldPreserveNewFavoriteThroughStorageRoundTrip() = runTest {
        val storage = LocalStorage(InMemoryPreferences(), InMemoryPreferences(), errors)
        val word = Favorites("Hello", "noun", "həˈləʊ", "audio.mp3", emptyList(), listOf("hi"))

        storage.addToFavorites(word)
        storage.addToFavorites(word.copy(word = "hello"))

        assertEquals(listOf(word.copy(word = "hello")), storage.getAllFavorites())
        assertTrue(storage.checkIsInFavorites("HELLO"))
    }

    @Test
    fun shouldKeepRecentWordsUniqueNewestFirstAcrossRestarts() = runTest {
        val preferences = InMemoryPreferences()
        val storage = LocalStorage(preferences, InMemoryPreferences(), errors)

        listOf("hello", "coffee", "music", "Hello", "  ").forEach { storage.storeToLatestSearch(it) }

        val restarted = LocalStorage(preferences, InMemoryPreferences(), errors)
        assertEquals(listOf("Hello", "music", "coffee"), restarted.getLatestWords())
    }

    @Test
    fun shouldCleanPartOfSpeechTextSavedWithTrailingCommas() = runTest {
        val storage = storageWith(
            "love" to """{"word":"love","type":"noun, , verb, ","pronounceURI":""}""",
            "coffee" to """{"word":"coffee","type":"noun, ","pronounceURI":""}""",
        )

        assertEquals(
            mapOf("love" to "noun, verb", "coffee" to "noun"),
            storage.getAllFavorites().associate { it.word to it.type },
        )
        assertEquals("noun, verb", storage.getFavoriteByWord("love")?.type)
    }

    private fun storageWith(vararg records: Pair<String, String>): LocalStorage {
        val preferences = preferencesOf(FAVORITES_KEY to records.map { it.first }.toSet())
            .toMutablePreferences()
        records.forEach { (word, json) -> preferences[stringPreferencesKey(word)] = json }
        return LocalStorage(InMemoryPreferences(preferences), InMemoryPreferences(), errors)
    }

    companion object {
        private val FAVORITES_KEY = stringSetPreferencesKey("DictionaryAppListOfFavorites")
        private const val LEGACY_WORD = """{"word":"hello","type":"noun","pronounceURI":"audio.mp3"}"""
    }
}

private class InMemoryPreferences(initial: Preferences = emptyPreferences()) : DataStore<Preferences> {
    override val data = MutableStateFlow(initial)
    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
        return transform(data.value).also { data.value = it }
    }
}
