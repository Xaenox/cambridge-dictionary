package analytics

/**
 * Interface for providing unique identifiers for users.
 *
 * This interface is designed to support both authenticated and anonymous user states
 * in analytics and user behavior tracking contexts. The returned identifier can be
 * used for differentiating users while maintaining privacy and compliance with
 * applicable regulations.
 *
 */
interface UserIdProvider {
    /**
     * Retrieves the user ID of the current user.
     *
     * @return A string representing the user ID.
     */
    suspend fun getUserId(): String
}