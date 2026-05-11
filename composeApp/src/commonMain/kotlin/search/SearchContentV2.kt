@file:OptIn(ExperimentalSharedTransitionApi::class)

package search

import dev.xaenox.uilib.components.SearchTextField
import dev.xaenox.uilib.components.icons.IconArrowRight
import dev.xaenox.uilib.components.icons.IconSound
import dev.xaenox.uilib.components.listItemClickable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import localization.AppStrings
import localization.String

private val BackgroundColor = Color(0xFFF9F9F9)
private val LabelColor = Color.Gray
private val TextPrimary = Color(0xFF1A1A1A)

@Composable
fun SearchContentV2(
    component: SearchComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
) {
    val searchQuery by component.searchQuery.subscribeAsState()
    val isLoading by component.isLoading.subscribeAsState()
    val searchResult by component.searchResults.subscribeAsState()
    val hasError by component.hasError.subscribeAsState()
    val recentSearch by component.recentSearch.subscribeAsState()

    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        with(sharedTransitionScope) {
            SearchTextField(
                onBackButton = component::onBackButtonClicked,
                searchQuery = searchQuery,
                onValueChange = component::onSearchQueryChanged,
                onSearchCleared = component::onSearchCleared,
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .sharedBounds(
                        rememberSharedContentState(key = "search"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(),
                    ),
            )
        }

        // Only auto-focus when the user arrived with no pre-filled query;
        // otherwise we'd steal focus during the first recomposition of an
        // already-populated field (bad for IME and accessibility).
        LaunchedEffect(Unit) {
            if (searchQuery.isBlank()) focusRequester.requestFocus()
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = resolveContentState(
                query = searchQuery,
                isLoading = isLoading,
                hasError = hasError,
                hasResults = searchResult.list.isNotEmpty(),
                hasRecent = recentSearch.isNotEmpty(),
            ),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.fillMaxSize(),
            label = "search_content_v2",
        ) { state ->
            when (state) {
                ContentState.Loading -> LoadingState()
                ContentState.RecentSearches -> with(sharedTransitionScope) {
                    RecentSearchSection(
                        searches = recentSearch,
                        onSearchClicked = component::onRecentSearchClicked,
                        modifier = Modifier
                            .fillMaxWidth()
                            .sharedBounds(
                                rememberSharedContentState(key = "recent_searches"),
                                animatedVisibilityScope = animatedVisibilityScope,
                                resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(),
                            ),
                    )
                }

                ContentState.Results -> ResultsList(
                    results = searchResult.list,
                    onResultClicked = component::onSearchResultClicked,
                    onPronounceClicked = component::onPronounceClicked,
                )

                ContentState.Error -> CenteredMessage(
                    text = String(AppStrings.search.errorConnection),
                    textAlign = TextAlign.Center,
                )

                ContentState.NoResults -> CenteredMessage(
                    text = String(AppStrings.search.noResults),
                )

                ContentState.Empty -> Box(Modifier.fillMaxSize())
            }
        }
    }
}

private enum class ContentState {
    Loading, RecentSearches, Results, Error, NoResults, Empty
}

private fun resolveContentState(
    query: String,
    isLoading: Boolean,
    hasError: Boolean,
    hasResults: Boolean,
    hasRecent: Boolean,
): ContentState = when {
    isLoading -> ContentState.Loading
    query.isBlank() && hasRecent -> ContentState.RecentSearches
    query.isBlank() -> ContentState.Empty
    hasError -> ContentState.Error
    hasResults -> ContentState.Results
    else -> ContentState.NoResults
}

@Composable
private fun LoadingState() {
    Box(Modifier.fillMaxSize()) {
        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
private fun CenteredMessage(
    text: String,
    textAlign: TextAlign? = null,
) {
    Box(Modifier.fillMaxSize()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = LabelColor,
            textAlign = textAlign,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
        )
    }
}

@Composable
private fun ResultsList(
    results: List<SearchResult>,
    onResultClicked: (SearchResult) -> Unit,
    onPronounceClicked: (String) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(results) { result ->
            SearchResultItemV2(
                result = result,
                onClick = { onResultClicked(result) },
                onPronounceClicked = onPronounceClicked,
            )
            HorizontalDivider(
                color = Color.Gray.copy(alpha = 0.12f),
                thickness = 0.5.dp,
            )
        }
    }
}

@Composable
private fun RecentSearchSection(
    searches: List<String>,
    onSearchClicked: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = String(AppStrings.search.recentLabel).uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = LabelColor,
            letterSpacing = 1.sp,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(modifier = Modifier.height(4.dp))
        searches.forEach { word ->
            RecentSearchRow(word = word, onClick = { onSearchClicked(word) })
        }
    }
}

@Composable
private fun RecentSearchRow(
    word: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .listItemClickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = word,
            fontSize = 16.sp,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = IconArrowRight,
            contentDescription = null,
            tint = Color.Gray.copy(alpha = 0.35f),
        )
    }
}

@Composable
private fun SearchResultItemV2(
    result: SearchResult,
    onClick: () -> Unit,
    onPronounceClicked: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .listItemClickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = result.word,
                fontSize = 16.sp,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
            )
            if (result.explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = result.explanation,
                    fontSize = 13.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (result.pronounceURI?.isNotBlank() == true) {
            val playDescription = String(AppStrings.accessibility.playPronunciation)
            IconButton(onClick = { onPronounceClicked(result.pronounceURI) }) {
                Icon(
                    imageVector = IconSound,
                    contentDescription = playDescription,
                    tint = LabelColor,
                )
            }
        }
    }
}
