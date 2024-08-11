package favorites

import kotlinx.serialization.Serializable

@Serializable
data class Favorites(
    val word: String,
    val type: String,
    val pronounceURI: String
)

@Serializable
data class FavoritesList(
    val symbolToFavourites: Map<String, List<Favorites>>
) {
    companion object {
        fun empty() = FavoritesList(emptyMap())

        fun List<Favorites>.toFavoritesList() =
            FavoritesList(this.sortedBy { it.word }.groupBy { it.word.first().toString() })
    }
}