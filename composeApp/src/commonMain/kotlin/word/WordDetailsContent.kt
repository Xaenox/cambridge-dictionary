package word

import IconBack
import IconSound
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.valentinilk.shimmer.shimmer
import components.DictionaryButton
import search.SearchTextField
import utils.conditional

@ExperimentalSharedTransitionApi
@Composable
fun WordDetailsContent(
    component: WordDetailsComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val wordDetails = component.wordDetails.subscribeAsState()

    val isLoading = component.isLoading.subscribeAsState()

    Box {

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            with(sharedTransitionScope) {
                SearchTextField(
                    onBackButton = component::onBackPressed,
                    searchQuery = "",
                    onValueChange = {},
                    onSearchCleared = {},
                    isEnabled = false,
                    placeholder = wordDetails.value.word,
                    modifier = Modifier.clickable { component.openSearch() }.sharedBounds(
                        rememberSharedContentState(key = "search"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = wordDetails.value.word,
                    fontSize = 32.sp,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = { component.onPronounceClicked() },
                ) {
                    Icon(
                        IconSound,
                        contentDescription = "Pronunciation",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .conditional(isLoading.value, { shimmer() })
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = wordDetails.value.type,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = wordDetails.value.pronounce,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = wordDetails.value.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (wordDetails.value.examples.isNotEmpty())
                    ExamplesOfWord(wordDetails.value.examples)

                Spacer(modifier = Modifier.height(24.dp))

//        RelatedWords(wordDetails.value.relatedWords) {
//            component.onRelatedWordClicked(it)
//        }

                Spacer(modifier = Modifier.height(64.dp))
            }
        }

        if (wordDetails.value.isFavorites) {
            DictionaryButton(
                "Remove from favorites",
                modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp)
            ) {
                component.onRemoveFromFavoriteClicked()
            }
        } else {
            DictionaryButton(
                "Add to favorites",
                modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp)
            ) {
                component.onAddToFavoriteClicked()
            }
        }
    }
}


@Composable
private fun ExamplesOfWord(examples: List<WordUsageExamples>) {
    Column {
        Text(
            text = "Examples",
            fontSize = 20.sp,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        examples.forEach { wordUsage ->
            ExampleSentence(
                sentence = wordUsage.sentence,
                date = wordUsage.formattedDate(),
                source = wordUsage.source
            )
        }
    }
}

@Composable
private fun ExampleSentence(sentence: String, date: String, source: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = sentence, fontSize = 16.sp, style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = date,
            fontSize = 12.sp,
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = source,
            fontSize = 12.sp,
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelatedWords(relatedWords: List<String>, onRelatedWordClicked: (String) -> Unit) {
    Text(
        text = "Related Words",
        fontSize = 24.sp,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
        Modifier
    ) {
        relatedWords.forEach {
            RelatedWord(word = it) {
                onRelatedWordClicked(it)
            }
        }
    }
}

@Composable
private fun RelatedWord(word: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(end = 8.dp)
            .padding(vertical = 8.dp)
            .background(Color.Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Text(text = word, fontSize = 14.sp)
    }
}
