package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.nimmaguru.app.databinding.ActivityRegisterBinding
import com.nimmaguru.app.firebase.UserRepository
import com.nimmaguru.app.utils.AuthErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Registration: Firebase Auth + Firestore profile.
 * Profile update and Firestore write run **in parallel** after account creation for lower wall-clock time.
 * Uses [lifecycleScope] + [Task.await] — never blocks the UI thread.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvBackToLogin.setOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { attemptRegister() }
    }

    private fun attemptRegister() {
        clearFieldErrors()

        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val phone = binding.etPhone.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirm = binding.etConfirmPassword.text?.toString().orEmpty()

        val role = when (binding.rgRole.checkedRadioButtonId) {
            binding.rbGuru.id -> ROLE_GURU
            else -> ROLE_STUDENT
        }

        if (!validate(fullName, email, phone, password, confirm)) return

        lifecycleScope.launch {
            setLoading(true)
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                val user = auth.currentUser
                if (user == null) {
                    showMessage("Account created but session is missing. Try signing in.")
                    return@launch
                }

                val profile = UserProfileChangeRequest.Builder()
                    .setDisplayName(fullName)
                    .build()

                coroutineScope {
                    val profileDeferred = async { user.updateProfile(profile).await() }
                    val firestoreDeferred = async {
                        UserRepository.saveUserProfile(
                            uid = user.uid,
                            fullName = fullName,
                            email = email,
                            phone = phone,
                            role = role
                        )
                    }
                    profileDeferred.await()
                    firestoreDeferred.await()
                }

                Snackbar.make(binding.root, "Account created successfully.", Snackbar.LENGTH_SHORT).show()
                goToMain()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val root = e.cause ?: e
                val message = when (root) {
                    is com.google.firebase.firestore.FirebaseFirestoreException ->
                        AuthErrorMapper.firestoreMessage(root)

                    else -> AuthErrorMapper.authMessage(root)
                }
                showMessage(message)
            } finally {
                setLoading(false)
            }
        }
    }

    private fun validate(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirm: String
    ): Boolean {
        var ok = true

        if (fullName.length < 2) {
            binding.tilFullName.error = "Enter your full name"
            ok = false
        }

        if (email.isEmpty()) {
            binding.tilEmail.error = "Enter your email"
            ok = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Enter a valid email address"
            ok = false
        }

        val digitsOnly = phone.filter { it.isDigit() }
        if (phone.isEmpty()) {
            binding.tilPhone.error = "Enter your phone number"
            ok = false
        } else if (digitsOnly.length < 10) {
            binding.tilPhone.error = "Enter a valid phone number (at least 10 digits)"
            ok = false
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = "Choose a password"
            ok = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            ok = false
        }

        if (confirm.isEmpty()) {
            binding.tilConfirmPassword.error = "Confirm your password"
            ok = false
        } else if (confirm != password) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            ok = false
        }

        return ok
    }

    private fun clearFieldErrors() {
        binding.tilFullName.error = null
        binding.tilEmail.error = null
        binding.tilPhone.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null
    }

    private fun setLoading(loading: Boolean) {
        binding.loadingOverlay.visibility = if (loading) View.VISIBLE else View.GONE
        binding.loadingIndicators.visibility = if (loading) View.VISIBLE else View.GONE
        binding.progressLoading.isIndeterminate = loading
        binding.progressBarIndeterminate.isIndeterminate = loading
        binding.btnRegister.isEnabled = !loading
        binding.tvBackToLogin.isEnabled = !loading
        binding.etFullName.isEnabled = !loading
        binding.etEmail.isEnabled = !loading
        binding.etPhone.isEnabled = !loading
        binding.etPassword.isEnabled = !loading
        binding.etConfirmPassword.isEnabled = !loading
        binding.rgRole.isEnabled = !loading
        binding.rbGuru.isEnabled = !loading
        binding.rbStudent.isEnabled = !loading
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        })
        finish()
    }

    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    companion object {
        private const val ROLE_GURU = "GURU"
        private const val ROLE_STUDENT = "STUDENT"
    }
}
