package firebase

expect class FirebaseFirestoreDataSource {
    suspend fun add(collection: String, document: String, data: Any)
    suspend fun update(collection: String, document: String, data: Map<String, Any>)
    suspend fun get(collection: String): Any?
    suspend fun exists(collection: String, document: String): Boolean
    suspend fun delete(collection: String)

    /**
     * Set document data with merge option - adds/updates fields without overwriting entire document.
     * Safe to use for partial updates even if document doesn't exist.
     */
    suspend fun setWithMerge(collection: String, document: String, data: Map<String, Any>)

    /**
     * Remove specific fields from a document.
     */
    suspend fun removeFields(collection: String, document: String, fields: List<String>)
}
