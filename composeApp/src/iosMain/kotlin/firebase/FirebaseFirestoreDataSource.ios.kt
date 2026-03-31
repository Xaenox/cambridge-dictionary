package firebase

import cocoapods.FirebaseFirestore.FIRFieldValue
import cocoapods.FirebaseFirestore.FIRFirestore
import cocoapods.FirebaseFirestore.FIRQueryDocumentSnapshot
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import utils.Logger
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual class FirebaseFirestoreDataSource {

    private companion object {
        const val TAG = "FirebaseFirestoreDataSource.iOS"
    }

    private val firestore = FIRFirestore.firestore()

    actual suspend fun add(collection: String, document: String, data: Any) {
        suspendCancellableCoroutine { continuation ->
            val dataMap: Map<Any?, *> = when (data) {
                is Map<*, *> -> data
                else -> mapOf("data" to data)
            }
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .setData(dataMap) { error: NSError? ->
                    if (error != null) {
                        Logger.e(
                            "Failed to add document '$document' to '$collection': ${error.localizedDescription}",
                            tag = TAG
                        )
                        continuation.resumeWithException(
                            Exception("Firestore add failed: ${error.localizedDescription}")
                        )
                    } else {
                        Logger.d("Document '$document' added to '$collection'", tag = TAG)
                        continuation.resume(Unit)
                    }
                }
        }
    }

    actual suspend fun update(
        collection: String,
        document: String,
        data: Map<String, Any>
    ) {
        suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .updateData(data) { error: NSError? ->
                    if (error != null) {
                        Logger.e(
                            "Failed to update document '$document' in '$collection': ${error.localizedDescription}",
                            tag = TAG
                        )
                        continuation.resumeWithException(
                            Exception("Firestore update failed: ${error.localizedDescription}")
                        )
                    } else {
                        Logger.d("Document '$document' updated in '$collection'", tag = TAG)
                        continuation.resume(Unit)
                    }
                }
        }
    }

    actual suspend fun get(collection: String): Any? {
        return suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .getDocumentsWithCompletion { snapshot, error: NSError? ->
                    if (error != null) {
                        Logger.e(
                            "Failed to get collection '$collection': ${error.localizedDescription}",
                            tag = TAG
                        )
                        continuation.resume(null)
                    } else {
                        Logger.d(
                            "Got ${snapshot?.documents?.size ?: 0} documents from '$collection'",
                            tag = TAG
                        )
                        continuation.resume(snapshot)
                    }
                }
        }
    }

    actual suspend fun exists(collection: String, document: String): Boolean {
        return suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .getDocumentWithCompletion { snapshot, error: NSError? ->
                    if (error != null) {
                        Logger.e(
                            "Failed to check existence of '$document' in '$collection': ${error.localizedDescription}",
                            tag = TAG
                        )
                        continuation.resume(false)
                    } else {
                        val exists = snapshot?.exists() ?: false
                        Logger.d(
                            "Document '$document' in '$collection' exists: $exists",
                            tag = TAG
                        )
                        continuation.resume(exists)
                    }
                }
        }
    }

    actual suspend fun delete(collection: String) {
        suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .getDocumentsWithCompletion { snapshot, error: NSError? ->
                    if (error != null) {
                        Logger.e(
                            "Failed to get documents for deletion in '$collection': ${error.localizedDescription}",
                            tag = TAG
                        )
                        continuation.resume(Unit)
                        return@getDocumentsWithCompletion
                    }

                    val documents = snapshot?.documents
                    if (documents.isNullOrEmpty()) {
                        Logger.d("No documents to delete in '$collection'", tag = TAG)
                        continuation.resume(Unit)
                        return@getDocumentsWithCompletion
                    }

                    var remaining = documents.size
                    var hasResumed = false

                    for (doc in documents) {
                        val docSnapshot = doc as FIRQueryDocumentSnapshot
                        docSnapshot.reference.deleteDocumentWithCompletion { deleteError: NSError? ->
                            if (deleteError != null) {
                                Logger.e(
                                    "Failed to delete document in '$collection': ${deleteError.localizedDescription}",
                                    tag = TAG
                                )
                            }
                            remaining--
                            if (remaining == 0 && !hasResumed) {
                                hasResumed = true
                                Logger.d(
                                    "Deleted ${documents.size} documents from '$collection'",
                                    tag = TAG
                                )
                                continuation.resume(Unit)
                            }
                        }
                    }
                }
        }
    }

    actual suspend fun setWithMerge(collection: String, document: String, data: Map<String, Any>) {
        suspendCancellableCoroutine { continuation ->
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .setData(data, merge = true) { error: NSError? ->
                    if (error != null) {
                        Logger.e(
                            "Failed to setWithMerge '$document' in '$collection': ${error.localizedDescription}",
                            tag = TAG
                        )
                        continuation.resumeWithException(
                            Exception("Firestore setWithMerge failed: ${error.localizedDescription}")
                        )
                    } else {
                        Logger.d(
                            "Document '$document' set with merge in '$collection'",
                            tag = TAG
                        )
                        continuation.resume(Unit)
                    }
                }
        }
    }

    actual suspend fun removeFields(collection: String, document: String, fields: List<String>) {
        suspendCancellableCoroutine { continuation ->
            val updates = fields.associateWith { FIRFieldValue.fieldValueForDelete() }
            firestore.collectionWithPath(collection)
                .documentWithPath(document)
                .updateData(updates) { error: NSError? ->
                    if (error != null) {
                        Logger.e(
                            "Failed to remove fields from '$document' in '$collection': ${error.localizedDescription}",
                            tag = TAG
                        )
                        continuation.resumeWithException(
                            Exception("Firestore removeFields failed: ${error.localizedDescription}")
                        )
                    } else {
                        Logger.d(
                            "Removed ${fields.size} fields from '$document' in '$collection'",
                            tag = TAG
                        )
                        continuation.resume(Unit)
                    }
                }
        }
    }
}
