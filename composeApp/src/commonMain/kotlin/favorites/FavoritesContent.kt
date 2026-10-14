package favorites

import dev.xaenox.uilib.components.QAudioButton
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.components.QSectionDivider
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.foundation.rememberQRowPressProgress
import dev.xaenox.uilib.foundation.rowPressScale
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.getValue
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.IntOffset
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import kotlinx.coroutines.launch
import localization.AppStrings
import localization.String
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

@ExperimentalSharedTransitionApi
@Composable
fun FavoritesContent(
    component: FavoritesComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val favoritesData = component.favoritesWord.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Quire.spacing.s4)
    ) {
        Toolbar {
            component.onBackPressed()
        }

        with(sharedTransitionScope) {
            QSearchField(
                value = "",
                onValueChange = {},
                enabled = false,
                placeholder = String(AppStrings.search.placeholder),
                modifier = Modifier
                    .qClickable(onClick = { component.openSearch() })
                    .sharedBounds(
                        rememberSharedContentState(key = "search"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                    )
            )
        }

        Spacer(modifier = Modifier.height(Quire.spacing.s4))

        LazyColumn {
            favoritesData.value.symbolToFavourites.let {
                it.keys.forEach { symbol ->
                    item {
                        QSectionDivider(
                            label = symbol,
                            modifier = Modifier.padding(vertical = Quire.spacing.s2),
                        )
                    }
                    items(it[symbol]!!) { favoriteWord ->
                        FavoriteWord(
                            favoriteWord = favoriteWord,
                            onPronounceClicked = { component.onPronounceClicked(favoriteWord) },
                            onWordClicked = { component.onWordClicked(favoriteWord.word) },
                            onSwipeLeft = { word -> component.onSwipeLeft(word) })
                    }
                }
            }
        }

    }

}

@Composable
private fun FavoriteWord(
    favoriteWord: Favorites,
    onPronounceClicked: () -> Unit,
    onWordClicked: () -> Unit,
    onSwipeLeft: (String) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgress by rememberQRowPressProgress(interactionSource)

    // Coroutine scope for animations
    val coroutineScope = rememberCoroutineScope()

    // Animatable for smooth animations
    val offsetX = remember { Animatable(0f) }

    // Threshold to trigger the swipe action (in dp)
    val swipeThreshold = -150f

    // Maximum swipe distance (in dp)
    val maxSwipeDistance = -160f

    // Animation specs for smooth spring animations
    val motion = Quire.motion
    val animationSpec: AnimationSpec<Float> = motion.releaseSpec

    // Calculate background alpha based on swipe progress
    val deleteBackgroundAlpha = animateFloatAsState(
        targetValue = min(1f, abs(offsetX.value / swipeThreshold)),
        animationSpec = motion.stateFloatSpec
    )

    // Calculate delete icon alpha based on swipe progress
    val deleteIconAlpha = animateFloatAsState(
        targetValue = min(1f, abs(offsetX.value / swipeThreshold) * 1.5f),
        animationSpec = motion.stateFloatSpec
    )

    // Destructive action surface — themed error colour from the Quire Material scheme.
    val errorColor = Quire.colors.danger
    val onErrorColor = Quire.colors.onDanger
    val backgroundColor = if (offsetX.value <= swipeThreshold) {
        errorColor.copy(alpha = deleteBackgroundAlpha.value)
    } else {
        errorColor.copy(alpha = deleteBackgroundAlpha.value * 0.7f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Quire.shapes.md)
    ) {
        // Delete background with icon
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Quire.dimensions.favoriteDeleteHeight)
                .background(backgroundColor)
                .padding(end = Quire.spacing.s4),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                imageVector = QIcons.Delete,
                contentDescription = "Delete",
                modifier = Modifier
                    .size(Quire.spacing.s6)
                    .alpha(deleteIconAlpha.value),
                tint = onErrorColor
            )
        }

        // Foreground content
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        // Only allow dragging to the left (negative delta)
                        coroutineScope.launch {
                            // Limit the drag to maxSwipeDistance
                            val newValue = (offsetX.value + delta).coerceIn(maxSwipeDistance, 0f)
                            offsetX.snapTo(newValue)
                        }
                    },
                    onDragStopped = {
                        coroutineScope.launch {
                            if (offsetX.value <= swipeThreshold) {
                                // Animate to the end position
                                offsetX.animateTo(maxSwipeDistance, animationSpec)
                                // Trigger the delete action
                                onSwipeLeft(favoriteWord.word)
                                // Reset the offset with animation
                                offsetX.animateTo(0f, animationSpec)
                            } else {
                                // Reset the offset with animation
                                offsetX.animateTo(0f, animationSpec)
                            }
                        }
                    }
                )
                .rowPressScale(pressProgress)
                .background(Quire.colors.bg)
                .qClickable(
                    onClick = onWordClicked,
                    interactionSource = interactionSource,
                    clickFeedbackMillis = motion.rowClickFeedbackMillis,
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .padding(vertical = Quire.spacing.s4, horizontal = Quire.spacing.s4)
            ) {
                Text(
                    favoriteWord.word,
                    style = Quire.typography.titleS,
                    color = Quire.colors.ink,
                )
                Text(
                    favoriteWord.type,
                    style = Quire.typography.bodyItalic,
                    color = Quire.colors.inkSecondary,
                )
            }

            QAudioButton(
                playing = false,
                onClick = onPronounceClicked,
                modifier = Modifier.padding(end = Quire.spacing.s2),
            )
        }
    }

    // Add some spacing between items
    Spacer(modifier = Modifier.height(Quire.spacing.s2))
}

@Composable
private fun Toolbar(onBackPressed: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        QButton(
            onClick = onBackPressed,
            variant = QButtonVariant.Icon,
            leadingIcon = QIcons.Back,
            modifier = Modifier.align(Alignment.CenterStart),
            content = {},
        )

        Text(
            "Favorites",
            Modifier.align(Alignment.Center),
            style = Quire.typography.titleS,
            color = Quire.colors.ink,
        )
    }
}
