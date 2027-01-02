package favorites

import IconBack
import IconDelete
import IconSound
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import components.cardClickable
import components.listItemClickable
import components.iconButtonClickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import kotlinx.coroutines.launch
import localization.AppStrings
import localization.String
import search.SearchTextField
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
            .padding(16.dp)
    ) {
        Toolbar {
            component.onBackPressed()
        }

        with(sharedTransitionScope) {
            SearchTextField(
                searchQuery = "",
                onValueChange = {},
                onSearchCleared = {},
                isEnabled = false,
                placeholder = String(AppStrings.search.placeholder),
                modifier = Modifier.cardClickable { component.openSearch() }.sharedBounds(
                    rememberSharedContentState(key = "search"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            favoritesData.value.symbolToFavourites.let {
                it.keys.forEach { symbol ->
                    item {
                        Text(
                            symbol,
                            style = MaterialTheme.typography.headlineMedium,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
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
    // Coroutine scope for animations
    val coroutineScope = rememberCoroutineScope()

    // Animatable for smooth animations
    val offsetX = remember { Animatable(0f) }

    // Threshold to trigger the swipe action (in dp)
    val swipeThreshold = -150f

    // Maximum swipe distance (in dp)
    val maxSwipeDistance = -160f

    // Animation specs for smooth spring animations
    val animationSpec: AnimationSpec<Float> = SpringSpec(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    // Calculate background alpha based on swipe progress
    val deleteBackgroundAlpha = animateFloatAsState(
        targetValue = min(1f, abs(offsetX.value / swipeThreshold)),
        animationSpec = spring(stiffness = Spring.StiffnessLow)
    )

    // Calculate delete icon alpha based on swipe progress
    val deleteIconAlpha = animateFloatAsState(
        targetValue = min(1f, abs(offsetX.value / swipeThreshold) * 1.5f),
        animationSpec = spring(stiffness = Spring.StiffnessLow)
    )

    // Background color changes based on swipe progress
    val backgroundColor = if (offsetX.value <= swipeThreshold) {
        Color.Red.copy(alpha = deleteBackgroundAlpha.value)
    } else {
        Color.Red.copy(alpha = deleteBackgroundAlpha.value * 0.7f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
    ) {
        // Delete background with icon
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(backgroundColor)
                .padding(end = 16.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Icon(
                imageVector = IconDelete,
                contentDescription = "Delete",
                modifier = Modifier
                    .size(24.dp)
                    .alpha(deleteIconAlpha.value),
                tint = Color.White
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
                .background(Color.White)
                .listItemClickable(onClick = onWordClicked),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .padding(vertical = 16.dp, horizontal = 16.dp)
            ) {
                Text(
                    favoriteWord.word,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    favoriteWord.type,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 16.sp,
                )
            }

            // Same rule as the word card: no speaker when the word has no audio.
            if (favoriteWord.pronounceURI.isNotBlank()) {
                IconButton(
                    onClick = onPronounceClicked,
                ) {
                    Icon(
                        IconSound,
                        contentDescription = "Play word"
                    )
                }
            }
        }
    }

    // Add some spacing between items
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun Toolbar(onBackPressed: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = IconBack,
            contentDescription = "Back",
            modifier = Modifier
                .iconButtonClickable(onClick = onBackPressed)
                .padding(16.dp)
                .align(Alignment.CenterStart)
        )

        Text(
            "Favorites",
            Modifier.align(Alignment.Center),
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
