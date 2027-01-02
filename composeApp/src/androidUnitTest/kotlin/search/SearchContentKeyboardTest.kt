package search

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.test.platform.app.InstrumentationRegistry
import com.arkivanov.decompose.value.MutableValue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A hardware keyboard Enter sends key down (runs the IME search action) and then
 * key up. The key up must not reach the back arrow and close the screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [34])
@OptIn(ExperimentalTestApi::class, ExperimentalSharedTransitionApi::class)
class SearchContentKeyboardTest {
    @get:Rule
    val compose = createComposeRule()

    private val component = RecordingSearchComponent()

    @Test
    fun shouldSubmitAndStayOnSearchWhenHardwareEnterIsPressed() {
        // A hardware key press takes the window out of touch mode.
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        compose.setContent {
            SharedTransitionLayout {
                AnimatedVisibility(visible = true) {
                    SearchContent(
                        component = component,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this,
                    )
                }
            }
        }
        compose.waitForIdle()

        val field = compose.onNode(hasSetTextAction())
        field.performTextInput("hello")
        field.performKeyInput { pressKey(Key.Enter) }
        compose.waitForIdle()

        assertEquals(1, component.submitCount)
        assertEquals(0, component.backCount, "Enter key up must not press the back arrow")
    }

    private class RecordingSearchComponent : SearchComponent {
        override val searchQuery = MutableValue("")
        override val searchResults = MutableValue(SearchResultList.empty())
        override val filters = MutableValue(FilterList.empty())
        // Loading shows only the progress indicator, so no string resources are needed.
        override val isLoading = MutableValue(true)
        override val hasError = MutableValue(false)
        override val errorType = MutableValue(SearchErrorType.UNKNOWN)
        var submitCount = 0
        var backCount = 0

        override fun onSearchQueryChanged(query: String) {
            searchQuery.value = query
        }

        override fun onSearchSubmitted() {
            submitCount++
        }

        override fun onRetryClicked() = Unit
        override fun onSearchCleared() = Unit
        override fun onFilterClicked(filter: Filter) = Unit
        override fun onSearchResultClicked(result: SearchResult) = Unit
        override fun onPronounceClicked(pronounceURI: String) = Unit

        override fun onBackButtonClicked() {
            backCount++
        }

        override fun getScreenName(): String = "search"
    }
}
