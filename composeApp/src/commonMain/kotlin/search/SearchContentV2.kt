@file:OptIn(ExperimentalSharedTransitionApi::class)

package search

import dev.xaenox.uilib.components.QAudioButton
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QLoadingIndicator
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.components.QWordCard
import dev.xaenox.uilib.components.icons.IconBack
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String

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
            .background(Quire.colors.bg)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QButton(
                onClick = component::onBackButtonClicked,
                variant = QButtonVariant.Icon,
                leadingIcon = IconBack,
                content = {},
            )
            with(sharedTransitionScope) {
                QSearchField(
                    value = searchQuery,
                    onValueChange = component::onSearchQueryChanged,
                    placeholder = String(AppStrings.home.searchPlaceholder),
                    onClear = component::onSearchCleared,
                    focusRequester = focusRequester,
                    modifier = Modifier
                        .weight(1f)
                        .sharedBounds(
                            rememberSharedContentState(key = "search"),
                            animatedVisibilityScope = animatedVisibilityScope,
                            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(),
                        ),
                )
            }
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
        QLoadingIndicator(modifier = Modifier.align(Alignment.Center))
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
            style = Quire.typography.bodyL,
            color = Quire.colors.inkMuted,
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
                color = Quire.colors.ruleSoft,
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
            style = Quire.typography.caps,
            color = Quire.colors.inkMuted,
        )
        Spacer(modifier = Modifier.height(4.dp))
        searches.forEach { word ->
            QWordCard(word = word, onClick = { onSearchClicked(word) })
        }
    }
}

@Composable
private fun SearchResultItemV2(
    result: SearchResult,
    onClick: () -> Unit,
    onPronounceClicked: (String) -> Unit,
) {
    QWordCard(
        word = result.word,
        gloss = result.explanation.takeIf { it.isNotBlank() },
        onClick = onClick,
        showChevron = false,
        trailing = if (result.pronounceURI?.isNotBlank() == true) {
            {
                QAudioButton(
                    playing = false,
                    onClick = { onPronounceClicked(result.pronounceURI) },
                )
            }
        } else {
            null
        },
    )
}
