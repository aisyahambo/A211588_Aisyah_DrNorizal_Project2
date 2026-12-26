package com.example.a211588_aisyah_drnorizal_project2

/*
 * CLOUD DATA (Project 2 - Firebase Firestore)
 * Firestore collection: "community_savings"
 * Each document = one shared bill, visible to ALL users of the app.
 *
 * Example document in Firestore:
 *   name: "Aisyah", period: "November 2026", usageKwh: 412,
 *   usageLevel: "Moderate", totalRm: 183.05, timestamp: 1765862400000
 */

/**
 * ONE post on the Community Board.
 * Every field has a default value because Firestore needs an empty constructor
 * to turn a document back into this class (toObject).
 */
data class CommunityPost(
    val id: String = "",          // Firestore document id (not saved as a field)
    val name: String = "",
    val period: String = "",
    val usageKwh: Int = 0,
    val usageLevel: String = "",
    val totalRm: Double = 0.0,
    val timestamp: Long = 0L      // when it was shared (milliseconds)
)

/** What the Community Board screen needs to show. */
data class CommunityUiState(
    val posts: List<CommunityPost> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val averageKwh: Int
        get() = if (posts.isEmpty()) 0 else posts.sumOf { it.usageKwh } / posts.size
}
