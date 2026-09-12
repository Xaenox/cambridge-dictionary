package feedback.data

interface UserIdProvider {
    suspend fun provide(): String?
}