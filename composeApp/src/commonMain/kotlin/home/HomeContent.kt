package home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cambridge_dictionary.composeapp.generated.resources.Res
import cambridge_dictionary.composeapp.generated.resources.worldoftheday
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.xaenox.uilib.components.QChip
import dev.xaenox.uilib.components.QPosTag
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.components.QWordCard
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
@Preview
fun HomeContent(
    component: HomeComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {

    val worldOfTheDay = component.wordOfTheDay.subscribeAsState()
    val recentSearches = component.recentSearch.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = String(AppStrings.home.title),
            style = Quire.typography.titleM,
            color = Quire.colors.ink,
        )

        Spacer(modifier = Modifier.height(16.dp))

        with(sharedTransitionScope) {
            QSearchField(
                value = "",
                onValueChange = {},
                enabled = false,
                placeholder = String(AppStrings.home.searchPlaceholder),
                modifier = Modifier
                    .qClickable(onClick = { component.openSearch() })
                    .sharedBounds(
                        rememberSharedContentState(key = "search"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                    )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        with(worldOfTheDay.value) {
            WordOfTheDayComposable(
                word = word,
                explanation = explanation,
                partOfSpeech = type,
            ) {
                component.openWordOfTheDayDetails(it)
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        val suggestedWords = component.suggestedWords.subscribeAsState()

        if (recentSearches.value.isEmpty()) {
            // Track suggestions shown when they become visible
            LaunchedEffect(Unit) {
                component.trackSuggestionsShown()
            }
            SuggestedWords(
                words = suggestedWords.value,
                onWordClicked = { word, position ->
                    component.onSuggestionClicked(word, position)
                }
            )
        } else {
            RecentSearches(recentSearches.value) {
                component.openRecentSearchWord(it)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Not the part of MVP
        // DailyQuiz(dailyQuiz)
    }
}


@Composable
private fun WordOfTheDayComposable(
    word: String,
    explanation: String,
    partOfSpeech: String,
    onClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .qClickable(onClick = { onClick(word) })
    ) {
        QSectionDivider(label = String(AppStrings.home.wordOfDay))

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.Top) {
            Image(
                painter = painterResource(resource = Res.drawable.worldoftheday),
                contentDescription = "Word of the Day Image",
                modifier = Modifier.size(70.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = word,
                    style = Quire.typography.titleS,
                    color = Quire.colors.ink,
                )
                Text(
                    text = explanation,
                    style = Quire.typography.bodyL,
                    color = Quire.colors.inkSecondary,
                )
                QPosTag(partOfSpeech)
            }
        }
    }
}

@Composable
private fun DailyQuiz(dailyQuiz: State<DailyQuiz>) {
    QSectionDivider(label = String(AppStrings.home.dailyQuiz))

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = dailyQuiz.value.question,
        style = Quire.typography.titleS,
        color = Quire.colors.ink,
    )

    Spacer(modifier = Modifier.height(8.dp))

    QuizOptions(options = dailyQuiz.value.answers)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SuggestedWords(
    words: List<String>,
    onWordClicked: (word: String, position: Int) -> Unit
) {
    QSectionDivider(label = String(AppStrings.home.tryTheseWords))

    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        words.forEachIndexed { index, word ->
            QChip(text = word, onClick = { onWordClicked(word, index) })
        }
    }
}

@Composable
private fun RecentSearches(recentSearches: List<String>, onClick: (String) -> Unit) {
    QSectionDivider(label = String(AppStrings.home.recentSearches))

    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn {
        items(recentSearches) { searchQuery ->
            QWordCard(
                word = searchQuery,
                onClick = { onClick(searchQuery) },
            )
        }
    }
}

@Composable
private fun QuizOptions(options: List<String>) {
    LazyRow {
        items(options) { option ->
            Text(
                text = option,
                style = Quire.typography.body,
                color = Quire.colors.inkMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
