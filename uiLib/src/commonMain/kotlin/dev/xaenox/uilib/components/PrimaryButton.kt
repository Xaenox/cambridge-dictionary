package dev.xaenox.uilib.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Deprecated(
    message = "Use QButton from Quire DS instead.",
    replaceWith = ReplaceWith(
        "QButton",
        imports = ["dev.xaenox.uilib.components.QButton", "dev.xaenox.uilib.components.QButtonVariant"],
    ),
    level = DeprecationLevel.WARNING,
)
@Composable
fun PrimaryButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    PrimaryButton(
        isLoading = isLoading,
        onClick = onClick,
        modifier = modifier,
        isEnabled = isEnabled,
    ) {
        Text(text)
    }
}

@Deprecated(
    message = "Use QButton from Quire DS instead.",
    replaceWith = ReplaceWith(
        "QButton",
        imports = ["dev.xaenox.uilib.components.QButton", "dev.xaenox.uilib.components.QButtonVariant"],
    ),
    level = DeprecationLevel.WARNING,
)
@Composable
fun PrimaryButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = { if (isEnabled && !isLoading) onClick() },
        enabled = isEnabled,
        modifier = modifier,
    ) {
        if (isLoading) {
            LoadingIndicator()
        } else {
            content()
        }
    }
}

@Composable
private fun LoadingIndicator(modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        modifier = modifier.size(20.dp),
        strokeWidth = 2.dp,
        color = LocalContentColor.current,
    )
}
