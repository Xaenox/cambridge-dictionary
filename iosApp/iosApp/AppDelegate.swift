//
//  AppDelegate.swift
//  iosApp
//
//  Created by Andrey on 12/02/2024.
//  Copyright © 2024 orgName. All rights reserved.
//

import Foundation
import UIKit
import shared

class AppDelegate: NSObject, UIApplicationDelegate {
    override init() {
        IosDiKt.doInitKoin()
    }
    
    private var root: RootComponent? = nil
    
    func getRootComponent() -> RootComponent {
        if root == nil {
            root = DefaultRootComponent(
                componentContext: DefaultComponentContext(lifecycle: ApplicationLifecycle()), componentFactory: IosDiKt.getFactory()!
            )
        }
        return root!
    }
}
