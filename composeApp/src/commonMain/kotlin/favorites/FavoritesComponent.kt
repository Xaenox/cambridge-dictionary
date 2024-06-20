package favorites

import DictionaryRepository
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.essenty.lifecycle.doOnResume
import kotlinx.coroutines.Job
import utils.OnOutput
import utils.componentScope
import utils.safeLaunch


interface FavoritesComponent

class DefaultFavoritesComponent(
    componentContext: ComponentContext,
    private val dictionaryRepository: DictionaryRepository,
) : FavoritesComponent, ComponentContext by componentContext
