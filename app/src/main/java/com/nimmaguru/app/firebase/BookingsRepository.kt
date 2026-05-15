package com.nimmaguru.app.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.nimmaguru.app.models.Session
import kotlinx.coroutines.tasks.await

/**
 * Reads and updates the learner's rows in `bookings`.
 */
object BookingsRepository {

    private const val COLLECTION_BOOKINGS = "bookings"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    suspend fun fetchBookingsForStudent(studentUid: String): List<Session> {
        val snap = db.collection(COLLECTION_BOOKINGS)
            .whereEqualTo("studentUid", studentUid)
            .get()
            .await()
        return snap.documents.mapNotNull { Session.fromDocument(it) }
    }

    suspend fun cancelBooking(documentId: String) {
        db.collection(COLLECTION_BOOKINGS).document(documentId)
            .update("status", "CANCELLED")
            .await()
    }
}
