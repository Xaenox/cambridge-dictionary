package word

import word.api.Definition
import word.api.Meaning
import word.api.Pronunciation
import word.api.WordDetailsResponse
import word.api.convertToWordDetails
import kotlin.test.Test
import kotlin.test.assertEquals

class PartsOfSpeechTest {
    @Test
    fun shouldJoinPartsOfSpeechWithoutTrailingComma() {
        assertEquals("adjective", details("adjective").convertToWordDetails(isFavorites = false).type)
        assertEquals("noun, verb", details("noun", "verb").convertToWordDetails(isFavorites = false).type)
        assertEquals("", details().convertToWordDetails(isFavorites = false).type)
    }

    @Test
    fun shouldRepairTextSavedByOlderVersions() {
        assertEquals("noun", cleanPartsOfSpeech("noun, "))
        assertEquals("noun, verb", cleanPartsOfSpeech("noun, , verb, "))
        assertEquals("noun, adjective, adverb", cleanPartsOfSpeech("noun, , adjective, , adverb, "))
        assertEquals("noun, verb", cleanPartsOfSpeech("noun, verb"))
        assertEquals("", cleanPartsOfSpeech(""))
    }

    private fun details(vararg pos: String) = WordDetailsResponse(
        word = "love",
        pos = pos.toList(),
        pronunciation = listOf(Pronunciation("us", "", "ləv")),
        definition = listOf(Definition("1", "noun", "wordsapi", Meaning("a strong emotion"), null)),
    )
}
