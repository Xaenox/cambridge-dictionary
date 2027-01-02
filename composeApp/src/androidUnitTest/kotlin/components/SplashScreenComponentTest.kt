package components

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.create
import error.domain.ErrorHandler
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import remoteconfig.RemoteConfigManager
import remoteconfig.domain.usecase.*
import settings.SettingsRepository
import update.PlatformUpdateHandler
import update.UpdateManager
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SplashScreenComponentTest {
    private val dispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val outputs = mutableListOf<SplashScreenComponent.Output>()
    private val settings = mockk<SettingsRepository>(relaxed = true)
    private val errors = mockk<ErrorHandler>(relaxed = true)
    private val fetch = mockk<FetchAndActivateRemoteConfigUseCase>()
    private val getBoolean = mockk<GetBooleanConfigUseCase>()
    private val getString = mockk<GetStringConfigUseCase>()
    private var callback: ((Boolean) -> Unit)? = null
    private var requiresUpdate = false
    private val remoteConfig = RemoteConfigManager(
        mockk(relaxed = true), fetch, mockk(relaxed = true), getBoolean,
        getString, mockk(relaxed = true), mockk(relaxed = true),
    )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        lifecycle.create()
        coEvery { settings.isOnboardingCompleted() } returns true
        every { fetch.invoke(any()) } answers { callback = firstArg() }
        every { getBoolean.invoke(any(), any()) } answers { requiresUpdate }
        every { getString.invoke(any(), any()) } answers {
            when (firstArg<String>()) {
                "min_required_version", "last_version" -> "2.0"
                else -> secondArg()
            }
        }
    }

    @AfterTest
    fun tearDown() {
        lifecycle.destroy()
        Dispatchers.resetMain()
    }

    @Test
    fun shouldWaitForSlowConfigAndBlockMandatoryUpdate() = runTest(dispatcher) {
        val component = createComponent()
        advanceTimeBy(2_000)
        runCurrent()
        assertIs<SplashScreenComponent.State.Loading>(component.state.value)
        assertTrue(outputs.isEmpty())

        requiresUpdate = true
        callback?.invoke(true)
        runCurrent()

        assertIs<SplashScreenComponent.State.UpdateRequired>(component.state.value)
        assertTrue(outputs.isEmpty())
    }

    @Test
    fun shouldUseCachedMandatoryUpdateWhenFetchFails() = runTest(dispatcher) {
        requiresUpdate = true
        val component = createComponent()
        runCurrent()
        callback?.invoke(false)
        advanceTimeBy(1_000)
        runCurrent()

        assertIs<SplashScreenComponent.State.UpdateRequired>(component.state.value)
        assertTrue(outputs.isEmpty())
    }

    @Test
    fun shouldContinueOfflineAfterBoundedWaitWithoutCachedUpdate() = runTest(dispatcher) {
        val component = createComponent()
        advanceTimeBy(6_000)
        runCurrent()

        assertIs<SplashScreenComponent.State.Completed>(component.state.value)
        assertEquals(listOf<SplashScreenComponent.Output>(SplashScreenComponent.Output.NavigateToHome), outputs)
    }

    @Test
    fun shouldNotNavigateAfterComponentIsDestroyed() = runTest(dispatcher) {
        createComponent()
        runCurrent()
        lifecycle.destroy()
        callback?.invoke(true)
        advanceTimeBy(6_000)
        runCurrent()

        assertTrue(outputs.isEmpty())
    }

    private fun createComponent(): DefaultSplashScreenComponent {
        val platform = mockk<PlatformUpdateHandler>()
        every { platform.getCurrentAppVersion() } returns "1.4.1"
        return DefaultSplashScreenComponent(
            DefaultComponentContext(lifecycle), UpdateManager(remoteConfig, platform),
            settings, errors, outputs::add,
        )
    }
}
