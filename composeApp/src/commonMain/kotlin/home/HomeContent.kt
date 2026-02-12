package home

import androidx.compose.animation.*
import androidx.compose.animation.SharedTransitionScope.*
import androidx.compose.animation.SharedTransitionScope.PlaceHolderSize.Companion.contentSize
import androidx.compose.animation.core.Spring.StiffnessMediumLow
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cambridge_dictionary.composeapp.generated.resources.Res
import cambridge_dictionary.composeapp.generated.resources.worldoftheday
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import components.*
import localization.AppStrings
import localization.String
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview


@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PreviewWrapper(content: @Composable () -> Unit) {
    SharedTransitionLayout {
        AnimatedVisibility(true) {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this@SharedTransitionLayout,
                LocalAnimatedVisibilityScope provides this
            ) {
                content()
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Preview
@Composable
fun HomeContentPreview() {
    PreviewWrapper {
        HomeContent(
            component = FakeHomeComponent,
            modifier = Modifier
                .fillMaxSize()
                .themeBackground(),
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HomeContent(
    component: HomeComponent,
    modifier: Modifier = Modifier,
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
            color = Theme.surfaceAccent,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        SearchTextField(
            searchQuery = "",
            onValueChange = {},
            onClearClick = {},
            isEnabled = false,
            textFieldColor = Theme.surfaceAdditional.distortion(),
            placeholder = String(AppStrings.home.searchPlaceholder),
            modifier = Modifier.cardClickable { component.openSearch() }
                .sharedElement("search")
        )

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

        RecentSearches(recentSearches.value) {
            component.openRecentSearchWord(it)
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
            .clickableWithoutRipple {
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

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun RecentSearches(recentSearches: List<String>, onClick: (String) -> Unit) {
    Text(
        text = String(AppStrings.home.recentSearches),
        style = MaterialTheme.typography.headlineMedium,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    if (recentSearches.isEmpty()) {
        Text(
            text = String(AppStrings.home.recentSearchesEmpty),
            fontSize = 14.sp,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            modifier = Modifier.padding(vertical = 12.dp)
        )
    } else {
        LazyColumn {
            items(recentSearches) { searchQuery ->
                Text(
                    text = searchQuery,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickableWithoutRipple {
                            onClick(searchQuery)
                        }
                        .padding(vertical = 12.dp)

                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedElement(
    key: String,
    boundsTransform: BoundsTransform = BoundsTransform { _, _ ->
        spring(
            stiffness = StiffnessMediumLow,
            visibilityThreshold = Rect.VisibilityThreshold
        )
    },
    placeHolderSize: PlaceHolderSize = contentSize,
    renderInOverlayDuringTransition: Boolean = true,
    zIndexInOverlay: Float = 0f,
    clipInOverlayDuringTransition: OverlayClip = ParentClip
): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: error("SharedTransitionScope not found")
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current ?: error("AnimatedVisibilityScope not found")

    with(sharedTransitionScope) {
        val state = rememberSharedContentState(key = key)

        return this@sharedElement.sharedElement(
            state,
            animatedVisibilityScope,
            boundsTransform,
            placeHolderSize,
            renderInOverlayDuringTransition,
            zIndexInOverlay,
            clipInOverlayDuringTransition
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedBounds(
    key: String,
    boundsTransform: BoundsTransform = BoundsTransform { _, _ ->
        spring(
            stiffness = StiffnessMediumLow,
            visibilityThreshold = Rect.VisibilityThreshold
        )
    },
    resizeMode: ResizeMode = ResizeMode.ScaleToBounds(ContentScale.FillWidth, Center),
    placeHolderSize: PlaceHolderSize = contentSize,
    renderInOverlayDuringTransition: Boolean = true,
    zIndexInOverlay: Float = 0f,
    clipInOverlayDuringTransition: OverlayClip = ParentClip
): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: error("SharedTransitionScope not found")
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current ?: error("AnimatedVisibilityScope not found")

    with(sharedTransitionScope) {
        val state = rememberSharedContentState(key = key)

        return this@sharedBounds.sharedBounds(
            sharedContentState = state,
            animatedVisibilityScope = animatedVisibilityScope,
            enter = fadeIn(),
            exit = fadeOut(),
            boundsTransform = boundsTransform,
            resizeMode = resizeMode,
            placeHolderSize = placeHolderSize,
            renderInOverlayDuringTransition = renderInOverlayDuringTransition,
            zIndexInOverlay = zIndexInOverlay,
            clipInOverlayDuringTransition = clipInOverlayDuringTransition
        )
    }
}

@ExperimentalSharedTransitionApi
private val ParentClip: OverlayClip =
    object : OverlayClip {
        override fun getClipPath(
            state: SharedContentState,
            bounds: Rect,
            layoutDirection: LayoutDirection,
            density: Density
        ): Path? {
            return state.parentSharedContentState?.clipPathInOverlay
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
