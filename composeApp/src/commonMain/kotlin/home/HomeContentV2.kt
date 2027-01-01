@file:OptIn(ExperimentalSharedTransitionApi::class)

package home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.style.TextAlign
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import components.VerticallyAnchored
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.components.QChip
import dev.xaenox.uilib.components.QSearchField
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.icons.QIcons
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
import home.HomeComponent.Companion.SEARCH_SOURCE_CLIPBOARD
import home.HomeComponent.Companion.SEARCH_SOURCE_SEARCH_BAR
import localization.AppStrings
import localization.String
import org.jetbrains.compose.ui.tooling.preview.Preview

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
        modifier = modifier.fillMaxSize().background(Quire.colors.bg),
        header = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Quire.spacing.s6),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = String(AppStrings.home.searchFocusTitle),
                    style = Quire.typography.titleL,
                    textAlign = TextAlign.Center,
                    color = Quire.colors.ink,
                )
                Spacer(modifier = Modifier.height(Quire.spacing.s2))
                Text(
                    text = String(AppStrings.home.searchFocusSubtitle),
                    style = Quire.typography.body,
                    color = Quire.colors.inkMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height((Quire.spacing.s6 + Quire.spacing.s1)))
            }
        },
        footer = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Quire.spacing.s6),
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
                            .padding(top = Quire.spacing.s3),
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
                                    .padding(bottom = Quire.spacing.s6)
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
                                .padding(bottom = Quire.spacing.s6),
                        )
                    }
                }
            }
        },
    ) {
        with(sharedTransitionScope) {
            QSearchField(
                value = "",
                onValueChange = {},
                enabled = false,
                placeholder = String(AppStrings.home.searchPlaceholder),
                modifier = Modifier
                    .padding(horizontal = Quire.spacing.s6)
                    .sharedBounds(
                        rememberSharedContentState(key = "search"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(),
                    )
                    .qClickable(onClick = { component.openSearch(source = SEARCH_SOURCE_SEARCH_BAR) }),
            )
        }
    }
}

private fun readClipboardSnippet(clipboardManager: ClipboardManager): String? =
    clipboardManager.getText()?.text?.trim()?.takeIf { it.isNotBlank() }

@Composable
private fun PasteFromClipboardCard(
    clipboardText: String,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dashColor = Quire.colors.edge
    val cardStroke = Quire.dimensions.cardStroke
    val cardShape = Quire.shapes.md
    val spacing = Quire.spacing

    val preview = buildString {
        append('“')
        append(
            if (clipboardText.length > CLIPBOARD_PREVIEW_MAX_LENGTH)
                clipboardText.take(CLIPBOARD_PREVIEW_MAX_LENGTH) + '…'
            else clipboardText,
        )
        append('”')
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val strokeStyle = Stroke(
                    width = cardStroke.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(spacing.s3.toPx(), spacing.s2.toPx()), 0f),
                )
                drawRoundRect(
                    color = dashColor,
                    size = size,
                    cornerRadius = CornerRadius(cardShape.topStart.toPx(size, this)),
                    style = strokeStyle,
                )
            }
            .padding(horizontal = Quire.spacing.s4, vertical = (Quire.spacing.s3 + Quire.spacing.s0)),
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
                    imageVector = QIcons.Clipboard,
                    contentDescription = null,
                    tint = Quire.colors.inkMuted,
                    modifier = Modifier
                        .size((Quire.spacing.s4 + Quire.spacing.s0))
                        .align(Alignment.CenterVertically),
                )
                Spacer(modifier = Modifier.width(Quire.spacing.s3))
                Column {
                    Text(
                        text = String(AppStrings.home.pasteFromClipboard),
                        style = Quire.typography.label,
                        color = Quire.colors.ink,
                    )
                    Spacer(modifier = Modifier.height(Quire.spacing.s0))
                    Text(
                        text = preview,
                        style = Quire.typography.body,
                        color = Quire.colors.inkMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.width((Quire.spacing.s2 + Quire.spacing.s0)))

            QButton(
                onClick = onPaste,
                variant = QButtonVariant.Secondary,
            ) {
                Text(
                    text = String(AppStrings.home.pasteAction),
                    style = Quire.typography.label,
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
            style = Quire.typography.caps,
            color = Quire.colors.accent,
        )
        Spacer(modifier = Modifier.height(Quire.spacing.s2))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Quire.spacing.s2),
            verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2),
        ) {
            words.forEachIndexed { index, word ->
                QChip(text = word, onClick = { onWordClicked(word, index) })
            }
        }
    }
}

private abstract class PreviewHomeComponent : HomeComponent {
    override val wordOfTheDay: Value<WordOfTheDay> = MutableValue(WordOfTheDay.emptyWord())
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
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Navy) {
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
