package dev.xaenox.uilib.foundation

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.*
import dev.xaenox.uilib.theme.Quire
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

/**
 * Keeps a completed quick tap visible for the minimum feedback interval.
 * Cancelled gestures reset immediately. This never delays or replays the action.
 */
@Composable
fun rememberQPressed(source: InteractionSource, enabled: Boolean = true): State<Boolean> {
    val motion = Quire.motion
    val pressed = remember(source) { mutableStateOf(false) }
    LaunchedEffect(source, enabled, motion.enabled, motion.minimumPressMillis) {
        pressed.value = false
        if (!enabled) return@LaunchedEffect
        var release: Job? = null
        var active: PressInteraction.Press? = null
        var started = TimeSource.Monotonic.markNow()
        source.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    release?.cancel()
                    active = interaction
                    started = TimeSource.Monotonic.markNow()
                    pressed.value = true
                }
                is PressInteraction.Release -> if (interaction.press == active) {
                    active = null
                    release = launch {
                        val remaining = if (motion.enabled) {
                            (motion.minimumPressMillis - started.elapsedNow().inWholeMilliseconds).coerceAtLeast(0)
                        } else 0
                        delay(remaining)
                        pressed.value = false
                    }
                }
                is PressInteraction.Cancel -> if (interaction.press == active) {
                    release?.cancel()
                    active = null
                    pressed.value = false
                }
            }
        }
    }
    return pressed
}
