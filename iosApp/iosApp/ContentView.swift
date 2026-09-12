import UIKit
import SwiftUI
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {
    private let lifecycle: LifecycleLifecycleRegistry
    private let bridges: IosBridges

    init(lifecycle: LifecycleLifecycleRegistry, bridges: IosBridges) {
        self.lifecycle = lifecycle
        self.bridges = bridges
    }

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(
            lifecycle: lifecycle,
            bridges: bridges
        )
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    private let lifecycle: LifecycleLifecycleRegistry
    private let bridges: IosBridges

    init(lifecycle: LifecycleLifecycleRegistry, bridges: IosBridges) {
        self.lifecycle = lifecycle
        self.bridges = bridges
    }

    var body: some View {
        ComposeView(lifecycle: lifecycle, bridges: bridges)
            .ignoresSafeArea(.keyboard)
            .ignoresSafeArea(.all)
    }
}
