package firebase

actual class FirebaseFirestoreDataSource {
    actual suspend fun get(collection: String): Any? {
        TODO("Not yet implemented")
    }

    actual suspend fun delete(collection: String) {
    }

    actual suspend fun add(collection: String, document: String, data: Any) {
    }

    actual suspend fun update(
        collection: String,
        document: String,
        data: Map<String, Any>
    ) {
    }

    actual suspend fun exists(collection: String, document: String): Boolean {
        TODO("Not yet implemented")
    }

    actual suspend fun setWithMerge(collection: String, document: String, data: Map<String, Any>) {
        // TODO: Implement with Firebase iOS SDK
    }

    actual suspend fun removeFields(collection: String, document: String, fields: List<String>) {
        // TODO: Implement with Firebase iOS SDK
    }
}
