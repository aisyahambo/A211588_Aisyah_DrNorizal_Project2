package com.example.a211588_aisyah_drnorizal_project2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query


class CommunityRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    // The "table" in the cloud. Firestore creates it automatically on the first add.
    private val collection = db.collection("community_savings")

    fun listenToPosts(
        onChange: (List<CommunityPost>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {
        return collection
            .orderBy("timestamp", Query.Direction.DESCENDING)   // newest first
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.message ?: "Could not load community posts.")
                    return@addSnapshotListener
                }
                // Turn every document into a CommunityPost and keep its document id
                val posts = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(CommunityPost::class.java)?.copy(id = document.id)
                } ?: emptyList()
                onChange(posts)
            }
    }

    /** CREATE: add a new document to the collection. onResult(true) = saved in the cloud. */
    fun addPost(post: CommunityPost, onResult: (Boolean) -> Unit) {
        val data = hashMapOf(
            "name" to post.name,
            "period" to post.period,
            "usageKwh" to post.usageKwh,
            "usageLevel" to post.usageLevel,
            "totalRm" to post.totalRm,
            "timestamp" to post.timestamp
        )
        collection.add(data)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
