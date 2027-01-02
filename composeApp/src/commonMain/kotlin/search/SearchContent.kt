package search

import IconSound
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import components.listItemClickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import localization.AppStrings
import localization.String

@ExperimentalSharedTransitionApi
@Composable
fun SearchContent(
    component: SearchComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val searchQuery = component.searchQuery.subscribeAsState()
    val isLoading = component.isLoading.subscribeAsState()
    val searchResult = component.searchResults.subscribeAsState()
    val hasError = component.hasError.subscribeAsState()
    val errorType = component.errorType.subscribeAsState()

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        // Search TextField with SharedTransition
        with(sharedTransitionScope) {
            SearchTextField(
                onBackButton = component::onBackButtonClicked,
                searchQuery = searchQuery.value,
                onValueChange = component::onSearchQueryChanged,
                onSearchCleared = component::onSearchCleared,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    // Hide the keyboard but keep focus in the field. Clearing focus here lets
                    // Android refocus the back arrow between a hardware Enter key down and key
                    // up, and the key up then clicks it and closes the screen.
                    keyboardController?.hide()
                    component.onSearchSubmitted()
                }),
                modifier = Modifier.focusRequester(focusRequester).sharedBounds(
                    rememberSharedContentState(key = "search"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                )
            )
        }

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            // Show results only when not loading
            if (!isLoading.value) {
                SearchResult(searchQuery, searchResult, hasError, errorType, component)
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
    searchQuery: State<String>,
    searchResult: State<SearchResultList>,
    hasError: State<Boolean>,
    errorType: State<SearchErrorType>,
    component: SearchComponent
) {
    when {
        // An empty field is not a search: no "No results" message.
        searchQuery.value.isBlank() -> Box(modifier = Modifier.fillMaxSize())
        hasError.value -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = String(errorType.value.toErrorMessage()),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = component::onRetryClicked) {
                    Text(text = String(AppStrings.search.retry))
                }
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
