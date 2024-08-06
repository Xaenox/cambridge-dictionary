package search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState

@Composable
fun SearchContent(component: SearchComponent, modifier: Modifier = Modifier) {
    val searchQuery = component.searchQuery.subscribeAsState()
    val filterList = component.filters.subscribeAsState()

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {

        // Add SharedTransition animation
        SearchTextField(searchQuery, component)
        Spacer(modifier = Modifier.height(16.dp))

        // Filter Buttons
        FilterButtons(filterList, component)

        Spacer(modifier = Modifier.height(16.dp))

        // Search Results
        val searchResult = component.searchResults.subscribeAsState()
        SearchResult(searchResult, component)
    }
}

@Composable
private fun SearchResult(
    searchResult: State<SearchResultList>,
    component: SearchComponent
) {
    LazyColumn {
        items(searchResult.value.list) { result ->
            SearchResultItem(result, component)
        }
    }
}

@Composable
private fun FilterButtons(
    filterList: State<FilterList>,
    component: SearchComponent
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        items(filterList.value.list) { filter ->
            Button(
                onClick = { component.onFilterClicked(filter) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Gray,
                    disabledContentColor = Color.Gray,
                    disabledContainerColor = Color.White
                ),
                border = BorderStroke(1.dp, Color.Gray),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(text = filter.type)
            }
        }
    }
}

@Composable
private fun SearchTextField(
    searchQuery: State<String>,
    component: SearchComponent
) {
    TextField(
        value = searchQuery.value,
        onValueChange = { component.onSearchQueryChanged(it) },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                modifier = Modifier.size(36.dp),
                contentDescription = "Search Icon"
            )
        },
        shape = RoundedCornerShape(16.dp),
        placeholder = {
            Text(
                text = "Look up a word",
                fontSize = 16.sp,
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        },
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
            if (searchQuery.value.isNotEmpty()) {
                IconButton(onClick = { component.onSearchCleared() }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear Icon"
                    )
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
            .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
    )

}

@Composable
private fun SearchResultItem(result: SearchResult, component: SearchComponent) {
    // Add sound player
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 16.dp)
        ) {
            Text(
                text = result.word,
                fontSize = 16.sp,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                fontSize = 16.sp,
                text = result.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        IconButton(
            onClick = { component.onPronounceClicked(searchResult = result) },
        ) {
            Icon(Icons.Default.Call, contentDescription = "Play")
        }
    }
}