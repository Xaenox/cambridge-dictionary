@file:OptIn(ExperimentalSharedTransitionApi::class)

package onboarding.steps

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import localization.AppStrings
import localization.String
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun TrySearchStepContent(
    component: TrySearchStepComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val searchQuery by component.searchQuery.subscribeAsState()
    val searchState by component.searchState.subscribeAsState()
    val suggestedWords by component.suggestedWords.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = String(AppStrings.onboarding.trySearchTitle),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = String(AppStrings.onboarding.trySearchSubtitle),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Search field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { component.onSearchQueryChanged(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(String(AppStrings.onboarding.trySearchPlaceholder)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = { component.onSearchSubmit() }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // State-based content with smooth transitions
        AnimatedContent(
            targetState = searchState,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "search_state_content"
        ) { state ->
            when (state) {
                is TrySearchStepComponent.SearchState.Idle -> {
                    // Suggested words section
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = String(AppStrings.onboarding.trySearchSuggestionHint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            suggestedWords.forEach { word ->
                                SuggestionChip(
                                    onClick = { component.onSuggestionClicked(word) },
                                    label = {
                                        Text(
                                            text = word,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                is TrySearchStepComponent.SearchState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                is TrySearchStepComponent.SearchState.SlowSearch -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = String(AppStrings.onboarding.trySearchSlow),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is TrySearchStepComponent.SearchState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val errorMessage = when (state.errorType) {
                            TrySearchStepComponent.SearchErrorType.NOT_FOUND ->
                                String(AppStrings.onboarding.trySearchErrorNotFound)
                            TrySearchStepComponent.SearchErrorType.NETWORK ->
                                String(AppStrings.onboarding.trySearchErrorNetwork)
                            TrySearchStepComponent.SearchErrorType.TIMEOUT ->
                                String(AppStrings.onboarding.trySearchErrorTimeout)
                            else ->
                                String(AppStrings.onboarding.trySearchErrorServer)
                        }

                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        // Show Retry button for non-not_found errors
                        if (state.errorType != TrySearchStepComponent.SearchErrorType.NOT_FOUND) {
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = { component.retrySearch() }
                            ) {
                                Text(String(AppStrings.onboarding.trySearchRetry))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Show suggestions again on error
                        Text(
                            text = String(AppStrings.onboarding.trySearchSuggestionHint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            suggestedWords.forEach { word ->
                                SuggestionChip(
                                    onClick = { component.onSuggestionClicked(word) },
                                    label = {
                                        Text(
                                            text = word,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                is TrySearchStepComponent.SearchState.Success -> {
                    WordPreviewCard(
                        word = state.wordDetails.word,
                        definition = state.wordDetails.explanation.firstOrNull()?.explanation ?: "",
                        partOfSpeech = state.wordDetails.type,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Reserve space for navigation buttons at bottom
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun WordPreviewCard(
    word: String,
    definition: String,
    partOfSpeech: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String(AppStrings.onboarding.trySearchSuccess),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = word,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (partOfSpeech.isNotBlank()) {
                Text(
                    text = partOfSpeech,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = definition,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3
            )
        }
    }
}

@Preview
@Composable
private fun TrySearchStep_Idle_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                TrySearchStepContent(
                    component = PreviewTrySearchStepComponent,
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

@Preview
@Composable
private fun TrySearchStep_Loading_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                TrySearchStepContent(
                    component = PreviewTrySearchStepComponentLoading,
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

@Preview
@Composable
private fun TrySearchStep_SlowSearch_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                TrySearchStepContent(
                    component = PreviewTrySearchStepComponentSlowSearch,
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

@Preview
@Composable
private fun TrySearchStep_Error_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                TrySearchStepContent(
                    component = PreviewTrySearchStepComponentError,
                    modifier = Modifier.fillMaxSize(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

private object PreviewTrySearchStepComponent : TrySearchStepComponent {
    override val entryId: String = ""
    override val searchQuery: Value<String> = MutableValue("")
    override val searchState: Value<TrySearchStepComponent.SearchState> =
        MutableValue(TrySearchStepComponent.SearchState.Idle)
    override val suggestedWords: Value<List<String>> =
        MutableValue(listOf("hello", "world", "search"))
    override val canContinue: Value<Boolean> = MutableValue(false)

    override fun onSearchQueryChanged(query: String) {}
    override fun onSearchSubmit() {}
    override fun onSuggestionClicked(word: String) {}

    override fun onContinueClicked() {}
    override fun retrySearch() {}
}

private object PreviewTrySearchStepComponentLoading : TrySearchStepComponent {
    override val entryId: String = ""
    override val searchQuery: Value<String> = MutableValue("hello")
    override val searchState: Value<TrySearchStepComponent.SearchState> =
        MutableValue(TrySearchStepComponent.SearchState.Loading)
    override val suggestedWords: Value<List<String>> =
        MutableValue(listOf("hello", "world", "search"))
    override val canContinue: Value<Boolean> = MutableValue(false)

    override fun onSearchQueryChanged(query: String) {}
    override fun onSearchSubmit() {}
    override fun onSuggestionClicked(word: String) {}

    override fun onContinueClicked() {}
    override fun retrySearch() {}
}

private object PreviewTrySearchStepComponentSlowSearch : TrySearchStepComponent {
    override val entryId: String = ""
    override val searchQuery: Value<String> = MutableValue("serendipity")
    override val searchState: Value<TrySearchStepComponent.SearchState> =
        MutableValue(TrySearchStepComponent.SearchState.SlowSearch("serendipity"))
    override val suggestedWords: Value<List<String>> =
        MutableValue(listOf("hello", "world", "search"))
    override val canContinue: Value<Boolean> = MutableValue(false)

    override fun onSearchQueryChanged(query: String) {}
    override fun onSearchSubmit() {}
    override fun onSuggestionClicked(word: String) {}
    override fun onContinueClicked() {}
    override fun retrySearch() {}
}

private object PreviewTrySearchStepComponentError : TrySearchStepComponent {
    override val entryId: String = ""
    override val searchQuery: Value<String> = MutableValue("xyz123")
    override val searchState: Value<TrySearchStepComponent.SearchState> = MutableValue(
        TrySearchStepComponent.SearchState.Error(
            TrySearchStepComponent.SearchErrorType.NOT_FOUND,
            "xyz123"
        )
    )
    override val suggestedWords: Value<List<String>> =
        MutableValue(listOf("hello", "world", "search"))
    override val canContinue: Value<Boolean> = MutableValue(false)

    override fun onSearchQueryChanged(query: String) {}
    override fun onSearchSubmit() {}
    override fun onSuggestionClicked(word: String) {}

    override fun onContinueClicked() {}
    override fun retrySearch() {}
}
