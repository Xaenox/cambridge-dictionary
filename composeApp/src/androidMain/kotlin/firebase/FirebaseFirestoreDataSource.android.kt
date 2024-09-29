package firebase

import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

actual class FirebaseFirestoreDataSource {
    actual suspend fun add(collection: String, data: Any) {
        Firebase.firestore.collection(collection).add(data).await()
    }

    actual suspend fun update(collection: String, id: String, data: Any) {
        Firebase.firestore.collection(collection).document().update(mapOf(id to data)).await()
    }

    actual suspend fun get(collection: String): Any? {
        return Firebase.firestore.collection(collection).get().await()
    }

    actual suspend fun delete(collection: String) {
        Firebase.firestore.collection(collection).document().delete().await()
    }

}