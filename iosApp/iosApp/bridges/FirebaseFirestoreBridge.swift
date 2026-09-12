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

    // MARK: - updateDocument

    public func updateDocument(collection: String, document: String, data: [String: Any], completion: @escaping ((any Error)?) -> Void) {
        db.collection(collection).document(document).updateData(data) { error in
            completion(error)
        }
    }

    // MARK: - getCollection

    public func getCollection(collection: String, completion: @escaping (Any?, (any Error)?) -> Void) {
        db.collection(collection).getDocuments { snapshot, error in
            completion(snapshot, error)
        }
    }

    // MARK: - documentExists

    public func documentExists(collection: String, document: String, completion: @escaping (KotlinBoolean, (any Error)?) -> Void) {
        db.collection(collection).document(document).getDocument { snapshot, error in
            completion(KotlinBoolean(value: snapshot?.exists ?? false), error)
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

    // MARK: - setWithMerge

    public func setWithMerge(collection: String, document: String, data: [String: Any], completion: @escaping ((any Error)?) -> Void) {
        db.collection(collection).document(document).setData(data, merge: true) { error in
            completion(error)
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

}
