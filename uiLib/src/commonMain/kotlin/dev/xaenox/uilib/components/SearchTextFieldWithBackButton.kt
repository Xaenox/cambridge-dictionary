package dev.xaenox.uilib.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.xaenox.uilib.components.icons.IconBack
import dev.xaenox.uilib.components.icons.IconCross
import dev.xaenox.uilib.components.icons.IconSearch

// The back-button pairing now happens at the call site:
// use QButton(variant = QButtonVariant.Icon) + QSearchField side by side in a Row.
@Deprecated(
    message = "Use QSearchField from Quire DS instead. Pair with QButton(variant = QButtonVariant.Icon) for the back action at the call site.",
    replaceWith = ReplaceWith(
        "QSearchField",
        imports = ["dev.xaenox.uilib.components.QSearchField"],
    ),
    level = DeprecationLevel.WARNING,
)
@Composable
fun SearchTextFieldWithBackButton(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    onBack: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Icon(
                IconBack,
                contentDescription = "back",
                modifier = Modifier
                    .padding(8.dp)
                    .iconButtonClickable(onClick = onBack),
            )
        }

        SearchTextField(
            text = text,
            onTextChange = onTextChange,
            placeholder = placeholder,
            error = error,
            isEnabled = isEnabled,
            isLoading = isLoading,
            modifier = modifier,
        )
    }
}

@Composable
private fun SearchTextField(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: @Composable ((Modifier) -> Unit)? = { SearchIcon(it) },
) {
    val isInteractive = isEnabled && !isLoading

    TextField(
        value = text,
        onValueChange = { new ->
            if (!isInteractive) return@TextField
            onTextChange(new)
        },
        leadingIcon = { leadingIcon?.invoke(Modifier) },
        trailingIcon = {
            if (text.isNotEmpty() && isInteractive) {
                ClearIcon(
                    Modifier.iconButtonClickable(onClick = { onTextChange("") }),
                )
            }
        },
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 16.sp,
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        shape = RoundedCornerShape(16.dp),
        enabled = isEnabled,
        isError = error != null,
        singleLine = true,
        colors = TextFieldDefaults.colors(
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            disabledContainerColor = Color.Gray.copy(alpha = 0.1f),
            unfocusedContainerColor = Color.Gray.copy(alpha = 0.1f),
            focusedContainerColor = Color.Gray.copy(alpha = 0.1f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
    )
}

@Composable
private fun SearchIcon(modifier: Modifier = Modifier) {
    Icon(
        IconSearch,
        contentDescription = "Search Icon",
        modifier = modifier,
    )
}

@Composable
private fun ClearIcon(modifier: Modifier = Modifier) {
    Icon(
        imageVector = IconCross,
        contentDescription = "Clear Icon",
        modifier = modifier,
    )
}
