package utils

import com.arkivanov.decompose.ComponentContext
import org.koin.core.component.KoinComponent
import org.koin.core.module.Module

expect val platformModule: Module

//class ComponentFactory: KoinComponent
//
//val ComponentContext.componentFactory: ComponentFactory
//    get() = ComponentFactory()