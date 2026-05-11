package home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cambridge_dictionary.composeapp.generated.resources.Res
import cambridge_dictionary.composeapp.generated.resources.worldoftheday
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import dev.xaenox.uilib.components.SearchTextField
import dev.xaenox.uilib.components.cardClickable
import dev.xaenox.uilib.components.listItemClickable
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
    val dailyQuiz = component.dailyQuiz.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = String(AppStrings.home.title),
            fontSize = 18.sp,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        with(sharedTransitionScope) {
            SearchTextField(
                searchQuery = "",
                onValueChange = {},
                onSearchCleared = {},
                isEnabled = false,
                placeholder = String(AppStrings.home.searchPlaceholder),
                modifier = Modifier.cardClickable { component.openSearch() }.sharedBounds(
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
            .cardClickable {
                onClick(word)
            }
    ) {
        Text(
            text = String(AppStrings.home.wordOfDay),
            fontSize = 18.sp,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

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
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    fontSize = 14.sp

                )
                Text(
                    text = partOfSpeech,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
private fun DailyQuiz(dailyQuiz: State<DailyQuiz>) {
    Text(
        text = String(AppStrings.home.dailyQuiz),
        style = MaterialTheme.typography.headlineMedium,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = dailyQuiz.value.question,
        fontSize = 16.sp,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold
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
    Text(
        text = String(AppStrings.home.tryTheseWords),
        style = MaterialTheme.typography.headlineMedium,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        words.forEachIndexed { index, word ->
            SuggestionChip(
                onClick = { onWordClicked(word, index) },
                label = { Text(word) }
            )
        }
    }
}

@Composable
private fun RecentSearches(recentSearches: List<String>, onClick: (String) -> Unit) {
    Text(
        text = String(AppStrings.home.recentSearches),
        style = MaterialTheme.typography.headlineMedium,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn {
        items(recentSearches) { searchQuery ->
            Text(
                text = searchQuery,
                fontSize = 16.sp,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .listItemClickable {
                        onClick(searchQuery)
                    }
                    .padding(vertical = 12.dp)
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
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
