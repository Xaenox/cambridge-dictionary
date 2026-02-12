package components

import IconSearch
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import components.icons.IconCross
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
fun SearchTextFieldPreview() {
    var text by remember { mutableStateOf("") }
    Column {
        SearchTextField(searchQuery = text, onValueChange = { text = it })
        SearchTextField(searchQuery = text, onValueChange = { text = it })
        Box(
            Modifier
                .height(100.dp)
                .fillMaxWidth()
                .padding(top = 16.dp)
                .insetClickable(
                    scaleFactor = 0.98f,
                    pressDepth = 3.dp,
                    onClick = { }
                )
        )
    }
}

@Composable
fun SearchTextField(
    modifier: Modifier = Modifier.fillMaxWidth(),
    searchQuery: String = "",
    isEnabled: Boolean = true,
    placeholder: String = "",
    textFieldColor: Color = Theme.surfaceBase,
    textFieldShape: Shape = RoundedCornerShape(16.dp),
    onValueChange: (String) -> Unit = {},
    textStyle: TextStyle = LocalTextStyle.current,
    onClearClick: () -> Unit = {},
) {
    val source = remember { MutableInteractionSource() }
    val isFocused by source.collectIsFocusedAsState()
    val iconSize = with(LocalDensity.current) { 24.dp.toPx() }


    BasicTextField(
        value = searchQuery,
        modifier =
            modifier
                .defaultMinSize(
                    minWidth = TextFieldDefaults.MinWidth,
                    minHeight = TextFieldDefaults.MinHeight
                )
                .background(Theme.surfaceBase, shape = RoundedCornerShape(16.dp)),
        onValueChange = onValueChange,
        enabled = isEnabled,
        readOnly = false,
        textStyle = textStyle,
        cursorBrush = SolidColor(TextFieldDefaults.colors().cursorColor),
        visualTransformation = VisualTransformation.None,
        keyboardOptions = KeyboardOptions.Default,
        keyboardActions = KeyboardActions.Default,
        interactionSource = source,
        singleLine = true,
        maxLines = 1,
        minLines = 1,
        decorationBox = {
            DecorationBox(
                it,
                searchQuery,
                isFocused,
                iconSize,
                textFieldColor,
                textFieldShape,
                placeholder = {
                    Text(placeholder)
                },
                onClearClick = onClearClick
            )
        }

    )

}

typealias ComposableFun = @Composable () -> Unit

@Composable
fun DecorationBox(
    innerTextField: ComposableFun,
    text: String,
    isFocused: Boolean,
    iconSize: Float,
    textFieldColor: Color,
    textFieldShape: Shape,
    placeholder: ComposableFun = {},
    onClearClick: () -> Unit = {}
) {
    val isEmpty by derivedStateOf { text.isEmpty() }
    val isEmptyTransition = updateTransition(targetState = isEmpty, label = "Is empty Transition")
    val isFocusedTransition = updateTransition(targetState = isFocused, label = "Is focused Transition")

    val iconTint by isFocusedTransition.animateColor(
        label = "Search Icon Tint",
        targetValueByState = { if (isFocused) Theme.surfaceAccent else Theme.surfaceOnAccent },
        transitionSpec = {
            tween(
                durationMillis = 350,
                easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
            )
        }
    )

    val searchIconScale by isFocusedTransition.animateFloat(
        label = "Search Icon Scale",
        targetValueByState = { if (isFocused) 0.85f else 1.0f },
        transitionSpec = {
            tween(
                durationMillis = 350,
                easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
            )
        }
    )

    val searchIconOffset by isEmptyTransition.animateInt(
        label = "Search Icon Offset",
        transitionSpec = {
            spring(stiffness = StiffnessVeryLows)
        },
        targetValueByState = { isEmpty ->
            if (isEmpty) 0 else (iconSize * 2).toInt()
        },
    )

    val searchIconAlpha by isEmptyTransition.animateFloat(
        label = "Search Icon Alpha",
        targetValueByState = { isEmpty ->
            if (isEmpty) 1.0f else 0.0f
        },
        transitionSpec = {
            spring(stiffness = StiffnessVeryLows)
        }
    )

    val clearIconOffset by isEmptyTransition.animateInt(
        label = "Clear Icon Offset",
        transitionSpec = {
            spring(stiffness = StiffnessVeryLows)
        },
        targetValueByState = { isEmpty ->
            if (isEmpty) iconSize.toInt() else 0
        },
    )

    val clearIconAlpha by isEmptyTransition.animateFloat(
        label = "Clear Icon Alpha",
        targetValueByState = { isEmpty ->
            if (isEmpty) 0.0f else 1.0f
        },
        transitionSpec = {
            spring(stiffness = StiffnessVeryLows)
        }
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .background(textFieldColor, textFieldShape)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val realWidth = placeable.width
                    val newWidth = (realWidth - searchIconOffset).coerceAtLeast(0)

                    layout(newWidth, placeable.height) {
                        placeable.place(
                            -searchIconOffset,
                            0
                        )
                    }
                }
                .graphicsLayer {
                    scaleX = searchIconScale
                    scaleY = searchIconScale
                    alpha = searchIconAlpha
                }
        ) {
            Icon(
                imageVector = IconSearch,
                tint = iconTint,
                contentDescription = "Search Icon",
                modifier = Modifier
            )

            Spacer(modifier = Modifier.width(8.dp))
        }


        Box(
            Modifier
                .weight(1f)
        ) {
            isFocusedTransition.AnimatedVisibility(
                visible = { !it },
                enter = fadeIn(
                    tween(
                        durationMillis = 350,
                        easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
                    )
                ) + scaleIn(
                    tween(
                        durationMillis = 350,
                        easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
                    )
                ),
                exit = fadeOut(
                    tween(
                        durationMillis = 350,
                        easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
                    )
                ) + scaleOut(
                    tween(
                        durationMillis = 350,
                        easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
                    )
                )
            ) {
                placeholder()
            }

            innerTextField()
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = IconCross,
            contentDescription = "Clear Icon",
            tint = iconTint,
            modifier = Modifier
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val newWidth = (placeable.width - clearIconOffset).coerceAtLeast(0)

                    layout(newWidth, placeable.height) {
                        placeable.place(
                            clearIconOffset,
                            0
                        )
                    }
                }
                .graphicsLayer {
                    alpha = clearIconAlpha
                }
                .iconButtonClickable(onClick = onClearClick)
        )
    }
}

const val StiffnessVeryLows = 100f