package firebase

expect class FirebaseFirestoreDataSource {
    suspend fun add(collection: String, document: String, data: Any)
    suspend fun update(collection: String, document: String, data: Map<String, Any>)
    suspend fun get(collection: String): Any?
    suspend fun delete(collection: String)
    suspend fun updateUserFcmToken(userId: String, token: String)
}
