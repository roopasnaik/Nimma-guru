package com.nimmaguru.app.activities

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.storage.FirebaseStorage
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ActivityProfileBinding
import com.nimmaguru.app.firebase.UserRepository
import com.nimmaguru.app.utils.AuthErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Profile view/edit backed by `users/{uid}` in Firestore and optional Storage avatar.
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    private val pickImage = registerForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            lifecycleScope.launch { uploadProfileImage(uri) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.fabChangePhoto.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        }

        binding.btnSave.setOnClickListener { saveProfile() }
        binding.btnLogout.setOnClickListener { logout() }

        loadProfile()
    }

    private fun loadProfile() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Snackbar.make(binding.root, R.string.sessions_sign_in_required, Snackbar.LENGTH_LONG).show()
            finish()
            return
        }

        lifecycleScope.launch {
            binding.loadingOverlay.visibility = View.VISIBLE
            try {
                val doc = UserRepository.getUserDocument(user.uid)
                val fullName = doc.getString("fullName")?.takeIf { it.isNotBlank() }
                    ?: user.displayName.orEmpty()
                val phone = doc.getString("phone").orEmpty()
                val role = doc.getString("role").orEmpty()
                val imageUrl = doc.getString("imageUrl") ?: user.photoUrl?.toString().orEmpty()

                binding.etName.setText(fullName)
                binding.etEmail.setText(user.email.orEmpty())
                binding.etPhone.setText(phone)
                binding.tvRole.text = role.ifBlank { getString(R.string.student) }

                if (imageUrl.isNotBlank()) {
                    Glide.with(this@ProfileActivity)
                        .load(imageUrl)
                        .circleCrop()
                        .placeholder(R.drawable.ic_profile)
                        .error(R.drawable.ic_profile)
                        .into(binding.ivAvatar)
                } else {
                    binding.ivAvatar.setImageResource(R.drawable.ic_profile)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Snackbar.make(
                    binding.root,
                    AuthErrorMapper.firestoreMessage(e.cause ?: e),
                    Snackbar.LENGTH_LONG
                ).show()
            } finally {
                binding.loadingOverlay.visibility = View.GONE
            }
        }
    }

    private fun saveProfile() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val name = binding.etName.text?.toString()?.trim().orEmpty()
        val phone = binding.etPhone.text?.toString()?.trim().orEmpty()

        if (name.isEmpty()) {
            binding.tilName.error = getString(R.string.profile_name_required)
            return
        }
        binding.tilName.error = null

        lifecycleScope.launch {
            binding.loadingOverlay.visibility = View.VISIBLE
            try {
                UserRepository.mergeUserProfile(
                    user.uid,
                    mapOf(
                        "fullName" to name,
                        "phone" to phone,
                        "email" to (user.email ?: "")
                    )
                )
                user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name).build()).await()
                Snackbar.make(binding.root, R.string.profile_saved, Snackbar.LENGTH_SHORT).show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Snackbar.make(
                    binding.root,
                    AuthErrorMapper.firestoreMessage(e.cause ?: e),
                    Snackbar.LENGTH_LONG
                ).show()
            } finally {
                binding.loadingOverlay.visibility = View.GONE
            }
        }
    }

    private suspend fun uploadProfileImage(localUri: Uri) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        binding.loadingOverlay.visibility = View.VISIBLE
        try {
            val ref = FirebaseStorage.getInstance().reference.child("users/${user.uid}/profile.jpg")
            ref.putFile(localUri).await()
            val download = ref.downloadUrl.await().toString()

            UserRepository.mergeUserProfile(user.uid, mapOf("imageUrl" to download))
            user.updateProfile(
                UserProfileChangeRequest.Builder()
                    .setPhotoUri(Uri.parse(download))
                    .build()
            ).await()

            Glide.with(this)
                .load(download)
                .circleCrop()
                .into(binding.ivAvatar)

            Snackbar.make(binding.root, R.string.profile_photo_updated, Snackbar.LENGTH_SHORT).show()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Snackbar.make(
                binding.root,
                AuthErrorMapper.firestoreMessage(e.cause ?: e),
                Snackbar.LENGTH_LONG
            ).show()
        } finally {
            binding.loadingOverlay.visibility = View.GONE
        }
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, ProfileActivity::class.java)
    }
}
