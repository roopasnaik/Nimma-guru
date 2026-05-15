package com.nimmaguru.app.models

import com.google.firebase.firestore.DocumentSnapshot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * A mentoring session booking stored in Firestore `bookings`.
 */
data class Session(
    val documentId: String,
    val bookingId: String,
    val guruName: String,
    val subject: String,
    val dateIso: String,
    val time: String,
    val notes: String,
    val status: String
) {
    /** Millis at session start; used for sorting. Invalid dates sort last among active rows. */
    val startTimeMillis: Long
        get() = parseStartMillis(dateIso, time)

    val isCancelled: Boolean
        get() = status.equals("CANCELLED", ignoreCase = true)

    companion object {
        private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        fun fromDocument(doc: DocumentSnapshot): Session? {
            val dateIso = doc.getString("date") ?: return null
            val time = doc.getString("time") ?: return null
            val bookingId = doc.getString("bookingId") ?: doc.id
            return Session(
                documentId = doc.id,
                bookingId = bookingId,
                guruName = doc.getString("guruName") ?: "Mentor",
                subject = doc.getString("subject") ?: "",
                dateIso = dateIso,
                time = time,
                notes = doc.getString("notes").orEmpty(),
                status = doc.getString("status") ?: "BOOKED"
            )
        }

        fun parseStartMillis(dateIso: String, time: String): Long {
            return try {
                val day = dateFormat.parse(dateIso) ?: return Long.MAX_VALUE
                val cal = Calendar.getInstance().apply {
                    this.time = day
                    val parts = time.trim().split(":")
                    set(Calendar.HOUR_OF_DAY, parts.getOrNull(0)?.toIntOrNull() ?: 0)
                    set(Calendar.MINUTE, parts.getOrNull(1)?.toIntOrNull() ?: 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                cal.timeInMillis
            } catch (_: Exception) {
                Long.MAX_VALUE
            }
        }

        /** Upcoming / active first (soonest), cancelled sessions last. */
        fun sortUpcomingFirst(sessions: List<Session>): List<Session> {
            return sessions.sortedWith(
                compareBy<Session> { it.isCancelled }
                    .thenBy { it.startTimeMillis }
            )
        }
    }
}
