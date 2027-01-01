package update

import analytics.AnalyticsTracker
import error.domain.ErrorHandler
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.create
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import remoteconfig.RemoteConfigManager
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateComponentTest {
    private val dispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val manager = mockk<UpdateManager>()
    private val config = mockk<RemoteConfigManager>()
    private var callback: ((Boolean) -> Unit)? = null

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        lifecycle.create()
        every { config.fetchAndActivate(any()) } answers { callback = firstArg() }
    }

    @AfterTest
    fun tearDown() {
        lifecycle.destroy()
        Dispatchers.resetMain()
    }

    @Test
    fun shouldNotDismissMandatoryUpdateWhenConfigArrivesLate() = runTest(dispatcher) {
        every { manager.checkForUpdate() } returns updateInfo(required = true)
        val component = component()
        runCurrent()
        callback?.invoke(true)
        runCurrent()

        component.onDismiss()

        assertTrue(component.state.value.isVisible)
        assertTrue(component.state.value.updateInfo?.isUpdateRequired == true)
    }

    @Test
    fun shouldAllowDismissingOptionalUpdate() = runTest(dispatcher) {
        every { manager.checkForUpdate() } returns updateInfo(required = false)
        val component = component()
        runCurrent()
        callback?.invoke(true)
        runCurrent()

        component.onDismiss()

        assertFalse(component.state.value.isVisible)
    }

    private fun component() = DefaultUpdateComponent(
        DefaultComponentContext(lifecycle), manager, config, mockk<AnalyticsTracker>(relaxed = true),
        mockk<ErrorHandler>(relaxed = true),
    )

    private fun updateInfo(required: Boolean) = UpdateInfo(
        required, true, "Update", "Update required", "Update now", "1.4.1", "2.0",
    )
}
