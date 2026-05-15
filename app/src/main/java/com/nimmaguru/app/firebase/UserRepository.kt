package com.nimmaguru.app.firebase

import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/**
 * Firestore helpers for the `users/{uid}` profile document.
 * Uses [kotlinx.coroutines.tasks.await] so callers never block the UI thread.
 */
object UserRepository {

    private const val COLLECTION_USERS = "users"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /**
     * Full registration profile (merge). Call once after account creation.
     * Single round-trip; [SetOptions.merge] avoids accidental full-document replacement.
     */
    suspend fun saveUserProfile(
        uid: String,
        fullName: String,
        email: String,
        phone: String,
        role: String
    ) {
        val data = hashMapOf<String, Any>(
            "fullName" to fullName,
            "email" to email,
            "phone" to phone,
            "role" to role,
            "updatedAt" to FieldValue.serverTimestamp(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection(COLLECTION_USERS).document(uid)
            .set(data, SetOptions.merge())
            .await()
    }

    /**
     * Lightweight login sync: **one** Firestore write (no read round-trip).
     * Merges email / display name and bumps [updatedAt] only.
     * [createdAt] is set during registration, not overwritten here.
     */
    suspend fun syncUserOnLogin(user: FirebaseUser) {
        val payload = hashMapOf<String, Any>(
            "email" to (user.email ?: ""),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        user.displayName?.takeIf { it.isNotBlank() }?.let { payload["fullName"] = it }

        db.collection(COLLECTION_USERS).document(user.uid)
            .set(payload, SetOptions.merge())
            .await()
    }

    suspend fun getUserDocument(uid: String): DocumentSnapshot =
        db.collection(COLLECTION_USERS).document(uid).get().await()

    /**
     * Merge partial profile fields (e.g. from [ProfileActivity]).
     */
    suspend fun mergeUserProfile(uid: String, fields: Map<String, Any?>) {
        val data = HashMap<String, Any>()
        for ((k, v) in fields) {
            if (v != null) data[k] = v
        }
        data["updatedAt"] = FieldValue.serverTimestamp()
        db.collection(COLLECTION_USERS).document(uid)
            .set(data, SetOptions.merge())
            .await()
    }
}
