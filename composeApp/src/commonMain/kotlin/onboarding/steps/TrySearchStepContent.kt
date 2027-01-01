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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QChip
import dev.xaenox.uilib.components.QLoadingIndicator
import dev.xaenox.uilib.components.QPosTag
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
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
            .verticalScroll(rememberScrollState())
            .padding(Quire.spacing.s6),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(Quire.spacing.s7))

        Text(
            text = String(AppStrings.onboarding.trySearchTitle),
            style = Quire.typography.titleL,
            color = Quire.colors.ink,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s3))

        Text(
            text = String(AppStrings.onboarding.trySearchSubtitle),
            style = Quire.typography.bodyL,
            textAlign = TextAlign.Center,
            color = Quire.colors.inkSecondary
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s7))

        // Search field
        QSearchField(
            value = searchQuery,
            onValueChange = { component.onSearchQueryChanged(it) },
            placeholder = String(AppStrings.onboarding.trySearchPlaceholder),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = { component.onSearchSubmit() }
            )
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s4))

        // State-based content with smooth transitions
        val motion = Quire.motion
        AnimatedContent(
            targetState = searchState,
            transitionSpec = {
                fadeIn(motion.revealSpec) togetherWith fadeOut(motion.revealSpec)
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
                            style = Quire.typography.bodyL,
                            color = Quire.colors.inkSecondary
                        )

                        Spacer(modifier = Modifier.height(Quire.spacing.s4))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            suggestedWords.forEach { word ->
                                QChip(
                                    text = word,
                                    onClick = { component.onSuggestionClicked(word) },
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
                        QLoadingIndicator(size = Quire.spacing.s8)
                    }
                }

                is TrySearchStepComponent.SearchState.SlowSearch -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        QLoadingIndicator(size = Quire.spacing.s8)
                        Spacer(modifier = Modifier.height(Quire.spacing.s3))
                        Text(
                            text = String(AppStrings.onboarding.trySearchSlow),
                            style = Quire.typography.body,
                            color = Quire.colors.inkSecondary,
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
                            style = Quire.typography.body,
                            color = Quire.colors.danger,
                            textAlign = TextAlign.Center
                        )

                        // Show Retry button for non-not_found errors
                        if (state.errorType != TrySearchStepComponent.SearchErrorType.NOT_FOUND) {
                            Spacer(modifier = Modifier.height(Quire.spacing.s3))

                            QButton(
                                onClick = { component.retrySearch() },
                                variant = QButtonVariant.Secondary,
                            ) {
                                Text(
                                    String(AppStrings.onboarding.trySearchRetry),
                                    style = Quire.typography.label,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Quire.spacing.s4))

                        // Show suggestions again on error
                        Text(
                            text = String(AppStrings.onboarding.trySearchSuggestionHint),
                            style = Quire.typography.bodyL,
                            color = Quire.colors.inkSecondary
                        )

                        Spacer(modifier = Modifier.height(Quire.spacing.s4))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            suggestedWords.forEach { word ->
                                QChip(
                                    text = word,
                                    onClick = { component.onSuggestionClicked(word) },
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
        Spacer(modifier = Modifier.height(Quire.dimensions.bottomBarClearance))
    }
}

@Composable
private fun WordPreviewCard(
    word: String,
    definition: String,
    partOfSpeech: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(Quire.shapes.lg)
            .background(Quire.colors.ruleSoft)
            .border(Quire.dimensions.hairline, Quire.colors.edge, Quire.shapes.lg)
            .padding(Quire.spacing.s4)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = QIcons.Check,
                contentDescription = null,
                tint = Quire.colors.accent,
                modifier = Modifier.size(Quire.spacing.s6)
            )
            Spacer(modifier = Modifier.width(Quire.spacing.s2))
            Text(
                text = String(AppStrings.onboarding.trySearchSuccess),
                style = Quire.typography.label,
                color = Quire.colors.accent
            )
        }

        Spacer(modifier = Modifier.height(Quire.spacing.s3))

        Text(
            text = word,
            style = Quire.typography.titleM,
            color = Quire.colors.ink,
        )

        if (partOfSpeech.isNotBlank()) {
            QPosTag(partOfSpeech)
        }

        Spacer(modifier = Modifier.height(Quire.spacing.s2))

        Text(
            text = definition,
            style = Quire.typography.bodyL,
            color = Quire.colors.inkSecondary,
            maxLines = 3
        )
    }
}

@Preview
@Composable
private fun TrySearchStep_Idle_Preview() {
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Navy) {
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
