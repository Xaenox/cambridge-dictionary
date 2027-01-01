package feedback

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import feedback.domain.SendFeedbackUseCase
import feedback.presentation.DefaultFeedbackComponent
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FeedbackComponentTest {
    private val dispatcher = StandardTestDispatcher()
    private val send = mockk<SendFeedbackUseCase>()

    @BeforeTest
    fun setUp() { Dispatchers.setMain(dispatcher) }

    @AfterTest
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun shouldRejectBlankMessageWithoutSendingEmail() = runTest(dispatcher) {
        val component = component()
        component.onMessageChanged("   ")
        component.onSubmitClicked()
        runCurrent()

        assertNotNull(component.state.value.error)
        assertFalse(component.state.value.isSending)
        coVerify(exactly = 0) { send.invoke(any(), any()) }
    }

    @Test
    fun shouldShowSendingThenSuccessWithoutRealEmail() = runTest(dispatcher) {
        val completion = CompletableDeferred<Unit>()
        coEvery { send.invoke(any(), any()) } coAnswers { completion.await() }
        val component = component()
        component.onMessageChanged("Test feedback")
        component.onSubmitClicked()
        runCurrent()
        assertTrue(component.state.value.isSending)
        assertFalse(component.state.value.isSuccess)

        completion.complete(Unit)
        runCurrent()

        assertTrue(component.state.value.isSuccess)
        assertFalse(component.state.value.isSending)
        assertNull(component.state.value.error)
    }

    @Test
    fun shouldPreserveMessageOnFailureAndAllowRetry() = runTest(dispatcher) {
        coEvery { send.invoke(any(), any()) } throws IllegalStateException("Offline")
        val component = component()
        component.onMessageChanged("Test feedback")
        component.onSubmitClicked()
        runCurrent()

        assertEquals("Test feedback", component.state.value.message)
        assertEquals("Offline", component.state.value.error)
        assertFalse(component.state.value.isSending)
        assertFalse(component.state.value.isSuccess)

        coEvery { send.invoke(any(), any()) } returns Unit
        component.onSubmitClicked()
        runCurrent()

        assertTrue(component.state.value.isSuccess)
        assertNull(component.state.value.error)
    }

    private fun component() = DefaultFeedbackComponent(
        DefaultComponentContext(LifecycleRegistry()), send, {},
    )
}
