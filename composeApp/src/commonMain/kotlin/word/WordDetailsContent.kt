package word

import IconBack
import IconSound
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import components.cardClickable
import components.iconButtonClickable
import components.listItemClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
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
import localization.AppStrings
import localization.String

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
    val isPronunciationLoading = component.isPronunciationLoading.subscribeAsState()
    val isFavoriteLoading = component.isFavoriteLoading.subscribeAsState()
    val showFirstSearchCelebration = component.showFirstSearchCelebration.subscribeAsState()

    // Auto-dismiss celebration after 3 seconds
    LaunchedEffect(showFirstSearchCelebration.value) {
        if (showFirstSearchCelebration.value) {
            delay(3000)
            component.dismissFirstSearchCelebration()
        }
    }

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
                    modifier = Modifier.cardClickable { component.openSearch() }.sharedBounds(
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

                if (wordDetails.value.pronounceURI.isNotBlank()) {
                    PronunciationButton(
                        isLoading = isPronunciationLoading.value,
                        onClick = { component.onPronounceClicked() }
                    )
                }
            }

            if (isLoading.value) {
                WordDetailsSkeleton()
            } else {
                Column {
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

                    wordDetails.value.explanation.forEach {
                        ExplanationWithExample(it)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

//        RelatedWords(wordDetails.value.relatedWords) {
//            component.onRelatedWordClicked(it)
//        }

                    Spacer(modifier = Modifier.height(64.dp))
                }
            }
        }

        if (wordDetails.value.isFavorites) {
            DictionaryButton(
                String(AppStrings.word.removeFromFavorites),
                modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp),
                isLoading = isFavoriteLoading.value
            ) {
                component.onRemoveFromFavoriteClicked()
            }
        } else {
            DictionaryButton(
                String(AppStrings.word.addToFavorites),
                modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp),
                isLoading = isFavoriteLoading.value
            ) {
                component.onAddToFavoriteClicked()
            }
        }

        // First search celebration snackbar
        if (showFirstSearchCelebration.value) {
            FirstSearchCelebrationBanner(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp, start = 16.dp, end = 16.dp)
            )
        }
    }
}

@Composable
private fun FirstSearchCelebrationBanner(modifier: Modifier = Modifier) {
    Snackbar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = String(AppStrings.word.firstSearchCelebration),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ExampleSentence(sentence: String, source: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = sentence, fontSize = 16.sp, style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(4.dp))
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
        text = String(AppStrings.word.relatedWords),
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
            .cardClickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Text(text = word, fontSize = 14.sp)
    }
}

@Composable
private fun ExplanationWithExample(explanation: WordExplanation) {
    val isUnwrapped = remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.listItemClickable {
            isUnwrapped.value = isUnwrapped.value.not()
        }
    ) {
        Text(
            text = explanation.explanation,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = String(AppStrings.word.examples),
                fontSize = 18.sp,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            if (explanation.examples.size > 1)
                Text(
                    text = if (isUnwrapped.value) "less" else "more",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelSmall,
                )
        }
        
        if(explanation.examples.isNotEmpty()) {
            ExampleSentence(
                explanation.examples.first().sentence,
                explanation.examples.first().source
            )

            if (isUnwrapped.value) {
                explanation.examples.drop(1).take(4).forEach { example ->
                    ExampleSentence(example.sentence, example.source)
                }
            }
        } else {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = String(AppStrings.word.noExamples),
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Divider()
        Spacer(Modifier.height(24.dp))

    }
}

@Composable
private fun PronunciationButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pronunciation_loading")

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "pulse"
    )

    IconButton(
        onClick = { if (!isLoading) onClick() },
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(24.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(rotationAngle),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    IconSound,
                    contentDescription = "Pronunciation",
                    modifier = Modifier
                        .size(24.dp)
                        .scale(if (isLoading) pulseScale else 1f)
                        .alpha(if (isLoading) 0.7f else 1f),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun WordDetailsSkeleton() {
    Column(
        modifier = Modifier.shimmer()
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        SkeletonBox(
            width = 120.dp,
            height = 16.dp
        )

        Spacer(modifier = Modifier.height(8.dp))

        SkeletonBox(
            width = 200.dp,
            height = 16.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        repeat(3) {
            ExplanationSkeleton()
            Spacer(modifier = Modifier.height(24.dp))
        }

        Spacer(modifier = Modifier.height(64.dp))
    }
}

@Composable
private fun ExplanationSkeleton() {
    Column {
        SkeletonBox(
            width = 280.dp,
            height = 18.dp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeletonBox(
                width = 80.dp,
                height = 18.dp
            )

            SkeletonBox(
                width = 40.dp,
                height = 14.dp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        repeat(2) {
            ExampleSentenceSkeleton()
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        SkeletonBox(
            width = null,
            height = 1.dp
        )
    }
}

@Composable
private fun ExampleSentenceSkeleton() {
    Column {
        SkeletonBox(
            width = 320.dp,
            height = 16.dp
        )
        Spacer(modifier = Modifier.height(2.dp))
        SkeletonBox(
            width = 240.dp,
            height = 16.dp
        )
        Spacer(modifier = Modifier.height(4.dp))
        SkeletonBox(
            width = 100.dp,
            height = 12.dp
        )
    }
}

@Composable
private fun SkeletonBox(
    width: androidx.compose.ui.unit.Dp?,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .let { if (width != null) it.width(width) else it.fillMaxWidth() }
            .height(height)
            .background(
                color = Color.Gray.copy(alpha = 0.3f),
                shape = RoundedCornerShape(4.dp)
            )
    )
}
