import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
//   private var lifecycle = LifecycleRegistryKt.LifecycleRegistry()

	var body: some Scene {
		WindowGroup {
            MainScreen()
//			ContentView(lifecycle:lifecycle)
		}
	}
}
