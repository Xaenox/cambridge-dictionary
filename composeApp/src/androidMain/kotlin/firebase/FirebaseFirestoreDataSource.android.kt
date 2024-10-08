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

}