package firebase

import bridges.FirebaseFirestoreBridge
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.Logger
import kotlin.coroutines.resume

actual class FirebaseFirestoreDataSource : KoinComponent {
    private val bridge: FirebaseFirestoreBridge by inject()
    private val TAG = "FirebaseFirestoreDataSource.iOS"

    actual suspend fun add(collection: String, document: String, data: Any) {
        val mapData = when (data) {
            is Map<*, *> -> data.entries.associate { (it.key as? String ?: "") to (it.value ?: "") }
            else -> mapOf("data" to data)
        }
        suspendCancellableCoroutine { cont ->
            bridge.addDocument(collection, document, mapData) { error ->
                if (error != null) Logger.e(tag = TAG, message = "add failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    actual suspend fun update(collection: String, document: String, data: Map<String, Any>) {
        suspendCancellableCoroutine { cont ->
            bridge.updateDocument(collection, document, data) { error ->
                if (error != null) Logger.e(tag = TAG, message = "update failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    actual suspend fun get(collection: String): Any? =
        suspendCancellableCoroutine { cont ->
            bridge.getCollection(collection) { result, error ->
                if (error != null) Logger.e(tag = TAG, message = "get failed: ${error.localizedDescription}")
                cont.resume(result)
            }
        }

    actual suspend fun exists(collection: String, document: String): Boolean =
        suspendCancellableCoroutine { cont ->
            bridge.documentExists(collection, document) { exists, error ->
                if (error != null) Logger.e(tag = TAG, message = "exists failed: ${error.localizedDescription}")
                cont.resume(exists)
            }
        }

    actual suspend fun delete(collection: String) {
        suspendCancellableCoroutine { cont ->
            bridge.deleteCollection(collection) { error ->
                if (error != null) Logger.e(tag = TAG, message = "delete failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    actual suspend fun setWithMerge(collection: String, document: String, data: Map<String, Any>) {
        suspendCancellableCoroutine { cont ->
            bridge.setWithMerge(collection, document, data) { error ->
                if (error != null) Logger.e(tag = TAG, message = "setWithMerge failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }

    actual suspend fun removeFields(collection: String, document: String, fields: List<String>) {
        suspendCancellableCoroutine { cont ->
            bridge.removeFields(collection, document, fields) { error ->
                if (error != null) Logger.e(tag = TAG, message = "removeFields failed: ${error.localizedDescription}")
                cont.resume(Unit)
            }
        }
    }
}
