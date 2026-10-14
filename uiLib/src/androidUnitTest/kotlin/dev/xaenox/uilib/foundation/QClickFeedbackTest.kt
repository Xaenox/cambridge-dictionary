package dev.xaenox.uilib.foundation

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlin.test.*

class QClickFeedbackTest {
    @Test
    fun should_show_press_before_navigation_on_a_quick_tap() = runBlocking {
        val source = MutableInteractionSource()
        val pressed = CompletableDeferred<Unit>()
        val collector = launch(start = CoroutineStart.UNDISPATCHED) {
            source.interactions.collect { if (it is PressInteraction.Press) pressed.complete(Unit) }
        }
        val feedback = QClickFeedback(this, source)
        var navigated = false
        val pending = feedback.click(120) { navigated = true }
        assertFalse(navigated, "Navigation must wait while the row shows its press")
        withTimeout(1_000) { pressed.await() }
        assertFalse(navigated)
        pending?.join()
        assertTrue(navigated)
        collector.cancelAndJoin()
    }

    @Test
    fun should_perform_only_one_action_for_repeated_taps_during_feedback() = runBlocking {
        val feedback = QClickFeedback(this, MutableInteractionSource())
        var actions = 0
        val pending = feedback.click(120) { actions++ }
        feedback.click(120) { actions++ }
        pending?.join()
        assertEquals(1, actions)
    }

    @Test
    fun should_cancel_pending_navigation_when_disabled_or_disposed() = runBlocking {
        val owner = CoroutineScope(coroutineContext + Job())
        val source = MutableInteractionSource()
        val events = Channel<Any>(Channel.UNLIMITED)
        val collector = launch(start = CoroutineStart.UNDISPATCHED) {
            source.interactions.collect { events.send(it) }
        }
        val feedback = QClickFeedback(owner, source)
        var actions = 0
        val disabledClick = feedback.click(120) { actions++ }
        assertIs<PressInteraction.Press>(withTimeout(1_000) { events.receive() })
        feedback.cancel()
        disabledClick?.join()
        assertIs<PressInteraction.Cancel>(withTimeout(1_000) { events.receive() })
        assertEquals(0, actions)
        val disposedClick = feedback.click(120) { actions++ }
        assertIs<PressInteraction.Press>(withTimeout(1_000) { events.receive() })
        owner.cancel()
        disposedClick?.join()
        assertIs<PressInteraction.Cancel>(withTimeout(1_000) { events.receive() })
        assertEquals(0, actions)
        collector.cancelAndJoin()
    }

    @Test
    fun should_keep_the_confirmed_action_when_row_content_changes() = runBlocking {
        val feedback = QClickFeedback(this, MutableInteractionSource())
        var openedWord = ""
        var rowAction: () -> Unit = { openedWord = "original" }
        val pending = feedback.click(120, rowAction)
        rowAction = { openedWord = "replacement" }
        pending?.join()
        assertEquals("original", openedWord)
        feedback.click(0, rowAction)
        assertEquals("replacement", openedWord)
    }

    @Test
    fun should_act_immediately_without_motion_delay() = runBlocking {
        val feedback = QClickFeedback(this, MutableInteractionSource())
        var actions = 0
        feedback.click(0) { actions++ }
        assertEquals(1, actions)
    }
}
