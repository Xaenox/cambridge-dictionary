package word

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.valentinilk.shimmer.shimmer
import components.DictionaryButton
import dev.xaenox.uilib.components.QAudioButton
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QDivider
import dev.xaenox.uilib.components.QLoadingIndicator
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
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
                .padding(horizontal = Quire.spacing.s4)
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(modifier = Modifier.height(Quire.spacing.s4))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2),
            ) {
                QButton(
                    onClick = component::onBackPressed,
                    variant = QButtonVariant.Icon,
                    leadingIcon = QIcons.Back,
                    content = {},
                )
                with(sharedTransitionScope) {
                    QSearchField(
                        value = "",
                        onValueChange = {},
                        enabled = false,
                        placeholder = wordDetails.value.word,
                        modifier = Modifier
                            .weight(1f)
                            .sharedBounds(
                                rememberSharedContentState(key = "search"),
                                animatedVisibilityScope = animatedVisibilityScope,
                                resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                            )
                            .qClickable(onClick = { component.openSearch() }),
                    )
                }
            }

            Spacer(modifier = Modifier.height(Quire.spacing.s4))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = wordDetails.value.word,
                    style = Quire.typography.headword,
                    color = Quire.colors.ink,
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
                    Spacer(modifier = Modifier.height(Quire.spacing.s2))

                    Text(
                        text = wordDetails.value.type,
                        style = Quire.typography.bodyItalic,
                        color = Quire.colors.inkSecondary,
                    )

                    Spacer(modifier = Modifier.height(Quire.spacing.s2))

                    Text(
                        text = wordDetails.value.pronounce,
                        style = Quire.typography.mono,
                        color = Quire.colors.inkMuted,
                    )

                    Spacer(modifier = Modifier.height(Quire.spacing.s4))

                    wordDetails.value.explanation.forEach {
                        ExplanationWithExample(it)
                    }

                    Spacer(modifier = Modifier.height(Quire.spacing.s6))

                    Spacer(modifier = Modifier.height(Quire.spacing.s9))
                }
            }
        }

        if (wordDetails.value.isFavorites) {
            DictionaryButton(
                String(AppStrings.word.removeFromFavorites),
                modifier = Modifier.align(Alignment.BottomCenter).padding(Quire.spacing.s7),
                isLoading = isFavoriteLoading.value
            ) {
                component.onRemoveFromFavoriteClicked()
            }
        } else {
            DictionaryButton(
                String(AppStrings.word.addToFavorites),
                modifier = Modifier.align(Alignment.BottomCenter).padding(Quire.spacing.s7),
                isLoading = isFavoriteLoading.value
            ) {
                component.onAddToFavoriteClicked()
            }
        }

        // First search celebration banner
        if (showFirstSearchCelebration.value) {
            FirstSearchCelebrationBanner(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp, start = Quire.spacing.s4, end = Quire.spacing.s4)
            )
        }
    }
}

@Composable
private fun FirstSearchCelebrationBanner(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(Quire.shapes.md)
            .background(Quire.colors.accent)
            .padding(horizontal = Quire.spacing.s4, vertical = Quire.spacing.s3),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = String(AppStrings.word.firstSearchCelebration),
            style = Quire.typography.label,
            color = Quire.colors.bg,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ExampleSentence(sentence: String, source: String) {
    Column(modifier = Modifier.padding(vertical = Quire.spacing.s2)) {
        Text(
            text = sentence,
            style = Quire.typography.bodyItalic,
            color = Quire.colors.inkSecondary,
        )
        Spacer(modifier = Modifier.height(Quire.spacing.s1))
        Text(
            text = source,
            style = Quire.typography.label,
            color = Quire.colors.inkMuted,
        )
    }
}

@Composable
private fun ExplanationWithExample(explanation: WordExplanation) {
    val isUnwrapped = remember { mutableStateOf(false) }
    val hasMore = explanation.examples.size > 1
    Column(
        modifier = Modifier.qClickable(onClick = {
            isUnwrapped.value = isUnwrapped.value.not()
        })
    ) {
        Text(
            text = explanation.explanation,
            style = Quire.typography.titleS,
            color = Quire.colors.ink,
        )
        Spacer(Modifier.height(Quire.spacing.s2))

        QSectionDivider(
            label = String(AppStrings.word.examples),
            action = if (hasMore) (if (isUnwrapped.value) "less" else "more") else null,
            onActionClick = if (hasMore) {
                { isUnwrapped.value = isUnwrapped.value.not() }
            } else {
                null
            },
        )

        if (explanation.examples.isNotEmpty()) {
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
            Column(modifier = Modifier.padding(vertical = Quire.spacing.s2)) {
                Text(
                    text = String(AppStrings.word.noExamples),
                    style = Quire.typography.bodyItalic,
                    color = Quire.colors.inkMuted,
                )
            }
        }

        Spacer(Modifier.height(Quire.spacing.s6))
        QDivider()
        Spacer(Modifier.height(Quire.spacing.s6))
    }
}

@Composable
private fun PronunciationButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            QLoadingIndicator(size = 20.dp, strokeWidth = 2.dp)
        } else {
            QAudioButton(playing = false, onClick = onClick)
        }
    }
}

@Composable
private fun WordDetailsSkeleton() {
    Column(
        modifier = Modifier.shimmer()
    ) {
        Spacer(modifier = Modifier.height(Quire.spacing.s2))

        SkeletonBox(
            width = 120.dp,
            height = 16.dp
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s2))

        SkeletonBox(
            width = 200.dp,
            height = 16.dp
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s4))

        repeat(3) {
            ExplanationSkeleton()
            Spacer(modifier = Modifier.height(Quire.spacing.s6))
        }

        Spacer(modifier = Modifier.height(Quire.spacing.s9))
    }
}

@Composable
private fun ExplanationSkeleton() {
    Column {
        SkeletonBox(
            width = 280.dp,
            height = 18.dp
        )

        Spacer(modifier = Modifier.height(Quire.spacing.s1))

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

        Spacer(modifier = Modifier.height(Quire.spacing.s2))

        repeat(2) {
            ExampleSentenceSkeleton()
            Spacer(modifier = Modifier.height(Quire.spacing.s2))
        }

        Spacer(modifier = Modifier.height(Quire.spacing.s6))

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
        Spacer(modifier = Modifier.height(Quire.spacing.s0))
        SkeletonBox(
            width = 240.dp,
            height = 16.dp
        )
        Spacer(modifier = Modifier.height(Quire.spacing.s1))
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
                color = Quire.colors.ruleSoft,
                shape = Quire.shapes.xs,
            )
    )
}
