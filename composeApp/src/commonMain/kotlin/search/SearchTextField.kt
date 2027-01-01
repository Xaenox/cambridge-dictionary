package search

import IconBack
import IconSearch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import components.iconButtonClickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.icons.IconCross

@Composable
fun SearchTextField(
    searchQuery: String,
    onValueChange: (String) -> Unit,
    onSearchCleared: () -> Unit,
    onBackButton: (() -> Unit)? = null,
    isEnabled: Boolean = true,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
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
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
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