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

@Deprecated(
    message = "Use QSearchField from Quire DS instead.",
    replaceWith = ReplaceWith(
        "QSearchField",
        imports = ["dev.xaenox.uilib.components.QSearchField"],
    ),
    level = DeprecationLevel.WARNING,
)
@Composable
fun SearchTextField(
    searchQuery: String,
    onValueChange: (String) -> Unit,
    onSearchCleared: () -> Unit,
    onBackButton: (() -> Unit)? = null,
    isEnabled: Boolean = true,
    placeholder: String = "",
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        onBackButton?.let {
            Icon(
                IconBack,
                contentDescription = "back",
                modifier = Modifier
                    .padding(8.dp)
                    .iconButtonClickable(onClick = it)
            )
        }

        TextField(
            value = searchQuery,
            onValueChange = onValueChange,
            leadingIcon = {
                Icon(
                    IconSearch,
                    contentDescription = "Search Icon"
                )
            },
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    text = placeholder,
                    fontSize = 16.sp,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            enabled = isEnabled,
            singleLine = true,
            colors = TextFieldDefaults.colors(
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                disabledContainerColor = Color.Gray.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.Gray.copy(alpha = 0.1f),
                focusedContainerColor = Color.Gray.copy(alpha = 0.1f)
            ),
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = IconCross,
                        contentDescription = "Clear Icon",
                        modifier = Modifier.iconButtonClickable(onClick = onSearchCleared)
                    )
                }
            },
            modifier = modifier.fillMaxWidth()
                .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
        )

    }

}
