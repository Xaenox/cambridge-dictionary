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
    val list: List<Favorites>
) {
    companion object {
        fun empty() = FavoritesList(emptyList())

        fun List<Favorites>.toFavoritesList() = FavoritesList(this)
    }
}