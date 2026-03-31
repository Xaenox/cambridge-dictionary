import Foundation
import FirebaseFirestore
import ComposeApp

@objc public class SwiftFirebaseFirestoreBridge: NSObject, FirebaseFirestoreBridge {
    private let db = Firestore.firestore()

    public func addDocument(collection: String, document: String, data: [String: Any], completion: @escaping (NSError?) -> Void) {
        db.collection(collection).document(document).setData(data) { error in
            completion(error as NSError?)
        }
    }

    public func updateDocument(collection: String, document: String, data: [String: Any], completion: @escaping (NSError?) -> Void) {
        db.collection(collection).document(document).updateData(data) { error in
            completion(error as NSError?)
        }
    }

    public func getCollection(collection: String, completion: @escaping (Any?, NSError?) -> Void) {
        db.collection(collection).getDocuments { snapshot, error in
            completion(snapshot, error as NSError?)
        }
    }

    public func documentExists(collection: String, document: String, completion: @escaping (Bool, NSError?) -> Void) {
        db.collection(collection).document(document).getDocument { snapshot, error in
            completion(snapshot?.exists ?? false, error as NSError?)
        }
    }

    public func deleteCollection(collection: String, completion: @escaping (NSError?) -> Void) {
        db.collection(collection).getDocuments { snapshot, error in
            guard let documents = snapshot?.documents else {
                completion(error as NSError?)
                return
            }
            let batch = self.db.batch()
            for doc in documents {
                batch.deleteDocument(doc.reference)
            }
            batch.commit { batchError in
                completion(batchError as NSError?)
            }
        }
    }

    public func setWithMerge(collection: String, document: String, data: [String: Any], completion: @escaping (NSError?) -> Void) {
        db.collection(collection).document(document).setData(data, merge: true) { error in
            completion(error as NSError?)
        }
    }

    public func removeFields(collection: String, document: String, fields: [String], completion: @escaping (NSError?) -> Void) {
        var updates: [String: Any] = [:]
        for field in fields {
            updates[field] = FieldValue.delete()
        }
        db.collection(collection).document(document).updateData(updates) { error in
            completion(error as NSError?)
        }
    }
}
