package search

import dev.xaenox.uilib.components.QAudioButton
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QChip
import dev.xaenox.uilib.components.QLoadingIndicator
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.components.QWordCard
import dev.xaenox.uilib.components.icons.IconBack
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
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

    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp)
    ) {
        // Search field (with back button) wrapped in the shared-element transition.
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
                    value = searchQuery.value,
                    onValueChange = component::onSearchQueryChanged,
                    placeholder = String(AppStrings.home.searchPlaceholder),
                    onClear = component::onSearchCleared,
                    focusRequester = focusRequester,
                    modifier = Modifier
                        .weight(1f)
                        .sharedBounds(
                            rememberSharedContentState(key = "search"),
                            animatedVisibilityScope = animatedVisibilityScope,
                            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                        )
                )
            }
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
                QLoadingIndicator(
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
                    style = Quire.typography.bodyL,
                    color = Quire.colors.inkMuted,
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
                    style = Quire.typography.bodyL,
                    color = Quire.colors.inkMuted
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
            QChip(
                text = filter.type,
                onClick = { component.onFilterClicked(filter) },
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

@Composable
private fun SearchResultItem(result: SearchResult, component: SearchComponent) {
    QWordCard(
        word = result.word,
        gloss = result.explanation,
        onClick = { component.onSearchResultClicked(result) },
        showChevron = false,
        trailing = if (result.pronounceURI?.isNotBlank() == true) {
            {
                QAudioButton(
                    playing = false,
                    onClick = { component.onPronounceClicked(pronounceURI = result.pronounceURI) },
                )
            }
        } else {
            null
        },
    )
}
