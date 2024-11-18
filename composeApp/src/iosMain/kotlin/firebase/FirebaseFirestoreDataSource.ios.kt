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

}
