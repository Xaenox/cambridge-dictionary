import Foundation
import FirebaseFirestore
import ComposeApp

@objc public class SwiftFirebaseFirestoreBridge: NSObject, FirebaseFirestoreBridge {
    private let db = Firestore.firestore()

    // MARK: - addDocument

    public func addDocument(collection: String, document: String, data: [String: Any], completion: @escaping ((any Error)?) -> Void) {
        db.collection(collection).document(document).setData(data) { error in
            completion(error)
        }
    }

    public func addDocument(collection: String, document: String, data: [String: Any]) async throws {
        return try await withCheckedThrowingContinuation { continuation in
            addDocument(collection: collection, document: document, data: data) { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - updateDocument

    public func updateDocument(collection: String, document: String, data: [String: Any], completion: @escaping ((any Error)?) -> Void) {
        db.collection(collection).document(document).updateData(data) { error in
            completion(error)
        }
    }

    public func updateDocument(collection: String, document: String, data: [String: Any]) async throws {
        return try await withCheckedThrowingContinuation { continuation in
            updateDocument(collection: collection, document: document, data: data) { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - getCollection

    public func getCollection(collection: String, completion: @escaping (Any?, (any Error)?) -> Void) {
        db.collection(collection).getDocuments { snapshot, error in
            completion(snapshot, error)
        }
    }

    public func getCollection(collection: String) async throws -> Any {
        return try await withCheckedThrowingContinuation { continuation in
            getCollection(collection: collection) { result, error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else if let result = result {
                    continuation.resume(returning: result)
                } else {
                    continuation.resume(throwing: NSError(domain: "FirestoreError", code: -1))
                }
            }
        }
    }

    // MARK: - documentExists

    public func documentExists(collection: String, document: String, completion: @escaping (KotlinBoolean, (any Error)?) -> Void) {
        db.collection(collection).document(document).getDocument { snapshot, error in
            completion(KotlinBoolean(value: snapshot?.exists ?? false), error)
        }
    }

    public func documentExists(collection: String, document: String) async throws -> KotlinBoolean {
        return try await withCheckedThrowingContinuation { continuation in
            documentExists(collection: collection, document: document) { result, error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: result)
                }
            }
        }
    }

    // MARK: - deleteCollection

    public func deleteCollection(collection: String, completion: @escaping ((any Error)?) -> Void) {
        db.collection(collection).getDocuments { snapshot, error in
            guard let documents = snapshot?.documents else {
                completion(error)
                return
            }
            let batch = self.db.batch()
            for doc in documents {
                batch.deleteDocument(doc.reference)
            }
            batch.commit { batchError in
                completion(batchError)
            }
        }
    }

    public func deleteCollection(collection: String) async throws {
        return try await withCheckedThrowingContinuation { continuation in
            deleteCollection(collection: collection) { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - setWithMerge

    public func setWithMerge(collection: String, document: String, data: [String: Any], completion: @escaping ((any Error)?) -> Void) {
        db.collection(collection).document(document).setData(data, merge: true) { error in
            completion(error)
        }
    }

    public func setWithMerge(collection: String, document: String, data: [String: Any]) async throws {
        return try await withCheckedThrowingContinuation { continuation in
            setWithMerge(collection: collection, document: document, data: data) { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }

    // MARK: - removeFields

    public func removeFields(collection: String, document: String, fields: [String], completion: @escaping ((any Error)?) -> Void) {
        var updates: [String: Any] = [:]
        for field in fields {
            updates[field] = FieldValue.delete()
        }
        db.collection(collection).document(document).updateData(updates) { error in
            completion(error)
        }
    }

    public func removeFields(collection: String, document: String, fields: [String]) async throws {
        return try await withCheckedThrowingContinuation { continuation in
            removeFields(collection: collection, document: document, fields: fields) { error in
                if let error = error {
                    continuation.resume(throwing: error)
                } else {
                    continuation.resume(returning: ())
                }
            }
        }
    }
}
