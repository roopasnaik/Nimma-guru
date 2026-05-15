package com.nimmaguru.app.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.nimmaguru.app.R
import com.nimmaguru.app.adapters.SessionAdapter
import com.nimmaguru.app.databinding.ActivityCalendarBinding
import com.nimmaguru.app.firebase.BookingsRepository
import com.nimmaguru.app.models.Session
import com.nimmaguru.app.utils.AuthErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

/**
 * Month calendar with chips for booked dates and a list of sessions for the selected day.
 */
class CalendarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalendarBinding
    private var allSessions: List<Session> = emptyList()
    private var byDate: Map<String, List<Session>> = emptyMap()
    private lateinit var adapter: SessionAdapter
    private lateinit var selectedDateKey: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalendarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val cal = Calendar.getInstance()
        selectedDateKey = formatKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))

        adapter = SessionAdapter(showCancel = false) { }
        binding.rvDaySessions.layoutManager = LinearLayoutManager(this)
        binding.rvDaySessions.adapter = adapter
        binding.rvDaySessions.setHasFixedSize(true)
        (binding.rvDaySessions.itemAnimator as? DefaultItemAnimator)?.apply {
            supportsChangeAnimations = false
            addDuration = 220
            removeDuration = 180
        }

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDateKey = formatKey(year, month, dayOfMonth)
            refreshDayList(animate = true)
        }

        loadBookings()
    }

    private fun formatKey(year: Int, month: Int, dayOfMonth: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)

    private fun loadBookings() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            Snackbar.make(binding.root, R.string.sessions_sign_in_required, Snackbar.LENGTH_LONG).show()
            finish()
            return
        }

        lifecycleScope.launch {
            binding.loadingOverlay.visibility = View.VISIBLE
            try {
                allSessions = BookingsRepository.fetchBookingsForStudent(uid)
                byDate = allSessions.groupBy { it.dateIso }
                populateDateChips()
                updateUpcomingSummary()
                binding.calendarView.date = Calendar.getInstance().timeInMillis
                // Ensure list is bound even if the system does not fire the date listener.
                refreshDayList(animate = false)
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

    private fun updateUpcomingSummary() {
        val now = System.currentTimeMillis()
        val upcoming = allSessions.count { !it.isCancelled && it.startTimeMillis >= now }
        binding.tvUpcomingSummary.text = getString(R.string.calendar_upcoming_line, upcoming)
    }

    private fun populateDateChips() {
        binding.chipGroupBookedDates.removeAllViews()
        val bookedDates = byDate.keys.filter { key ->
            byDate[key].orEmpty().any { !it.isCancelled }
        }.sorted()

        for (d in bookedDates) {
            val chip = Chip(this)
            chip.text = d
            chip.isCheckable = true
            chip.setOnClickListener {
                selectedDateKey = d
                val parts = d.split("-").mapNotNull { it.toIntOrNull() }
                if (parts.size == 3) {
                    val c = Calendar.getInstance().apply {
                        set(parts[0], parts[1] - 1, parts[2], 12, 0, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    binding.calendarView.date = c.timeInMillis
                }
                refreshDayList(animate = true)
            }
            binding.chipGroupBookedDates.addView(chip)
        }
    }

    private fun refreshDayList(animate: Boolean) {
        val list = byDate[selectedDateKey].orEmpty()
            .sortedBy { it.startTimeMillis }
        if (!animate) {
            binding.rvDaySessions.itemAnimator = null
        }
        adapter.submitList(list) {
            if (!animate) {
                binding.rvDaySessions.itemAnimator = DefaultItemAnimator().apply {
                    supportsChangeAnimations = false
                    addDuration = 220
                }
            }
        }
        binding.tvSelectedDateLabel.text = getString(R.string.calendar_sessions_on, selectedDateKey)
        val empty = list.isEmpty()
        binding.tvDayEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        binding.rvDaySessions.visibility = if (empty) View.GONE else View.VISIBLE
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, CalendarActivity::class.java)
    }
}
