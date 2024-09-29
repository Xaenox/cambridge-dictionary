package firebase

actual class FirebaseFirestoreDataSource {
    actual suspend fun add(collection: String, data: Any) {
    }

    actual suspend fun update(collection: String, id: String, data: Any) {
    }

    actual suspend fun get(collection: String): Any? {
        TODO("Not yet implemented")
    }

    actual suspend fun delete(collection: String) {
    }
}