//
//  RootView.swift
//  iosApp
//
//  Created by Andrey on 12/02/2024.
//  Copyright © 2024 orgName. All rights reserved.
//

import Foundation
import SwiftUI
import shared

struct RootView: View {
    let root: RootComponent

    var body: some View {
        StackView(
            stackValue: StateValue(root.childStack),
            getTitle: {
                switch $0 {
                case is RootComponentChild.Home: return "Notes"
                case is RootComponentChild.NoteDetails: return "Details"
                default: return ""
                }
            },
            onBack: root.onBackClicked,
            childContent: { component in
                EmptyView()
            }
        )
    }
}

