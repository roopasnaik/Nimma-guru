package com.nimmaguru.app.activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ActivityBookingBinding
import com.nimmaguru.app.models.Guru
import com.nimmaguru.app.utils.AuthErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Book a mentoring session with a guru; persists to Firestore `bookings` collection.
 */
class BookingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingBinding
    private lateinit var guru: Guru

    private val dateDisplayFormat = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
    private val dateIsoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    /** User-selected calendar day (time cleared). */
    private var sessionDate: Calendar? = null
    private var sessionHour: Int? = null
    private var sessionMinute: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val g = IntentCompat.getParcelableExtra(intent, EXTRA_GURU, Guru::class.java)

        if (g == null) {
            finish()
            return
        }

        guru = g

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.tvGuruName.text = guru.name

        val subjects = resources.getStringArray(R.array.booking_subjects)

        binding.actSubject.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, subjects)
        )

        binding.actSubject.threshold = 0

        binding.actSubject.setOnClickListener {
            binding.actSubject.showDropDown()
        }

        binding.etDate.setOnClickListener { showDatePicker() }
        binding.etTime.setOnClickListener { showTimePicker() }

        binding.btnConfirmBooking.setOnClickListener {
            confirmBooking()
        }
    }
    private fun showDatePicker() {
        val now = sessionDate ?: Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                sessionDate = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                binding.etDate.setText(dateDisplayFormat.format(sessionDate!!.time))
                binding.tilDate.error = null
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }.show()
    }

    private fun showTimePicker() {
        val cal = Calendar.getInstance()
        val h = sessionHour ?: cal.get(Calendar.HOUR_OF_DAY)
        val m = sessionMinute ?: cal.get(Calendar.MINUTE)
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                sessionHour = hourOfDay
                sessionMinute = minute
                binding.etTime.setText(
                    String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)
                )
                binding.tilTime.error = null
            },
            h,
            m,
            true
        ).show()
    }

    private fun confirmBooking() {
        clearErrors()

        val student = FirebaseAuth.getInstance().currentUser
        if (student == null) {
            Snackbar.make(binding.root, "Please sign in to book a session.", Snackbar.LENGTH_LONG).show()
            finish()
            return
        }

        val subject = binding.actSubject.text?.toString()?.trim().orEmpty()
        val notes = binding.etNotes.text?.toString()?.trim().orEmpty()
        val dateCal = sessionDate
        val hour = sessionHour
        val minute = sessionMinute

        var ok = true
        if (subject.isEmpty()) {
            binding.tilSubject.error = "Choose a subject"
            ok = false
        }
        if (dateCal == null) {
            binding.tilDate.error = "Pick a date"
            ok = false
        }
        if (hour == null || minute == null) {
            binding.tilTime.error = "Pick a time"
            ok = false
        }
        if (!ok) return

        val dateIso = dateIsoFormat.format(dateCal!!.time)
        val timeStr = String.format(Locale.US, "%02d:%02d", hour, minute)

        lifecycleScope.launch {
            setLoading(true)
            try {
                val db = FirebaseFirestore.getInstance()
                val ref = db.collection(COLLECTION_BOOKINGS).document()
                val bookingId = ref.id

                val payload = hashMapOf<String, Any>(
                    "bookingId" to bookingId,
                    "studentUid" to student.uid,
                    "guruUid" to guru.id,
                    "guruName" to guru.name,
                    "subject" to subject,
                    "date" to dateIso,
                    "time" to timeStr,
                    "notes" to notes,
                    "status" to "BOOKED",
                    "createdAt" to FieldValue.serverTimestamp()
                )

                ref.set(payload).await()
                setLoading(false)
                Snackbar.make(binding.root, "Session booked successfully.", Snackbar.LENGTH_LONG).show()
                delay(1600)
                finish()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setLoading(false)
                Snackbar.make(
                    binding.root,
                    AuthErrorMapper.firestoreMessage(e.cause ?: e),
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun clearErrors() {
        binding.tilSubject.error = null
        binding.tilDate.error = null
        binding.tilTime.error = null
    }

    private fun setLoading(loading: Boolean) {
        binding.loadingOverlay.visibility = if (loading) View.VISIBLE else View.GONE
        binding.loadingIndicators.visibility = if (loading) View.VISIBLE else View.GONE
        binding.progressCircular.isIndeterminate = loading
        binding.progressBarOverlay.isIndeterminate = loading
        binding.btnConfirmBooking.isEnabled = !loading
        binding.actSubject.isEnabled = !loading
        binding.tilSubject.isEnabled = !loading
        binding.etDate.isEnabled = !loading
        binding.etTime.isEnabled = !loading
        binding.etNotes.isEnabled = !loading
    }

    companion object {
        private const val COLLECTION_BOOKINGS = "bookings"
        const val EXTRA_GURU = GuruDetailsActivity.EXTRA_GURU

        fun createIntent(context: Context, guru: Guru): Intent =
            Intent(context, BookingActivity::class.java).apply {
                putExtra(EXTRA_GURU, guru)
            }
    }
}
