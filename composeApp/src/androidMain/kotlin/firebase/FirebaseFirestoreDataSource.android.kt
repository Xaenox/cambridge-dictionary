package firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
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

    actual suspend fun exists(collection: String, document: String): Boolean {
        return firestore.collection(collection).document(document).get().await().exists()
    }

    actual suspend fun delete(collection: String) {
        val documents = firestore.collection(collection).get().await()
        for (document in documents) {
            document.reference.delete().await()
        }
    }

    actual suspend fun setWithMerge(collection: String, document: String, data: Map<String, Any>) {
        firestore.collection(collection)
            .document(document)
            .set(data, SetOptions.merge())
            .await()
    }

    actual suspend fun removeFields(collection: String, document: String, fields: List<String>) {
        val updates = fields.associateWith { FieldValue.delete() }
        firestore.collection(collection)
            .document(document)
            .update(updates)
            .await()
    }
}
