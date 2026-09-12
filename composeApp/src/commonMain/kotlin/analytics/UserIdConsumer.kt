package analytics

/**
 * Interface for classes that consume and set the user ID associated with the current user.
 * This is typically used in analytics and tracking implementations to associate user-specific data
 * or events with a unique identifier, such as a Firebase User ID or a device ID.
 *
 */
interface UserIdConsumer {
    /**
     * Set user ID for the current user.
     * @param userId The user ID to set
     */
    fun setUserId(userId: String?)
}