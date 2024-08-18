package search

import IconSearch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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
    isEnabled: Boolean = true,
    placeholder: String = "",
    modifier: Modifier = Modifier
) {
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
                IconButton(onClick = onSearchCleared) {
                    Icon(
                        imageVector = IconCross,
                        contentDescription = "Clear Icon"
                    )
                }
            }
        },
        modifier = modifier.fillMaxWidth()
            .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
    )

}