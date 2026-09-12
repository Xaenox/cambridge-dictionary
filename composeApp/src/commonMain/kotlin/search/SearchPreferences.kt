package search

import com.russhwolf.settings.Settings

/**
 * Manages search-related preferences in persistent storage.
 */
class SearchPreferences(private val settings: Settings) {
    /**
     * Gets the total number of words searched by the user.
     * @return The search count, or 0 if not set.
     */
    var searchCount: Int
        get() = settings.getInt(PREF_SEARCH_COUNT, 0)
        set(value) = settings.putInt(PREF_SEARCH_COUNT, value)

    /**
     * Increments the search count by 1 and returns the new value.
     * @return The new search count after incrementing.
     */
    fun incrementSearchCount(): Int {
        val newCount = searchCount + 1
        searchCount = newCount
        return newCount
    }

    companion object {
        private const val PREF_SEARCH_COUNT = "search_count"
    }
}