package com.nimmaguru.app.utils

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

/**
 * Maps Firebase exceptions to short, user-facing messages.
 */
object AuthErrorMapper {

    fun authMessage(e: Throwable?): String {
        if (e == null) return "Something went wrong. Please try again."
        return when (e) {
            is FirebaseAuthWeakPasswordException ->
                "Password is too weak. Use at least 6 characters."

            is FirebaseAuthInvalidCredentialsException ->
                "Incorrect email or password."

            is FirebaseAuthInvalidUserException ->
                "No account found for this email."

            is FirebaseAuthUserCollisionException ->
                "An account already exists with this email."

            is FirebaseAuthException -> mapAuthCode(e.errorCode)

            is FirebaseNetworkException ->
                "Network error. Check your connection and try again."

            else -> e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Something went wrong. Please try again."
        }
    }

    fun firestoreMessage(e: Throwable?): String {
        if (e == null) return "Could not save your profile. Try again later."
        return when (e) {
            is FirebaseFirestoreException -> when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Permission denied. Check Firestore security rules."

                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Service unavailable. Try again in a moment."

                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                    "Request timed out. Try again."

                else -> e.message ?: "Could not reach the database."
            }

            is FirebaseNetworkException ->
                "Network error. Check your connection and try again."

            else -> e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Could not save your profile."
        }
    }

    private fun mapAuthCode(code: String?): String {
        return when (code) {
            "ERROR_INVALID_EMAIL" -> "That email address looks invalid."
            "ERROR_WRONG_PASSWORD" -> "Incorrect password."
            "ERROR_USER_NOT_FOUND" -> "No account found for this email."
            "ERROR_USER_DISABLED" -> "This account has been disabled."
            "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Try again later."
            "ERROR_OPERATION_NOT_ALLOWED" -> "This sign-in method is not enabled in Firebase."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "That email is already registered."
            "ERROR_WEAK_PASSWORD" -> "Password is too weak."
            else -> "Sign-in failed (${code ?: "unknown"})."
        }
    }
}
