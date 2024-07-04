import UIKit
import SwiftUI
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {

   private let lifecycle: LifecycleLifecycleRegistry

   init(lifecycle: LifecycleLifecycleRegistry) {
       self.lifecycle = lifecycle
   }

   func makeUIViewController(context: Context) -> UIViewController {
       MainViewControllerKt.MainViewController(
               lifecycle: lifecycle
       )
   }

   func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
   private let lifecycle: LifecycleLifecycleRegistry

   init(lifecycle: LifecycleLifecycleRegistry) {
       self.lifecycle = lifecycle
   }

   var body: some View {
        ComposeView(lifecycle: lifecycle)
                .ignoresSafeArea(.keyboard) // Compose has own keyboard handler
   }
}



