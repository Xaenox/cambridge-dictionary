package auth

import analytics.AnalyticsTracker
import analytics.AnonymousIdManager
import firebase.FirebaseAuthDataSource
import firebase.FirebaseFirestoreDataSource
import firebase.User
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import notifications.FCMTokenManager
import purchases.RevenueCatRepository

class AuthRepository(
    private val firebaseAuthDataSource: FirebaseAuthDataSource,
    private val firebaseFirestoreDataSource: FirebaseFirestoreDataSource,
    private val revenueCatRepository: RevenueCatRepository,
    private val fcmTokenManager: FCMTokenManager,
    private val analyticsTracker: AnalyticsTracker,
    private val anonymousIdManager: AnonymousIdManager,
) {
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    val userState = MutableStateFlow(firebaseAuthDataSource.getUser().convertToUserState())

    init {
        coroutineScope.launch {
            val state = userState.value
            when (state) {
                is UserState.LoggedIn -> {
                    analyticsTracker.setUserId(state.user.id)
                }

                is UserState.LoggedOut -> {
                    analyticsTracker.setUserId(anonymousIdManager.getAnonymousId())
                }
            }
        }
    }

    suspend fun signInWithGoogle(idToken: String, accessToken: String?) {
        firebaseAuthDataSource.signInWithGoogle(idToken, accessToken)
            .onSuccess { handleSuccessfulAuth(it) }
    }

    suspend fun signInWithApple() {
        firebaseAuthDataSource.signInWithApple()
            .onSuccess { handleSuccessfulAuth(it) }
    }

    suspend fun signInWithLoginPassword(email: String, password: String) {
        firebaseAuthDataSource.signInWithLoginPassword(email, password)
            .onSuccess { handleSuccessfulAuth(it) }
    }

    suspend fun signUpWithLoginPassword(email: String, password: String) {
        firebaseAuthDataSource.signUpWithLoginPassword(email, password)
            .onSuccess { handleSuccessfulAuth(it) }
    }

    suspend fun passwordReset(email: String) {
        firebaseAuthDataSource.resetPassword(email)
    }

    suspend fun logout() {
        firebaseAuthDataSource.logout()
        revenueCatRepository.logout()

        analyticsTracker.setUserId(null)

        updateUserState()
    }

    suspend fun deleteAccount() {
        firebaseAuthDataSource.deleteMe()
        revenueCatRepository.reset()

        // When deleting an account, we want to track the user as anonymous
        // First clear the authenticated user ID
        analyticsTracker.setUserId(null)

        // Then update the user state, which will set an anonymous ID if needed
        updateUserState()
    }

    suspend fun updateUserFcmToken(userId: String, token: String) {
        val tokenData = mapOf(
            "fcmToken" to token,
            "tokenUpdatedAt" to Clock.System.now().toEpochMilliseconds()
        )

        try {
            firebaseFirestoreDataSource.update(USERS_COLLECTION, userId, tokenData)
        } catch (e: Exception) { // TODO: replace by actual exception
            firebaseFirestoreDataSource.add(USERS_COLLECTION, userId, tokenData)
        }
    }

    private suspend fun handleSuccessfulAuth(user: User) {
        userState.value = UserState.LoggedIn(user)
        if (!hasUser(user)) {
            addUserToFirestore(user)
        }
        revenueCatRepository.identify(user.id)
        updateUserToken(user.id)

        anonymousIdManager.clearAnonymousId()

        analyticsTracker.setUserId(user.id)
    }

    private suspend fun hasUser(user: User): Boolean =
        firebaseFirestoreDataSource.exists(USERS_COLLECTION, user.id)

    private suspend fun addUserToFirestore(user: User) {
        firebaseFirestoreDataSource.add(
            collection = USERS_COLLECTION,
            document = user.id,
            data = mapOf(
                "name" to user.name,
                "email" to user.email
            )
        )
    }

    private fun updateUserState() {
        userState.value = firebaseAuthDataSource.getUser().convertToUserState()

        if (userState.value is UserState.LoggedOut) {
            setAnonymousUserId()
        }
    }

    /**
     * Set an anonymous ID for analytics tracking of unauthorized users.
     * This ensures that even unauthorized users can be tracked in analytics.
     */
    private fun setAnonymousUserId() {
        // We need to use a coroutine scope to call the suspend function
        coroutineScope.launch {
            try {
                val anonymousId = anonymousIdManager.getAnonymousId()
                analyticsTracker.setUserId(anonymousId)
            } catch (e: Exception) {
                Napier.e("Failed to set anonymous user ID: ${e.message}", e)
            }
        }
    }

    private suspend fun updateUserToken(userId: String) {
        val token = fcmTokenManager.getToken()
        updateUserFcmToken(userId, token)
    }

    private fun User?.convertToUserState(): UserState = this?.let {
        UserState.LoggedIn(it)
    } ?: UserState.LoggedOut

    companion object {
        private const val USERS_COLLECTION = "users"
    }
}

sealed interface UserState {
    data object LoggedOut : UserState
    data class LoggedIn(val user: User) : UserState
}
