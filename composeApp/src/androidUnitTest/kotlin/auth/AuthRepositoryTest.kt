package auth

import analytics.UserIdManager
import error.domain.ErrorHandler
import firebase.AuthError
import firebase.FirebaseAuthDataSource
import firebase.FirebaseFirestoreDataSource
import firebase.User
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import notifications.FCMTokenManager
import purchases.RevenueCatRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryTest {
    private val dispatcher = StandardTestDispatcher()
    private val firebase = mockk<FirebaseAuthDataSource>()
    private val firestore = mockk<FirebaseFirestoreDataSource>(relaxed = true)
    private val purchases = mockk<RevenueCatRepository>(relaxed = true)
    private val tokens = mockk<FCMTokenManager>(relaxed = true)
    private val userIds = mockk<UserIdManager>(relaxed = true)
    private val failure = AuthError("Authentication rejected")
    private lateinit var repository: AuthRepository

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { firebase.getUser() } returns null
        repository = AuthRepository(firebase, firestore, purchases, tokens, userIds, mockk<ErrorHandler>(relaxed = true))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun shouldPropagateEmailLoginFailure() = runTest(dispatcher) {
        coEvery { firebase.signInWithLoginPassword(any(), any()) } returns Result.failure(failure)
        assertSame(failure, assertFailsWith<AuthError> { repository.signInWithLoginPassword("test@example.com", "invalid") })
        assertNoLoginSideEffects()
    }

    @Test
    fun shouldPropagateSignupFailure() = runTest(dispatcher) {
        coEvery { firebase.signUpWithLoginPassword(any(), any()) } returns Result.failure(failure)
        assertSame(failure, assertFailsWith<AuthError> { repository.signUpWithLoginPassword("test@example.com", "invalid") })
        assertNoLoginSideEffects()
    }

    @Test
    fun shouldPropagateGoogleLoginFailure() = runTest(dispatcher) {
        coEvery { firebase.signInWithGoogle(any(), any()) } returns Result.failure(failure)
        assertSame(failure, assertFailsWith<AuthError> { repository.signInWithGoogle("test-token", null) })
        assertNoLoginSideEffects()
    }

    @Test
    fun shouldPropagateAppleLoginFailure() = runTest(dispatcher) {
        coEvery { firebase.signInWithApple() } returns Result.failure(failure)
        assertSame(failure, assertFailsWith<AuthError> { repository.signInWithApple() })
        assertNoLoginSideEffects()
    }

    @Test
    fun shouldHandleDomainAuthErrorAsAnException() {
        assertIs<Exception>(failure)
    }

    @Test
    fun shouldEstablishSessionAfterSuccessfulLogin() = runTest(dispatcher) {
        val user = User("user-id", "Test", "test@example.com", null)
        coEvery { firebase.signInWithLoginPassword(any(), any()) } returns Result.success(user)
        coEvery { firestore.exists(any(), any()) } returns true
        coEvery { tokens.getCachedToken() } returns "test-fcm-token"

        repository.signInWithLoginPassword("test@example.com", "test-password")

        assertSame(user, assertIs<UserState.LoggedIn>(repository.userState.value).user)
        coVerify(exactly = 1) { purchases.identify("user-id") }
    }

    private fun assertNoLoginSideEffects() {
        assertIs<UserState.LoggedOut>(repository.userState.value)
        coVerify(exactly = 0) { firestore.exists(any(), any()) }
        coVerify(exactly = 0) { purchases.identify(any()) }
    }
}
