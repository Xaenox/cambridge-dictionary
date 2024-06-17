package utils

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import home.DefaultHomeComponent
import home.HomeComponent
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import search.DefaultSearchComponent
import search.SearchComponent
import word.DefaultWordDetailsComponent
import word.WordDetailsComponent

class ComponentFactory : KoinComponent {

    fun createHomeComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<HomeComponent.Output>
    ): HomeComponent = DefaultHomeComponent(
        componentContext,
        DictionaryRepository(get()),
        onOutput
    )

    fun createSearchComponent(
        componentContext: ComponentContext,
        onOutput: OnOutput<SearchComponent.Output>
    ): SearchComponent = DefaultSearchComponent(
        componentContext,
        DictionaryRepository(get()),
        onOutput
    )

    fun createWordDetailsComponent(
        componentContext: ComponentContext,
        word: String
    ): WordDetailsComponent = DefaultWordDetailsComponent(
        componentContext,
        DictionaryRepository(get()),
        word
    )

}