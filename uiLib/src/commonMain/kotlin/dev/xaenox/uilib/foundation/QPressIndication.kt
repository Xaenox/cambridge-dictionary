package dev.xaenox.uilib.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Animated flat overlay indication — a tinted layer that fades in fast on press and
 * eases out on release ("iOS tap highlight").
 *
 * It draws a full-bounds overlay *over* the node content, so it correctly tints a
 * component's background/border regardless of modifier order. Rounded corners are
 * honoured when the clickable surface is clipped to a shape beforehand.
 *
 * Note: this indication does NOT scale. Whole-component scaling must wrap the entire
 * visual (background included), which a draw-only indication cannot do — use
 * `Modifier.pressScale` at the component root for that.
 */
class QPressIndication(
    private val hoverColor: Color,
    private val pressedColor: Color,
    private val pressInSpec: AnimationSpec<Float>,
    private val releaseSpec: AnimationSpec<Float>,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        QPressIndicationNode(interactionSource, hoverColor, pressedColor, pressInSpec, releaseSpec)

    override fun equals(other: Any?): Boolean =
        other is QPressIndication &&
            other.hoverColor == hoverColor &&
            other.pressedColor == pressedColor &&
            other.pressInSpec == pressInSpec &&
            other.releaseSpec == releaseSpec

    override fun hashCode(): Int {
        var result = hoverColor.hashCode()
        result = 31 * result + pressedColor.hashCode()
        result = 31 * result + pressInSpec.hashCode()
        result = 31 * result + releaseSpec.hashCode()
        return result
    }
}

private class QPressIndicationNode(
    private val interactionSource: InteractionSource,
    private val hoverColor: Color,
    private val pressedColor: Color,
    private val pressInSpec: AnimationSpec<Float>,
    private val releaseSpec: AnimationSpec<Float>,
) : Modifier.Node(), DrawModifierNode {

    private var pressJob: Job? = null
    private val press = Animatable(0f)
    private val hover = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                // Finish the brief press feedback before fading; cancelled gestures reset.
                when (interaction) {
                    is PressInteraction.Press -> {
                        pressJob?.cancel()
                        pressJob = coroutineScope.launch { press.animateTo(1f, pressInSpec) }
                    }
                    is PressInteraction.Release -> {
                        val entering = pressJob
                        pressJob = coroutineScope.launch {
                            entering?.join()
                            press.animateTo(0f, releaseSpec)
                        }
                    }
                    is PressInteraction.Cancel -> {
                        pressJob?.cancel()
                        pressJob = coroutineScope.launch { press.animateTo(0f, releaseSpec) }
                    }
                    is HoverInteraction.Enter -> coroutineScope.launch { hover.animateTo(1f, pressInSpec) }
                    is HoverInteraction.Exit -> coroutineScope.launch { hover.animateTo(0f, releaseSpec) }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        // Reading the Animatable values here is snapshot-observed, so the draw pass
        // re-runs on every animation frame without an explicit invalidateDraw().
        val h = hover.value
        if (h > 0f) drawRect(color = hoverColor, alpha = h)
        val p = press.value
        if (p > 0f) drawRect(color = pressedColor, alpha = p)
    }
}
