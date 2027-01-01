package dev.xaenox.uilib.foundation

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Completes one confirmed row click after its visible feedback, scoped to the UI owner. */
internal class QClickFeedback(
    private val scope: CoroutineScope,
    private val source: MutableInteractionSource,
) {
    private var pending: Job? = null
    val isPending: Boolean get() = pending?.isActive == true

    fun click(feedbackMillis: Long, onClick: () -> Unit): Job? {
        if (isPending) return null
        if (feedbackMillis <= 0) {
            onClick()
            return null
        }
        return scope.launch {
            // Scroll containers can emit Press/Release in the same frame for a quick tap.
            // Replay a confirmed press so at least one full visual phase precedes navigation.
            val press = PressInteraction.Press(Offset.Zero)
            var released = false
            try {
                source.emit(press)
                delay(feedbackMillis)
                source.emit(PressInteraction.Release(press))
                released = true
                onClick()
            } finally {
                if (!released) source.tryEmit(PressInteraction.Cancel(press))
            }
        }.also { pending = it }
    }

    fun cancel() {
        pending?.cancel()
    }
}
