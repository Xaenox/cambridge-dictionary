package search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState

@Composable
fun SearchContent(component: SearchComponent, modifier: Modifier = Modifier) {
    val searchQuery = component.searchQuery.subscribeAsState()
    val filterList = component.filters.subscribeAsState()

    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {

        // Add SharedTransition animation
        SearchTextField(
            searchQuery = searchQuery.value,
            onValueChange = component::onSearchQueryChanged,
            onSearchCleared = component::onSearchCleared,
            modifier = Modifier.focusRequester(focusRequester)
        )
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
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
            val containerColor = if (filter.isActive) Color.Gray else Color.White
            val contentColor = if (filter.isActive) Color.White else Color.Black

            Button(
                onClick = { component.onFilterClicked(filter) },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonColors(
                    containerColor = containerColor,
                    contentColor = contentColor,
                    disabledContentColor = contentColor,
                    disabledContainerColor = containerColor
                ),
                border = BorderStroke(1.dp, Color.Gray),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Text(
                    text = filter.type,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

@Composable
private fun SearchResultItem(result: SearchResult, component: SearchComponent) {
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