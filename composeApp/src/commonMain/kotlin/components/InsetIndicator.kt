package components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Inset/Press-in indication that creates a "pushed into surface" effect
 * Uses modern Modifier.Node API (not deprecated IndicationInstance)
 */
class InsetIndication(
    private val cornerRadius: Dp = 12.dp,
    private val shadowColor: Color = Color.Black,
    private val pressDepth: Dp = 3.dp,
    private val scaleFactor: Float = 0.98f
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return InsetIndicationNode(
            interactionSource = interactionSource,
            cornerRadius = cornerRadius,
            shadowColor = shadowColor,
            pressDepth = pressDepth,
            scaleFactor = scaleFactor
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is InsetIndication) return false
        return cornerRadius == other.cornerRadius &&
                shadowColor == other.shadowColor &&
                pressDepth == other.pressDepth &&
                scaleFactor == other.scaleFactor
    }

    override fun hashCode(): Int {
        var result = cornerRadius.hashCode()
        result = 31 * result + shadowColor.hashCode()
        result = 31 * result + pressDepth.hashCode()
        result = 31 * result + scaleFactor.hashCode()
        return result
    }
}

private class InsetIndicationNode(
    private val interactionSource: InteractionSource,
    private val cornerRadius: Dp,
    private val shadowColor: Color,
    private val pressDepth: Dp,
    private val scaleFactor: Float
) : Modifier.Node(), DrawModifierNode {

    private val animatedDepth = Animatable(0f)
    private val animatedScale = Animatable(1f)

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collectLatest { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        launch {
                            animatedDepth.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessHigh
                                )
                            )
                        }
                        launch {
                            animatedScale.animateTo(
                                targetValue = scaleFactor,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    }
                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> {
                        launch {
                            animatedDepth.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        launch {
                            animatedScale.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val depth = animatedDepth.value
        val scale = animatedScale.value

        // Масштабируем содержимое
//        scale(scale, scale, Offset(size.width / 2, size.height / 2)) {
            this@draw.drawContent()
//        }

        if (depth > 0f) {
            gradientBorderFromEdges(
                cornerRadius = cornerRadius,
                strokeWidth = pressDepth * depth,
                outerColor = Color.Black.copy(alpha = 0.8f),
                innerColor = Color.Black.copy(alpha = 0f)
            )
        }
    }
}

/**
 * Inset/press-in style clickable - element appears to be pushed into the surface
 */
fun Modifier.insetClickable(
    cornerRadius: Dp = 12.dp,
    shadowColor: Color = Color.Black,
    pressDepth: Dp = 3.dp,
    scaleFactor: Float = 0.98f,
    enabled: Boolean = true,
    backgroundColor: Color = Color.Gray,
    onClick: () -> Unit
) = composed {
    val indication = remember(cornerRadius, shadowColor, pressDepth, scaleFactor) {
        InsetIndication(
            cornerRadius = cornerRadius,
            shadowColor = shadowColor,
            pressDepth = pressDepth,
            scaleFactor = scaleFactor
        )
    }

    this
        .clip(RoundedCornerShape(cornerRadius))
        .background(backgroundColor)
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = indication,
            enabled = enabled,
            onClick = onClick
        )
}


fun ContentDrawScope.gradientBorderFromEdges(
    cornerRadius: Dp = 16.dp,
    strokeWidth: Dp = 8.dp,
    outerColor: Color = Color.White,
    innerColor: Color = Color.Transparent
) {
    val stroke = strokeWidth.toPx()
    val radius = cornerRadius.toPx()
    val innerRadius = (radius - stroke).coerceAtLeast(0f)

    val outerPath = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(0f, 0f, size.width, size.height),
                cornerRadius = CornerRadius(radius, radius)
            )
        )
    }

    val innerPath = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(
                    stroke, stroke,
                    size.width - stroke, size.height - stroke
                ),
                cornerRadius = CornerRadius(innerRadius, innerRadius)
            )
        )
    }

    val borderPath = Path().apply {
        op(outerPath, innerPath, PathOperation.Difference)
    }

    clipPath(borderPath) {
        // Сначала углы (они будут под сторонами в зоне перекрытия)

        // Top-left
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to innerColor,
                    (innerRadius / radius) to innerColor,
                    1f to outerColor
                ),
                center = Offset(radius, radius),
                radius = radius
            ),
            topLeft = Offset(0f, 0f),
            size = Size(radius, radius)
        )

        // Top-right
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to innerColor,
                    (innerRadius / radius) to innerColor,
                    1f to outerColor
                ),
                center = Offset(size.width - radius, radius),
                radius = radius
            ),
            topLeft = Offset(size.width - radius, 0f),
            size = Size(radius, radius)
        )

        // Bottom-right
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to innerColor,
                    (innerRadius / radius) to innerColor,
                    1f to outerColor
                ),
                center = Offset(size.width - radius, size.height - radius),
                radius = radius
            ),
            topLeft = Offset(size.width - radius, size.height - radius),
            size = Size(radius, radius)
        )

        // Bottom-left
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to innerColor,
                    (innerRadius / radius) to innerColor,
                    1f to outerColor
                ),
                center = Offset(radius, size.height - radius),
                radius = radius
            ),
            topLeft = Offset(0f, size.height - radius),
            size = Size(radius, radius)
        )

        // Потом стороны с небольшим перекрытием поверх углов
        val overlap = 0.1f

        // Верх
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(outerColor, innerColor),
                startY = 0f,
                endY = stroke
            ),
            topLeft = Offset(radius - overlap, 0f),
            size = Size(size.width - radius * 2 + overlap * 2, stroke)
        )

        // Низ
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(innerColor, outerColor),
                startY = size.height - stroke,
                endY = size.height
            ),
            topLeft = Offset(radius - overlap, size.height - stroke),
            size = Size(size.width - radius * 2 + overlap * 2, stroke)
        )

        // Лево
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(outerColor, innerColor),
                startX = 0f,
                endX = stroke
            ),
            topLeft = Offset(0f, radius - overlap),
            size = Size(stroke, size.height - radius * 2 + overlap * 2)
        )

        // Право
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(innerColor, outerColor),
                startX = size.width - stroke,
                endX = size.width
            ),
            topLeft = Offset(size.width - stroke, radius - overlap),
            size = Size(stroke, size.height - radius * 2 + overlap * 2)
        )
    }
}
