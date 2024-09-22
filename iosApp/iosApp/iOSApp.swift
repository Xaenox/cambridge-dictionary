import SwiftUI
import Firebase

@main
struct iOSApp: App {
    private var lifecycle = LifecycleRegistryKt.LifecycleRegistry()
    
    init(lifecycle: <#type#> = LifecycleRegistryKt.LifecycleRegistry()) {
        self.lifecycle = lifecycle
        FirebaseApp.configure()
    }

	var body: some Scene {
		WindowGroup {
			ContentView(lifecycle:lifecycle)
		}
	}
}
