package firebase

expect class FirebaseFirestoreDataSource {
    suspend fun add(collection: String, data: Any)
    suspend fun update(collection: String, id: String, data: Any)
    suspend fun get(collection: String): Any?
    suspend fun delete(collection: String)
}