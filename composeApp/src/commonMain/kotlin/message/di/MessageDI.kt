package message.di

import com.arkivanov.decompose.ComponentContext
import message.domain.MessageInteractor
import message.presentation.DefaultMessageComponent
import message.presentation.MessageComponent
import org.koin.core.component.get
import org.koin.dsl.module
import utils.ComponentFactory

fun messageModule() = module {
    single { MessageInteractor() }
}

fun ComponentFactory.createMessageComponent(
    componentContext: ComponentContext,
): MessageComponent = DefaultMessageComponent(
    componentContext = componentContext,
    messageInteractor = get()
)