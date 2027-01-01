package favorites

import kotlinx.serialization.Serializable
import word.WordDetails
import word.WordExplanation
import word.VerbForm

@Serializable
data class Favorites(
    val word: String,
    val type: String,
    val pronounce: String = "",
    val pronounceURI: String,
    val explanation: List<WordExplanation> = emptyList(),
    val relatedWords: List<String> = emptyList(),
    val verbs: List<VerbForm> = emptyList()
) {
    companion object {
        fun empty() = Favorites("", "", "", "", emptyList(), emptyList())

        fun mock() = Favorites("abcdefg", "abcdefg", "abcdefg", "www.abcdefg.hi", emptyList(), emptyList())

        fun fromWordDetails(details: WordDetails): Favorites {
            return Favorites(
                word = details.word,
                type = details.type,
                pronounce = details.pronounce,
                pronounceURI = details.pronounceURI,
                explanation = details.explanation,
                relatedWords = details.relatedWords,
                verbs = details.verbs
            )
        }

        fun toWordDetails(favorites: Favorites): WordDetails {
            return WordDetails(
                word = favorites.word,
                type = favorites.type,
                pronounce = favorites.pronounce,
                pronounceURI = favorites.pronounceURI,
                explanation = favorites.explanation,
                relatedWords = favorites.relatedWords,
                isFavorites = true,
                verbs = favorites.verbs
            )
        }
    }
}

@Serializable
data class FavoritesList(
    val symbolToFavourites: Map<String, List<Favorites>>
) {
    companion object {
        fun empty() = FavoritesList(emptyMap())

        fun List<Favorites>.toFavoritesList() =
            FavoritesList(this.sortedBy { it.word.lowercase() }.groupBy { it.word.first().lowercase() })
    }
}
