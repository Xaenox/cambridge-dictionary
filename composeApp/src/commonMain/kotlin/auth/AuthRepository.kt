package auth

import analytics.UserIdManager
import error.domain.ErrorHandler
import firebase.FirebaseAuthDataSource
import firebase.FirebaseFirestoreDataSource
import firebase.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.Clock
import notifications.FCMTokenManager
import purchases.RevenueCatRepository
import utils.Logger
import utils.safeLaunch

class AuthRepository(
    private val firebaseAuthDataSource: FirebaseAuthDataSource,
    private val firebaseFirestoreDataSource: FirebaseFirestoreDataSource,
    private val revenueCatRepository: RevenueCatRepository,
    private val fcmTokenManager: FCMTokenManager,
    private val userIdManager: UserIdManager,
    private val errorHandler: ErrorHandler
) {
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    val userState = MutableStateFlow(firebaseAuthDataSource.getUser().convertToUserState())

    init {
        coroutineScope.safeLaunch(errorHandler = errorHandler) {
            val state = userState.value
            when (state) {
                is UserState.LoggedIn -> {
                    userIdManager.setUserId(state.user.id)
                }

                is UserState.LoggedOut -> {
                    userIdManager.setUserId(null)
                }
            }
        }
    }

    suspend fun signInWithGoogle(idToken: String, accessToken: String?) {
        firebaseAuthDataSource.signInWithGoogle(idToken, accessToken)
            .getOrThrow()
            .let { handleSuccessfulAuth(it) }
    }

    suspend fun signInWithApple() {
        firebaseAuthDataSource.signInWithApple()
            .getOrThrow()
            .let { handleSuccessfulAuth(it) }
    }

    suspend fun signInWithLoginPassword(email: String, password: String) {
        firebaseAuthDataSource.signInWithLoginPassword(email, password)
            .getOrThrow()
            .let { handleSuccessfulAuth(it) }
    }

    suspend fun signUpWithLoginPassword(email: String, password: String) {
        firebaseAuthDataSource.signUpWithLoginPassword(email, password)
            .getOrThrow()
            .let { handleSuccessfulAuth(it) }
    }

    suspend fun passwordReset(email: String) {
        firebaseAuthDataSource.resetPassword(email)
    }

    suspend fun logout() {
        firebaseAuthDataSource.logout()
        revenueCatRepository.logout()

        userIdManager.setUserId(null)

        updateUserState()
    }

    suspend fun deleteAccount() {
        firebaseAuthDataSource.deleteMe()
        revenueCatRepository.reset()

        // When deleting an account, we want to track the user as anonymous
        // First clear the authenticated user ID
        userIdManager.setUserId(null)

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

        userIdManager.setUserId(user.id)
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
            userIdManager.setUserId(null)
        }
    }

    private suspend fun updateUserToken(userId: String) {
        // Сначала проверяем кэшированный токен
        val cachedToken = fcmTokenManager.getCachedToken()

        if (cachedToken != null) {
            // Если есть кэшированный токен - используем его
            updateUserFcmToken(userId, cachedToken)
        } else {
            // Иначе получаем свежий токен и сохраняем его
            val freshToken = fcmTokenManager.getToken()
            fcmTokenManager.saveTokenLocally(freshToken)
            updateUserFcmToken(userId, freshToken)
        }
    }

    /**
     * Обработка нового FCM токена.
     * Вызывается из FirebaseMessagingService.onNewToken().
     *
     * 1. Всегда сохраняет токен локально
     * 2. Если пользователь залогинен - отправляет на сервер
     * 3. Если не залогинен - токен будет отправлен при следующем логине
     */
    suspend fun handleNewFCMToken(token: String) {
        try {
            // 1. ВСЕГДА сохранять токен локально (критично!)
            fcmTokenManager.saveTokenLocally(token)

            // 2. Если пользователь залогинен - отправить на сервер
            val currentUser = firebaseAuthDataSource.getUser()
            if (currentUser != null) {
                updateUserFcmToken(currentUser.id, token)
            }
            // 3. Если НЕ залогинен - токен уже сохранен локально,
            // он будет отправлен на сервер при следующем логине
        } catch (e: Exception) {
            // Токен уже сохранен локально, просто логируем ошибку
            errorHandler.handle(e)
        }
    }

    /**
     * Синхронизация FCM токена при старте приложения.
     * Проверяет, изменился ли токен, и если да - обновляет его на сервере.
     * Вызывается при запуске приложения в MainActivity/RootComponent.
     */
    suspend fun syncFCMToken() {
        try {
            Logger.d("Syncing FCM token")
            val currentUser = firebaseAuthDataSource.getUser()
            if (currentUser != null) {
                val cachedToken = fcmTokenManager.getCachedToken()
                val freshToken = fcmTokenManager.getToken()

                // Если токены отличаются или кэш пуст - обновляем
                if (cachedToken != freshToken) {
                    fcmTokenManager.saveTokenLocally(freshToken)
                    updateUserFcmToken(currentUser.id, freshToken)
                }
            }
        } catch (e: Exception) {
            errorHandler.handle(e)
        }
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
