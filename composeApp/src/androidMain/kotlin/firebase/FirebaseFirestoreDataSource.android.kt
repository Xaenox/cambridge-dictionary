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

}
