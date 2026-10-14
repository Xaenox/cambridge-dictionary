package dev.xaenox.uilib.haptics

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * Semantic haptic feedback intents — decoupled from any platform API so call sites
 * stay backend-agnostic. The concrete backend is provided via [LocalQHaptics] in the
 * theme and can be swapped (e.g. for a richer expect/actual iOS implementation) without
 * touching callers.
 */
enum class QHapticType { Press, Tap, Confirm }

interface QHaptics {
    fun perform(type: QHapticType)
}

/** Default when no theme is present (e.g. isolated previews). Does nothing. */
object NoopQHaptics : QHaptics {
    override fun perform(type: QHapticType) = Unit
}

val LocalQHaptics = staticCompositionLocalOf<QHaptics> { NoopQHaptics }

/**
 * v1 backend: wraps Compose Multiplatform's built-in [HapticFeedback]. Zero platform
 * code; maps semantic intents onto the cross-platform-safe [HapticFeedbackType] values.
 */
internal class CmpQHaptics(private val haptic: HapticFeedback) : QHaptics {
    override fun perform(type: QHapticType) {
        haptic.performHapticFeedback(type.toCompose())
    }
}

private fun QHapticType.toCompose(): HapticFeedbackType = when (this) {
    QHapticType.Press -> HapticFeedbackType.TextHandleMove
    QHapticType.Tap -> HapticFeedbackType.TextHandleMove
    QHapticType.Confirm -> HapticFeedbackType.LongPress
}
