@file:OptIn(ExperimentalSharedTransitionApi::class)

package home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import components.VerticallyAnchored
import dev.xaenox.uilib.components.cardClickable
import dev.xaenox.uilib.components.icons.IconClipboard
import dev.xaenox.uilib.components.icons.IconSearch
import home.HomeComponent.Companion.SEARCH_SOURCE_CLIPBOARD
import home.HomeComponent.Companion.SEARCH_SOURCE_SEARCH_BAR
import localization.AppStrings
import localization.String
import org.jetbrains.compose.ui.tooling.preview.Preview

private val AccentSalmon = Color(0xFFD97B5A)
private val BackgroundColor = Color(0xFFF9F9F9)
private val BorderDark = Color(0xFF1A1A1A)
private val ChipBorderColor = Color(0xFFCCCCCC)
private val TextPrimary = Color(0xFF1A1A1A)

private const val RECENT_CHIPS_LIMIT = 10
private const val CLIPBOARD_PREVIEW_MAX_LENGTH = 55

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HomeContentV2(
    component: HomeComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    clipboardTextOverride: String? = null,
) {
    val recentSearches by component.recentSearch.subscribeAsState()
    val suggestedWords by component.suggestedWords.subscribeAsState()
    val clipboardManager = LocalClipboardManager.current

    // Read clipboard once per composition entry. On iOS 14+ each read triggers a
    // "Pasted from …" system banner, so refreshing on every resume would spam it.
    // Trade-off: clipboard picked up on app start, not on mid-session foreground.
    val clipboardText = remember(clipboardTextOverride) {
        clipboardTextOverride ?: readClipboardSnippet(clipboardManager)
    }

    VerticallyAnchored(
        centerFraction = 0.5f,
        selfHeightOffset = -1f,
        modifier = modifier.fillMaxSize().background(BackgroundColor),
        header = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = String(AppStrings.home.searchFocusTitle),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = String(AppStrings.home.searchFocusSubtitle),
                    fontSize = 14.sp,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(28.dp))
            }
        },
        footer = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
            ) {
                if (!clipboardText.isNullOrBlank()) {
                    PasteFromClipboardCard(
                        clipboardText = clipboardText,
                        onPaste = {
                            component.openSearch(
                                query = clipboardText,
                                source = SEARCH_SOURCE_CLIPBOARD,
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp),
                    )
                }
                when {
                    recentSearches.isNotEmpty() -> {
                        with(sharedTransitionScope) {
                            RecentSearchChips(
                                label = String(AppStrings.home.searchFocusRecentLabel),
                                words = recentSearches,
                                onWordClicked = component::openRecentSearchWord,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 24.dp)
                                    .sharedBounds(
                                        rememberSharedContentState(key = "recent_searches"),
                                        animatedVisibilityScope = animatedVisibilityScope,
                                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(),
                                    ),
                            )
                        }
                    }
                    suggestedWords.isNotEmpty() -> {
                        LaunchedEffect(Unit) {
                            component.trackSuggestionsShown()
                        }
                        SuggestedWordsChips(
                            label = String(AppStrings.home.tryTheseWords),
                            words = suggestedWords,
                            onWordClicked = component::onSuggestionClicked,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp),
                        )
                    }
                }
            }
        },
    ) {
        with(sharedTransitionScope) {
            SearchFieldPlaceholder(
                placeholder = String(AppStrings.home.searchPlaceholder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .sharedBounds(
                        rememberSharedContentState(key = "search"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(),
                    )
                    .cardClickable {
                        component.openSearch(source = SEARCH_SOURCE_SEARCH_BAR)
                    },
            )
        }
    }
}

private fun readClipboardSnippet(clipboardManager: ClipboardManager): String? =
    clipboardManager.getText()?.text?.trim()?.takeIf { it.isNotBlank() }

@Composable
private fun SearchFieldPlaceholder(
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.5.dp, BorderDark, RoundedCornerShape(16.dp))
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = IconSearch,
            contentDescription = null,
            tint = Color.Gray.copy(alpha = 0.65f),
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = placeholder,
            fontSize = 16.sp,
            color = Color.Gray.copy(alpha = 0.65f),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun PasteFromClipboardCard(
    clipboardText: String,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dashColor = Color.Gray.copy(alpha = 0.38f)

    val preview = buildString {
        append('\u201C')
        append(
            if (clipboardText.length > CLIPBOARD_PREVIEW_MAX_LENGTH)
                clipboardText.take(CLIPBOARD_PREVIEW_MAX_LENGTH) + '\u2026'
            else clipboardText,
        )
        append('\u201D')
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val strokeStyle = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f),
                )
                drawRoundRect(
                    color = dashColor,
                    size = size,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = strokeStyle,
                )
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = IconClipboard,
                    contentDescription = null,
                    tint = Color.Gray.copy(alpha = 0.65f),
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.CenterVertically),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = String(AppStrings.home.pasteFromClipboard),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = preview,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            OutlinedButton(
                onClick = onPaste,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, AccentSalmon),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            ) {
                Text(
                    text = String(AppStrings.home.pasteAction),
                    color = AccentSalmon,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecentSearchChips(
    label: String,
    words: List<String>,
    onWordClicked: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    WordChipsSection(
        label = label,
        words = words.take(RECENT_CHIPS_LIMIT),
        onWordClicked = { word, _ -> onWordClicked(word) },
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SuggestedWordsChips(
    label: String,
    words: List<String>,
    onWordClicked: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    WordChipsSection(
        label = label,
        words = words,
        onWordClicked = onWordClicked,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordChipsSection(
    label: String,
    words: List<String>,
    onWordClicked: (word: String, index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            letterSpacing = 1.sp,
            style = MaterialTheme.typography.labelSmall,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            words.forEachIndexed { index, word ->
                SuggestionChip(
                    onClick = { onWordClicked(word, index) },
                    label = {
                        Text(text = word, fontSize = 14.sp)
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = Color.White,
                    ),
                    border = SuggestionChipDefaults.suggestionChipBorder(
                        enabled = true,
                        borderColor = ChipBorderColor,
                        borderWidth = 1.dp,
                    ),
                )
            }
        }
    }
}

private abstract class PreviewHomeComponent : HomeComponent {
    override val wordOfTheDay: Value<WordOfTheDay> = MutableValue(WordOfTheDay.emptyWord())
    override val dailyQuiz: Value<DailyQuiz> = MutableValue(DailyQuiz.emptyQuiz())
    override val suggestedWords: Value<List<String>> = MutableValue(
        listOf("hello", "beautiful", "serendipity", "wanderlust", "coffee", "music"),
    )

    override fun openSearch(query: String, source: String) {}
    override fun openRecentSearchWord(word: String) {}
    override fun openWordOfTheDayDetails(word: String) {}
    override fun onSuggestionClicked(word: String, position: Int) {}
    override fun trackSuggestionsShown() {}
    override fun onNavigatingAway() {}
    override fun getScreenName(): String = "home_v2_preview"
}

private object PreviewHomeComponentEmpty : PreviewHomeComponent() {
    override val recentSearch: Value<List<String>> = MutableValue(emptyList())
}

private object PreviewHomeComponentWithHistory : PreviewHomeComponent() {
    override val recentSearch: Value<List<String>> = MutableValue(
        listOf("serendipity", "ephemeral", "pragmatic", "nuance"),
    )
}

@Preview
@Composable
private fun HomeV2_EmptyState_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                HomeContentV2(
                    component = PreviewHomeComponentEmpty,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                )
            }
        }
    }
}

@Preview
@Composable
private fun HomeV2_RecentSearches_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                HomeContentV2(
                    component = PreviewHomeComponentWithHistory,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                )
            }
        }
    }
}

@Preview
@Composable
private fun HomeV2_WithClipboard_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                HomeContentV2(
                    component = PreviewHomeComponentEmpty,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                    clipboardTextOverride = "...she felt a deep melancholy and could not explain why",
                )
            }
        }
    }
}

@Preview
@Composable
private fun HomeV2_Full_Preview() {
    MaterialTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                HomeContentV2(
                    component = PreviewHomeComponentWithHistory,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                    clipboardTextOverride = "...she felt a deep melancholy and could not explain why",
                )
            }
        }
    }
}
