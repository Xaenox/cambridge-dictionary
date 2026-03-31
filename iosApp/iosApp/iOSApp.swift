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

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate
    private var lifecycle = LifecycleRegistryKt.LifecycleRegistry()

    private var bridges: IosBridges {
        IosBridges(
            auth: SwiftFirebaseAuthBridge(),
            firestore: SwiftFirebaseFirestoreBridge(),
            analytics: SwiftFirebaseAnalyticsBridge(),
            crashlytics: SwiftFirebaseCrashlyticsBridge(),
            messaging: SwiftFirebaseMessagingBridge(),
            remoteConfig: SwiftFirebaseRemoteConfigBridge()
        )
    }

    var body: some Scene {
        WindowGroup {
            ContentView(lifecycle: lifecycle, bridges: bridges)
        }
    }
}
