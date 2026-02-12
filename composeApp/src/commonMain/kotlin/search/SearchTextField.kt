package search

import IconBack
import IconSearch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import components.iconButtonClickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.*
import components.Theme.surfaceAdditional
import components.icons.IconCross
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun SearchTextFieldOld(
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
            modifier = modifier
                .fillMaxWidth()
                .background(surfaceAdditional.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        )
    }
}

@Preview
@Composable
fun SearchTextFieldPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .themeBackground()
                .padding(16.dp)
        ) {
            // Пустое поле
            SearchTextFieldOld(
                searchQuery = "",
                onValueChange = {},
                onSearchCleared = {},
                placeholder = "Search for a word...",
                modifier = Modifier
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Поле с текстом
            SearchTextFieldOld(
                searchQuery = "beautiful",
                onValueChange = {},
                onSearchCleared = {},
                placeholder = "Search for a word...",
                modifier = Modifier
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Поле с кнопкой назад
            SearchTextFieldOld(
                searchQuery = "knowledge",
                onValueChange = {},
                onSearchCleared = {},
                onBackButton = {},
                placeholder = "Search for a word...",
                modifier = Modifier
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Отключенное поле
            SearchTextFieldOld(
                searchQuery = "",
                onValueChange = {},
                onSearchCleared = {},
                isEnabled = false,
                placeholder = "Disabled search",
                modifier = Modifier
            )
        }
    }
}

@Preview
@Composable
fun SearchTextFieldInteractivePreview() {
    var searchQuery by remember { mutableStateOf("") }

    MaterialTheme {
        Column(
            modifier = Modifier
                .themeBackground()
                .padding(16.dp)
        ) {
            SearchTextFieldOld(
                searchQuery = searchQuery,
                onValueChange = { searchQuery = it },
                onSearchCleared = { searchQuery = "" },
                onBackButton = {},
                placeholder = "Type something...",
                modifier = Modifier
            )
        }
    }
}