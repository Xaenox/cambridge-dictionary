package firebase

data class User(
    val name: String,
    val email: String,
    val avatarURL: String?
) {
    companion object {
        fun mock() = User("Aaa", "test@gmail.com", null)
    }
}

class AuthError(message: String) : Throwable()