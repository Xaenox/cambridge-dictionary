import SwiftUI
import Firebase

@main
struct iOSApp: App {
    private var lifecycle = LifecycleRegistryKt.LifecycleRegistry()

    init() {
        FirebaseApp.configure()

        // Initialize Amplitude
        analytics.AmplitudeAnalyticsHelper().initialize(apiKey: "YOUR_AMPLITUDE_API_KEY") // Replace with your actual API key
    }

	var body: some Scene {
		WindowGroup {
			ContentView(lifecycle:lifecycle)
		}
	}
}
