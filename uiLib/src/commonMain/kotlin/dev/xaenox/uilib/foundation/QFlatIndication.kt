package dev.xaenox.uilib.foundation

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import kotlinx.coroutines.launch

class QFlatIndication(
    private val hoverColor: Color,
    private val pressedColor: Color,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        QFlatIndicationNode(interactionSource, hoverColor, pressedColor)

    override fun equals(other: Any?): Boolean =
        other is QFlatIndication &&
            other.hoverColor == hoverColor &&
            other.pressedColor == pressedColor

    override fun hashCode(): Int = 31 * hoverColor.hashCode() + pressedColor.hashCode()
}

private class QFlatIndicationNode(
    private val interactionSource: InteractionSource,
    private val hoverColor: Color,
    private val pressedColor: Color,
) : Modifier.Node(), DrawModifierNode {

    private var isHovered = false
    private var isPressed = false

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is HoverInteraction.Enter -> { isHovered = true; invalidateDraw() }
                    is HoverInteraction.Exit -> { isHovered = false; invalidateDraw() }
                    is PressInteraction.Press -> { isPressed = true; invalidateDraw() }
                    is PressInteraction.Release -> { isPressed = false; invalidateDraw() }
                    is PressInteraction.Cancel -> { isPressed = false; invalidateDraw() }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val overlay = when {
            isPressed -> pressedColor
            isHovered -> hoverColor
            else -> Color.Transparent
        }
        if (overlay != Color.Transparent) drawRect(overlay)
        drawContent()
    }
}
