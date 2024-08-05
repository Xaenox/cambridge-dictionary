package search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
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
        modifier = modifier.fillMaxSize().padding(16.dp).padding(top = 32.dp)
    ) {

        // Add SharedTransition animation
        SearchTextField(searchQuery, component)
        Spacer(modifier = Modifier.height(16.dp))

        // Filter Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            filterList.value.list.forEach { filter ->
                Button(
                    onClick = { component.onFilterClicked(filter) },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(text = filter.type)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Results
        val searchResult = component.searchResults.subscribeAsState()
        LazyColumn {
            items(searchResult.value.list) { result ->
                SearchResultItem(result)
            }
        }
    }
}

@Composable
fun SearchTextField(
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
        shape = RoundedCornerShape(8.dp),
        placeholder = {
            Text(
                text = "Look up a word",
                fontSize = 16.sp,
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        colors = TextFieldDefaults.colors(
            unfocusedIndicatorColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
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
            .padding(12.dp)
            .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
    )

}

@Composable
fun SearchResultItem(result: SearchResult) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(text = result.word, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = result.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}