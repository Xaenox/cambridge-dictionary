// RECONSTRUCTED control-based API for SearchTextField.
//
// The original file (~260 lines) was overwritten during the uiLib extraction
// refactor and is no longer recoverable from git or build artifacts. This is
// a reconstruction from:
//   - the first ~40 lines that were read before the overwrite
//   - the public API surface reported by an exploration agent
//   - rename traces in IDE local history (textFields → textField, etc.)
//
// Bodies of getBlockingOnClick / runWithLoading and the SearchTextFieldV2
// composable are *interpretations*, not the original source. The compiler
// likes them, but the runtime semantics may differ from the original
// (e.g. blocking strategy while isLoading, isError handling).
//
// The composable was renamed from SearchTextField to SearchTextFieldV2 so it
// can coexist with the parameter-based fun SearchTextField that all current
// call sites use.

package dev.xaenox.uilib.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField as Material3TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconBack
import dev.xaenox.uilib.components.icons.IconCross
import dev.xaenox.uilib.components.icons.IconSearch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ===== Capability interfaces =====

interface Errorable {
    val error: String?
}

interface Loadable {
    val isLoading: Boolean
}

interface Enableable {
    val isEnabled: Boolean
}

interface Validatable {
    val isValid: Boolean
}

interface Actionable<in T> {
    val onAction: (T) -> Unit
}

// ===== Models =====

data class Button<T>(
    override val isLoading: Boolean = false,
    override val isEnabled: Boolean = true,
    override val onAction: (T) -> Unit = {},
) : Loadable, Enableable, Actionable<T>

data class TextField(
    val text: String = "",
    val placeholder: String = "",
    override val error: String? = null,
    override val isEnabled: Boolean = true,
    override val isValid: Boolean = true,
    val onValueChange: (String) -> Unit = {},
) : Errorable, Enableable, Validatable

// ===== Controls =====

class ButtonControl<T>(initialButton: Button<T>) {
    val buttonState: MutableStateFlow<Button<T>> = MutableStateFlow(initialButton)

    fun update(transform: (Button<T>) -> Button<T>) {
        buttonState.update(transform)
    }
}

class TextFieldControl(initialTextField: TextField) {
    val textFieldState: MutableStateFlow<TextField> = MutableStateFlow(initialTextField)

    fun update(transform: (TextField) -> TextField) {
        textFieldState.update(transform)
    }
}

// ===== Helpers =====

@Composable
fun <T> getBlockingOnClick(buttonControl: ButtonControl<T>, param: T): () -> Unit {
    val button by buttonControl.buttonState.collectAsState()
    val scope: CoroutineScope = rememberCoroutineScope()
    return {
        if (!button.isLoading && button.isEnabled) {
            scope.launch {
                runWithLoading(buttonControl.buttonState) {
                    button.onAction(param)
                }
            }
        }
    }
}

@Composable
fun getBlockingOnClick(buttonControl: ButtonControl<Unit>): () -> Unit =
    getBlockingOnClick(buttonControl, Unit)

suspend fun <T> runWithLoading(
    buttonState: MutableStateFlow<Button<T>>,
    block: suspend () -> Unit,
) {
    buttonState.update { it.copy(isLoading = true) }
    try {
        block()
    } finally {
        buttonState.update { it.copy(isLoading = false) }
    }
}

// ===== Composables =====

@Composable
fun BackButton(onClick: () -> Unit) {
    Icon(
        IconBack,
        contentDescription = "back",
        modifier = Modifier
            .padding(8.dp)
            .iconButtonClickable(onClick = onClick),
    )
}

@Composable
fun SearchTextFieldV2(
    textFieldControl: TextFieldControl,
    searchClearButtonControl: ButtonControl<Unit>,
    backButtonControl: ButtonControl<Unit>?,
    modifier: Modifier = Modifier,
) {
    val textField by textFieldControl.textFieldState.collectAsState()

    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (backButtonControl != null) {
            BackButton(getBlockingOnClick(backButtonControl))
        }

        Material3TextField(
            value = textField.text,
            onValueChange = textField.onValueChange,
            leadingIcon = {
                Icon(
                    IconSearch,
                    contentDescription = "Search Icon",
                )
            },
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    text = textField.placeholder,
                    fontSize = 16.sp,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            enabled = textField.isEnabled,
            isError = !textField.isValid || textField.error != null,
            singleLine = true,
            colors = TextFieldDefaults.colors(
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                disabledContainerColor = Color.Gray.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.Gray.copy(alpha = 0.1f),
                focusedContainerColor = Color.Gray.copy(alpha = 0.1f),
            ),
            trailingIcon = {
                if (textField.text.isNotEmpty()) {
                    Icon(
                        imageVector = IconCross,
                        contentDescription = "Clear Icon",
                        modifier = Modifier.iconButtonClickable(
                            onClick = getBlockingOnClick(searchClearButtonControl),
                        ),
                    )
                }
            },
            modifier = modifier
                .fillMaxWidth()
                .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
        )
    }
}
