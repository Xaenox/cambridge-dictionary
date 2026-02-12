package search

import IconBack
import IconSound
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import components.*
import home.PreviewWrapper
import home.sharedElement
import localization.AppStrings
import localization.String
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
fun SearchContentPreview() {
    PreviewWrapper {
        SearchContent(FakeSearchComponent(), Modifier
            .fillMaxSize()
            .themeBackground()
        )
    }
}

@ExperimentalSharedTransitionApi
@Composable
fun SearchContent(
    component: SearchComponent,
    modifier: Modifier = Modifier,
) {
    val searchQuery = component.searchQuery.subscribeAsState()
    val isLoading = component.isLoading.subscribeAsState()
    val searchResult = component.searchResults.subscribeAsState()
    val hasError = component.hasError.subscribeAsState()

    val focusRequester = remember { FocusRequester() }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Icon(
                IconBack,
                contentDescription = "back",
                modifier = Modifier
                    .iconButtonClickable(onClick = component::onBackButtonClicked)
            )

            Spacer(modifier = Modifier.width(16.dp))

            SearchTextField(
                searchQuery = searchQuery.value,
                textFieldColor = Theme.surfaceAdditional.distortion(),
                onValueChange = component::onSearchQueryChanged,
                onClearClick = component::onSearchCleared,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .sharedElement("search")
            )

        }

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            // Show results only when not loading
            if (!isLoading.value) {
                SearchResult(searchResult, hasError, component)
            }

            // Show loader in center when loading
            if (isLoading.value) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }


}

@Composable
private fun SearchResult(
    searchResult: State<SearchResultList>,
    hasError: State<Boolean>,
    component: SearchComponent
) {
    when {
        hasError.value -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String(AppStrings.search.errorConnection),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }

        searchResult.value.list.isEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = String(AppStrings.search.noResults),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
            }
        }

        else -> {
            LazyColumn {
                items(searchResult.value.list) { result ->
                    SearchResultItem(result, component)
                }
            }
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
private fun SearchResultItem(result: SearchResult, component: SearchComponent) {
    Row(
        modifier = Modifier.fillMaxWidth().listItemClickable { component.onSearchResultClicked(result) },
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

        if (result.pronounceURI?.isNotBlank() == true) {
            IconButton(
                onClick = { component.onPronounceClicked(pronounceURI = result.pronounceURI) },
            ) {
                Icon(IconSound, contentDescription = "Play")
            }
        }
    }
}
