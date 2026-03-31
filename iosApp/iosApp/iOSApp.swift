import SwiftUI
import Firebase
import FirebaseMessaging
import UserNotifications
import ComposeApp

class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate, MessagingDelegate {

    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
        FirebaseApp.configure()
        UNUserNotificationCenter.current().delegate = self
        Messaging.messaging().delegate = self
        return true
    }

    func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
        Messaging.messaging().apnsToken = deviceToken
    }

    func application(_ application: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: Error) {
        print("Failed to register for remote notifications: \(error.localizedDescription)")
    }

    func messaging(_ messaging: Messaging, didReceiveRegistrationToken fcmToken: String?) {
        guard let token = fcmToken else { return }
        print("FCM token: \(token)")
    }

    func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification, withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void) {
        completionHandler([.banner, .sound, .badge])
    }

    func userNotificationCenter(_ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse, withCompletionHandler completionHandler: @escaping () -> Void) {
        completionHandler()
    }
}

class RootHolder: ObservableObject {
    let lifecycle: LifecycleLifecycleRegistry
    let bridges: IosBridges

    init() {
        lifecycle = MainViewControllerKt.createLifecycleRegistry()
        bridges = IosBridges(
            auth: SwiftFirebaseAuthBridge(),
            firestore: SwiftFirebaseFirestoreBridge(),
            analytics: SwiftFirebaseAnalyticsBridge(),
            crashlytics: SwiftFirebaseCrashlyticsBridge(),
            messaging: SwiftFirebaseMessagingBridge(),
            remoteConfig: SwiftFirebaseRemoteConfigBridge()
        )
        MainViewControllerKt.lifecycleCreate(lifecycle: lifecycle)
    }

    deinit {
        MainViewControllerKt.lifecycleDestroy(lifecycle: lifecycle)
    }
}

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate
    @StateObject private var rootHolder = RootHolder()

    @Environment(\.scenePhase)
    var scenePhase: ScenePhase

    var body: some Scene {
        WindowGroup {
            ContentView(lifecycle: rootHolder.lifecycle, bridges: rootHolder.bridges)
                .onChange(of: scenePhase) { newPhase in
                    switch newPhase {
                    case .background:
                        MainViewControllerKt.lifecycleStop(lifecycle: rootHolder.lifecycle)
                    case .inactive:
                        MainViewControllerKt.lifecyclePause(lifecycle: rootHolder.lifecycle)
                    case .active:
                        MainViewControllerKt.lifecycleResume(lifecycle: rootHolder.lifecycle)
                    @unknown default:
                        break
                    }
                }
        }
    }
}
