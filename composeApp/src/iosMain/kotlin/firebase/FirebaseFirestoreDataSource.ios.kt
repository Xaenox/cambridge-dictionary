package firebase

import utils.Logger

actual class FirebaseFirestoreDataSource {

    private companion object {
        const val TAG = "FirebaseFirestoreDataSource"
    }

    actual suspend fun get(collection: String): Any? {
        Logger.w("get() not yet implemented for iOS, returning null", tag = TAG)
        return null
    }

    actual suspend fun delete(collection: String) {
        Logger.w("delete() not yet implemented for iOS", tag = TAG)
    }

    actual suspend fun add(collection: String, document: String, data: Any) {
        Logger.w("add() not yet implemented for iOS", tag = TAG)
    }

    actual suspend fun update(
        collection: String,
        document: String,
        data: Map<String, Any>
    ) {
        Logger.w("update() not yet implemented for iOS", tag = TAG)
    }

    actual suspend fun exists(collection: String, document: String): Boolean {
        Logger.w("exists() not yet implemented for iOS, returning false", tag = TAG)
        return false
    }

    actual suspend fun setWithMerge(collection: String, document: String, data: Map<String, Any>) {
        Logger.w("setWithMerge() not yet implemented for iOS", tag = TAG)
    }

    actual suspend fun removeFields(collection: String, document: String, fields: List<String>) {
        Logger.w("removeFields() not yet implemented for iOS", tag = TAG)
    }
}
