package bridges

import platform.Foundation.NSError

// Container passed from Swift to Kotlin
class IosBridges(
    val auth: FirebaseAuthBridge,
    val firestore: FirebaseFirestoreBridge,
    val analytics: FirebaseAnalyticsBridge,
    val crashlytics: FirebaseCrashlyticsBridge,
    val messaging: FirebaseMessagingBridge,
    val remoteConfig: FirebaseRemoteConfigBridge
)

// ---- Auth Bridge ----
interface FirebaseAuthBridge {
    fun getCurrentUser(): Map<String, Any>?
    fun signInWithEmail(email: String, password: String, completion: (Map<String, Any>?, NSError?) -> Unit)
    fun signUpWithEmail(email: String, password: String, completion: (Map<String, Any>?, NSError?) -> Unit)
    fun signInWithGoogle(completion: (Map<String, Any>?, String?, NSError?) -> Unit) // user, idToken, error
    fun signInWithApple(completion: (Map<String, Any>?, NSError?) -> Unit)
    fun resetPassword(email: String, completion: (NSError?) -> Unit)
    fun logout(completion: (NSError?) -> Unit)
    fun deleteUser(completion: (NSError?) -> Unit)
}

// ---- Firestore Bridge ----
interface FirebaseFirestoreBridge {
    fun addDocument(collection: String, document: String, data: Map<String, Any>, completion: (NSError?) -> Unit)
    fun updateDocument(collection: String, document: String, data: Map<String, Any>, completion: (NSError?) -> Unit)
    fun getCollection(collection: String, completion: (Any?, NSError?) -> Unit)
    fun documentExists(collection: String, document: String, completion: (Boolean, NSError?) -> Unit)
    fun deleteCollection(collection: String, completion: (NSError?) -> Unit)
    fun setWithMerge(collection: String, document: String, data: Map<String, Any>, completion: (NSError?) -> Unit)
    fun removeFields(collection: String, document: String, fields: List<String>, completion: (NSError?) -> Unit)
}

// ---- Analytics Bridge ----
interface FirebaseAnalyticsBridge {
    fun logEvent(name: String, parameters: Map<String, Any>?)
    fun setUserId(userId: String?)
    fun setUserProperty(name: String, value: String)
}

// ---- Crashlytics Bridge ----
interface FirebaseCrashlyticsBridge {
    fun setUserId(userId: String)
    fun setCustomValue(value: String, forKey: String)
    fun recordError(domain: String, code: Int, message: String)
}

// ---- Messaging Bridge ----
interface FirebaseMessagingBridge {
    fun getToken(completion: (String?, NSError?) -> Unit)
    fun deleteToken(completion: (NSError?) -> Unit)
    fun subscribeToTopic(topic: String, completion: (NSError?) -> Unit)
    fun unsubscribeFromTopic(topic: String, completion: (NSError?) -> Unit)
}

// ---- Remote Config Bridge ----
interface FirebaseRemoteConfigBridge {
    fun initialize(defaults: Map<String, Any>)
    fun fetchAndActivate(completion: (Boolean) -> Unit)
    fun getBoolean(key: String, defaultValue: Boolean): Boolean
    fun getString(key: String, defaultValue: String): String
    fun getLong(key: String, defaultValue: Long): Long
    fun getDouble(key: String, defaultValue: Double): Double
}
