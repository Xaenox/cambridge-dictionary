package utils

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import home.DefaultHomeComponent
import home.HomeComponent

class ComponentFactory {

    fun createHomeComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<HomeComponent.Output>
    ): HomeComponent = DefaultHomeComponent(
        componentContext,
        DictionaryRepository(),
        onOutput
    )

}