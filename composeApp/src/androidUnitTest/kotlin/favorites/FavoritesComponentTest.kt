package favorites

import DictionaryRepository
import analytics.AnalyticsTracker
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import utils.MediaController
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesComponentTest {
    private val dispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val mediaController = mockk<MediaController>(relaxed = true)
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        lifecycle.create()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun shouldNotPlayOrTrackWhenTheWordHasNoAudio() = runTest(dispatcher) {
        component().onPronounceClicked(favorite(pronounceURI = ""))
        component().onPronounceClicked(favorite(pronounceURI = "  "))
        advanceUntilIdle()

        coVerify(exactly = 0) { mediaController.playSound(any()) }
        verify(exactly = 0) { analytics.logEvent("pronunciation_played", any()) }
    }

    @Test
    fun shouldPlayAndTrackWhenTheWordHasAudio() = runTest(dispatcher) {
        component().onPronounceClicked(favorite(pronounceURI = "https://example.com/love.mp3"))
        advanceUntilIdle()

        coVerify(exactly = 1) { mediaController.playSound("https://example.com/love.mp3") }
        verify(exactly = 1) { analytics.logEvent("pronunciation_played", any()) }
    }

    private fun component() = DefaultFavoritesComponent(
        componentContext = DefaultComponentContext(lifecycle),
        dictionaryRepository = mockk<DictionaryRepository>(relaxed = true),
        mediaController = mediaController,
        analytics = analytics,
        onOutput = {},
    )

    private fun favorite(pronounceURI: String) =
        Favorites(word = "love", type = "noun", pronounceURI = pronounceURI)
}
