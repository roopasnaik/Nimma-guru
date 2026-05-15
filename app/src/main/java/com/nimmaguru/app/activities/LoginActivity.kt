package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ActivityLoginBinding
import com.nimmaguru.app.firebase.UserRepository
import com.nimmaguru.app.utils.AuthErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Login: email/password + Google via Firebase Auth.
 * Uses [lifecycleScope] + [Task.await] so the UI thread stays responsive (no blocking waits).
 * Firestore sync is a single merge write ([UserRepository.syncUserOnLogin]) for lower latency.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private var googleSignInClient: GoogleSignInClient? = null

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        lifecycleScope.launch {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken
                if (idToken.isNullOrBlank()) {
                    showMessage("Could not get Google sign-in token. Check your Web Client ID in Firebase.")
                    return@launch
                }
                setLoading(true)
                try {
                    val credential = GoogleAuthProvider.getCredential(idToken, null)
                    auth.signInWithCredential(credential).await()
                    val user = auth.currentUser
                    if (user == null) {
                        showMessage("Signed in, but user details are missing. Try again.")
                        return@launch
                    }
                    UserRepository.syncUserOnLogin(user)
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
            } catch (e: ApiException) {
                showMessage("Google Sign-In failed: ${e.message ?: "unknown error"}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { attemptEmailLogin() }
        binding.btnGoogle.setOnClickListener { launchGoogleSignIn() }
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun isGoogleConfigured(): Boolean {
        val id = getString(R.string.default_web_client_id)
        return id.isNotBlank() && id != "REPLACE_WITH_WEB_CLIENT_ID"
    }

    private fun getOrCreateGoogleClient(): GoogleSignInClient? {
        if (!isGoogleConfigured()) return null
        googleSignInClient?.let { return it }
        val webClientId = getString(R.string.default_web_client_id)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        val client = GoogleSignIn.getClient(this, gso)
        googleSignInClient = client
        return client
    }

    private fun attemptEmailLogin() {
        binding.tilEmail.error = null
        binding.tilPassword.error = null

        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        var valid = true
        if (email.isEmpty()) {
            binding.tilEmail.error = "Enter your email"
            valid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Enter a valid email address"
            valid = false
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = "Enter your password"
            valid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            valid = false
        }
        if (!valid) return

        lifecycleScope.launch {
            setLoading(true)
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                val user = auth.currentUser
                if (user == null) {
                    showMessage("Signed in, but user details are missing. Try again.")
                    return@launch
                }
                UserRepository.syncUserOnLogin(user)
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

    private fun launchGoogleSignIn() {
        val client = getOrCreateGoogleClient()
        if (client == null) {
            Snackbar.make(
                binding.root,
                "Add your Firebase Web Client ID to strings.xml (default_web_client_id) to use Google Sign-In.",
                Snackbar.LENGTH_LONG
            ).show()
            return
        }
        googleSignInLauncher.launch(client.signInIntent)
    }

    private fun setLoading(loading: Boolean) {
        binding.loadingOverlay.visibility = if (loading) View.VISIBLE else View.GONE
        binding.loadingIndicators.visibility = if (loading) View.VISIBLE else View.GONE
        binding.progressLoading.isIndeterminate = loading
        binding.progressBarIndeterminate.isIndeterminate = loading
        binding.btnLogin.isEnabled = !loading
        binding.btnGoogle.isEnabled = !loading
        binding.tvRegister.isEnabled = !loading
        binding.etEmail.isEnabled = !loading
        binding.etPassword.isEnabled = !loading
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
}
