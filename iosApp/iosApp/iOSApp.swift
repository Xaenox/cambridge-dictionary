import SwiftUI

@main
struct iOSApp: App {
    private var lifecycle = LifecycleRegistryKt.LifecycleRegistry()

	var body: some Scene {
		WindowGroup {
			ContentView(lifecycle:lifecycle)
		}
	}
}