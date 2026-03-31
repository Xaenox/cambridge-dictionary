import Foundation
import FirebaseRemoteConfig
import ComposeApp

@objc public class SwiftFirebaseRemoteConfigBridge: NSObject, FirebaseRemoteConfigBridge {
    private let remoteConfig = RemoteConfig.remoteConfig()

    public func initialize(defaults: [String: Any]) {
        remoteConfig.setDefaults(defaults as? [String: NSObject] ?? [:])
        let settings = RemoteConfigSettings()
        settings.minimumFetchInterval = 3600
        remoteConfig.configSettings = settings
    }

    public func fetchAndActivate(completion: @escaping (Bool) -> Void) {
        remoteConfig.fetchAndActivate { status, error in
            completion(error == nil)
        }
    }

    public func getBoolean(key: String, defaultValue: Bool) -> Bool {
        let value = remoteConfig.configValue(forKey: key)
        return value.source == .static ? defaultValue : value.boolValue
    }

    public func getString(key: String, defaultValue: String) -> String {
        let value = remoteConfig.configValue(forKey: key)
        return value.source == .static ? defaultValue : (value.stringValue ?? defaultValue)
    }

    public func getLong(key: String, defaultValue: Int64) -> Int64 {
        let value = remoteConfig.configValue(forKey: key)
        return value.source == .static ? defaultValue : (value.numberValue?.int64Value ?? defaultValue)
    }

    public func getDouble(key: String, defaultValue: Double) -> Double {
        let value = remoteConfig.configValue(forKey: key)
        return value.source == .static ? defaultValue : (value.numberValue?.doubleValue ?? defaultValue)
    }
}
