package com.nimmaguru.app.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.nimmaguru.app.R
import com.nimmaguru.app.adapters.SessionAdapter
import com.nimmaguru.app.databinding.ActivitySessionBinding
import com.nimmaguru.app.firebase.BookingsRepository
import com.nimmaguru.app.models.Session
import com.nimmaguru.app.utils.AuthErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Lists the signed-in learner's bookings from Firestore with refresh and cancel.
 */
class SessionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySessionBinding
    private lateinit var adapter: SessionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySessionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        adapter = SessionAdapter(showCancel = true) { session -> confirmCancel(session) }
        binding.rvSessions.layoutManager = LinearLayoutManager(this)
        binding.rvSessions.adapter = adapter
        binding.rvSessions.setHasFixedSize(true)
        (binding.rvSessions.itemAnimator as? DefaultItemAnimator)?.supportsChangeAnimations = false

        binding.swipeRefresh.setColorSchemeResources(R.color.ng_primary, R.color.ng_secondary, R.color.ng_tertiary)
        binding.swipeRefresh.setOnRefreshListener { loadSessions(showFullLoading = false) }

        loadSessions(showFullLoading = true)
    }

    private fun loadSessions(showFullLoading: Boolean) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            Snackbar.make(binding.root, R.string.sessions_sign_in_required, Snackbar.LENGTH_LONG).show()
            finish()
            return
        }

        lifecycleScope.launch {
            if (showFullLoading) {
                binding.loadingOverlay.visibility = View.VISIBLE
            }
            try {
                val list = BookingsRepository.fetchBookingsForStudent(uid)
                val sorted = Session.sortUpcomingFirst(list)
                adapter.submitList(sorted) {
                    binding.emptyState.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE
                    binding.rvSessions.visibility = if (sorted.isEmpty()) View.GONE else View.VISIBLE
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
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun confirmCancel(session: Session) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.session_cancel_dialog_title)
            .setMessage(R.string.session_cancel_dialog_message)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.session_cancel) { _, _ -> performCancel(session) }
            .show()
    }

    private fun performCancel(session: Session) {
        lifecycleScope.launch {
            binding.loadingOverlay.visibility = View.VISIBLE
            try {
                BookingsRepository.cancelBooking(session.documentId)
                Snackbar.make(binding.root, R.string.session_cancelled_ok, Snackbar.LENGTH_SHORT).show()
                loadSessions(showFullLoading = false)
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

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, SessionActivity::class.java)
    }
}
