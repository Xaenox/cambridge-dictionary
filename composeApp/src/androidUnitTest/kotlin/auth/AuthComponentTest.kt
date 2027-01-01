package auth

import analytics.AnalyticsTracker
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import com.arkivanov.essenty.lifecycle.destroy
import error.domain.ErrorHandler
import error.domain.UserCancelledException
import firebase.AuthError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuthComponentTest {
    private val dispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val repository = mockk<AuthRepository>(relaxed = true)
    private val google = mockk<GoogleAuthUiProvider>()
    private val errors = mockk<ErrorHandler>(relaxed = true)
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)
    private val outputs = mutableListOf<AuthComponent.Output>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        lifecycle.create()
    }

    @AfterTest
    fun tearDown() {
        lifecycle.destroy()
        Dispatchers.resetMain()
    }

    @Test
    fun shouldReportEmailFailureAndStopLoadingWithoutLeavingScreen() = runTest(dispatcher) {
        val failure = AuthError("Invalid credentials")
        coEvery { repository.signInWithLoginPassword(any(), any()) } throws failure
        val component = component()
        component.onLoginChanged("test@example.com")
        component.onPasswordChanged("invalid-password")
        component.onLoginClicked()
        runCurrent()

        assertTrue(outputs.isEmpty())
        assertFalse(component.state.value.mainButton.isLoading)
        coVerify { errors.handle(failure, any(), any(), true) }
        verify(exactly = 0) { analytics.logEvent("auth_email_login_success", any()) }
    }

    @Test
    fun shouldReportGoogleProviderFailureAndAllowRetry() = runTest(dispatcher) {
        val failure = IllegalStateException("Provider unavailable")
        coEvery { google.signIn() } returns Result.failure(failure)
        val component = component()
        component.onGoogleAuthClicked()
        runCurrent()

        assertTrue(outputs.isEmpty())
        assertFalse(component.state.value.googleButton.isLoading)
        coVerify { errors.handle(failure, any(), any(), true) }
        verify(exactly = 0) { analytics.logEvent("auth_google_login_success", any()) }

        coEvery { google.signIn() } returns Result.success(GoogleSignInData("test-token"))
        component.onGoogleAuthClicked()
        runCurrent()

        assertEquals(listOf<AuthComponent.Output>(AuthComponent.Output.OnLoginFinished), outputs)
        assertFalse(component.state.value.googleButton.isLoading)
    }

    @Test
    fun shouldTreatGoogleCancellationAsCancellationWithoutErrorOrNavigation() = runTest(dispatcher) {
        coEvery { google.signIn() } returns Result.failure(UserCancelledException())
        val component = component()
        component.onGoogleAuthClicked()
        runCurrent()

        assertTrue(outputs.isEmpty())
        assertFalse(component.state.value.googleButton.isLoading)
        coVerify(exactly = 0) { errors.handle(any(), any(), any(), any()) }
        verify(exactly = 0) { analytics.logEvent("auth_google_login_success", any()) }
    }

    private fun component() = DefaultAuthComponent(
        DefaultComponentContext(lifecycle), repository, google, mockk(relaxed = true),
        errors, analytics, outputs::add,
    )
}
