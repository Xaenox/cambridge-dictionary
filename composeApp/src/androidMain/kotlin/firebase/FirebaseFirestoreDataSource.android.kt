package firebase

import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

actual class FirebaseFirestoreDataSource {
    actual suspend fun add(collection: String, document: String, data: Any) {
        Firebase.firestore.collection(collection).document(document).set(data).await()
    }

    actual suspend fun update(collection: String, document: String, data: Map<String, Any>) {
        Firebase.firestore.collection(collection).document(document).update(data)
    }

    actual suspend fun get(collection: String): Any? {
        return Firebase.firestore.collection(collection).get().await()
    }

    actual suspend fun delete(collection: String) {
        Firebase.firestore.collection(collection).document().delete().await()
    }

}package firebase

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

actual class FirebaseFirestoreDataSource {
    private val firestore = FirebaseFirestore.getInstance()

    actual suspend fun add(collection: String, document: String, data: Any) {
        firestore.collection(collection).document(document).set(data).await()
    }

    actual suspend fun update(collection: String, document: String, data: Map<String, Any>) {
        firestore.collection(collection).document(document).update(data).await()
    }

    actual suspend fun get(collection: String): Any? {
        return firestore.collection(collection).get().await()
    }

    actual suspend fun delete(collection: String) {
        val documents = firestore.collection(collection).get().await()
        for (document in documents) {
            document.reference.delete().await()
        }
    }

    suspend fun updateUserFcmToken(userId: String, token: String) {
        firestore.collection("users").document(userId)
            .update(mapOf("fcmToken" to token))
            .await()
    }
}
package firebase

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

actual class FirebaseFirestoreDataSource {
    private val firestore = FirebaseFirestore.getInstance()

    actual suspend fun add(collection: String, document: String, data: Any) {
        firestore.collection(collection).document(document).set(data).await()
    }

    actual suspend fun update(collection: String, document: String, data: Map<String, Any>) {
        firestore.collection(collection).document(document).update(data).await()
    }

    actual suspend fun get(collection: String): Any? {
        return firestore.collection(collection).get().await()
    }

    actual suspend fun delete(collection: String) {
        val documents = firestore.collection(collection).get().await()
        for (document in documents) {
            document.reference.delete().await()
        }
    }

    actual suspend fun updateUserFcmToken(userId: String, token: String) {
        firestore.collection("users").document(userId)
            .update(mapOf("fcmToken" to token))
            .await()
    }
}
