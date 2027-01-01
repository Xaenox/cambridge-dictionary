package firebase

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarURL: String?
) {
    companion object {
        fun mock() = User("123123123", "Aaa", "test@gmail.com", null)
    }
}

class AuthError(message: String) : Exception(message)