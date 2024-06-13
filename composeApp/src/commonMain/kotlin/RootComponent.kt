import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.popTo
import com.arkivanov.decompose.value.Value
import kotlinx.serialization.Serializable

interface RootComponent {
    /**
     * The stack of child components.
     */
    val childStack: Value<ChildStack<*, Child>>

    sealed class Child {
        data object Main : Child()
    }

    /**
     * Called when the user clicks on the back button.
     * @param toIndex The index to which the stack should be popped.
     */
    fun onBackClicked(toIndex: Int)
}

class DefaultRootComponent(
    componentContext: ComponentContext,
) : RootComponent, ComponentContext by componentContext {
    private val navigation = StackNavigation<Config>()

    override val childStack: Value<ChildStack<*, RootComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Main,
        handleBackButton = true,
        childFactory = ::createChild
    )

    override fun onBackClicked(toIndex: Int) {
        navigation.popTo(index = toIndex)
    }

    private fun createChild(
        config: Config,
        componentContext: ComponentContext
    ): RootComponent.Child = RootComponent.Child.Main


    @Serializable
    private sealed class Config {
        @Serializable
        data object Main : Config()
    }
}
