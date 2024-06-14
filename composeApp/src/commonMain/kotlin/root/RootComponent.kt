package root

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.value.Value
import home.HomeComponent
import kotlinx.serialization.Serializable
import utils.ComponentFactory

interface RootComponent {
    /**
     * The stack of child components.
     */
    val childStack: Value<ChildStack<*, Child>>

    fun openHome()

    fun openFavorites()

    fun openSettings()

    sealed class Child {
        data class Home(val component: HomeComponent) : Child()
        data object Favorites : Child()
        data object Settings : Child()
    }

}

class DefaultRootComponent(
    componentContext: ComponentContext,
    private val componentFactory: ComponentFactory
) : RootComponent, ComponentContext by componentContext {
    private val navigation = StackNavigation<Config>()

    override val childStack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Home,
        handleBackButton = true,
        childFactory = ::createChild
    )

    override fun openHome() {
        navigation.bringToFront(Config.Home)
    }

    override fun openFavorites() {
        navigation.bringToFront(Config.Favorites)
    }

    override fun openSettings() {
        navigation.bringToFront(Config.Settings)
    }


    private fun createChild(
        config: Config,
        componentContext: ComponentContext
    ): RootComponent.Child = when (config) {
        Config.Favorites -> RootComponent.Child.Favorites
        Config.Home -> RootComponent.Child.Home(
            componentFactory.createHomeComponent(
                componentContext = componentContext,
                onOutput = ::onHomeOutput
            )
        )
        Config.Settings -> RootComponent.Child.Settings
        Config.Search -> TODO()
    }

    private fun onHomeOutput(output: HomeComponent.Output) {
        when (output) {
            HomeComponent.Output.Search -> navigation.push(Config.Search)
        }
    }


    @Serializable
    private sealed class Config {
        @Serializable
        data object Home : Config()

        @Serializable
        data object Favorites : Config()

        @Serializable
        data object Settings : Config()

        @Serializable
        data object Search : Config()
    }
}
