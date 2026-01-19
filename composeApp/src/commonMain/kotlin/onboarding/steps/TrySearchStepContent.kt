package onboarding.steps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import localization.AppStrings
import localization.String

@OptIn(ExperimentalSharedTransitionApi::class)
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

        // Suggested words section
        AnimatedVisibility(
            visible = searchState is TrySearchStepComponent.SearchState.Idle ||
                    searchState is TrySearchStepComponent.SearchState.Error,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = String(AppStrings.onboarding.trySearchSuggestionHint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    suggestedWords.forEach { word ->
                        SuggestionChip(
                            onClick = { component.onSuggestionClicked(word) },
                            label = { Text(word) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Loading state
        AnimatedVisibility(
            visible = searchState is TrySearchStepComponent.SearchState.Loading,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp)
            )
        }

        // Error state
        AnimatedVisibility(
            visible = searchState is TrySearchStepComponent.SearchState.Error,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val error = (searchState as? TrySearchStepComponent.SearchState.Error)?.message ?: ""
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        // Success state - word preview
        AnimatedVisibility(
            visible = searchState is TrySearchStepComponent.SearchState.Success,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val success = searchState as? TrySearchStepComponent.SearchState.Success
            success?.let { state ->
                WordPreviewCard(
                    word = state.wordDetails.word,
                    definition = state.wordDetails.explanation.firstOrNull()?.explanation ?: "",
                    partOfSpeech = state.wordDetails.type
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Skip link
        TextButton(
            onClick = { component.onSkipClicked() }
        ) {
            Text(
                text = String(AppStrings.onboarding.trySearchSkip),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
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
