package com.nimmaguru.app.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import com.bumptech.glide.Glide
import com.nimmaguru.app.databinding.ActivityGuruDetailsBinding
import com.nimmaguru.app.models.Guru

/**
 * Full mentor profile opened from SearchGuruActivity.
 */
class GuruDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuruDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityGuruDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val guru = IntentCompat.getParcelableExtra(
            intent,
            EXTRA_GURU,
            Guru::class.java
        )

        if (guru == null) {
            finish()
            return
        }

        setSupportActionBar(binding.toolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = guru.name

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.tvName.text = guru.name
        binding.tvRating.text = "★ ${"%.1f".format(guru.rating)}"
        binding.tvExperience.text = "${guru.experienceYears} yrs experience"
        binding.tvVillage.text = guru.village
        binding.tvSkills.text = guru.skillsDisplay()
        binding.tvAvailability.text = guru.availability
        binding.tvLanguages.text = guru.languagesDisplay()
        binding.tvBio.text = guru.bio

        Glide.with(this)
            .load(guru.imageUrl)
            .centerCrop()
            .into(binding.ivHero)

        binding.btnBookSession.setOnClickListener {
            startActivity(BookingActivity.createIntent(this, guru))
        }
    }

    companion object {

        const val EXTRA_GURU = "extra_guru"

        fun createIntent(context: Context, guru: Guru): Intent {
            return Intent(context, GuruDetailsActivity::class.java).apply {
                putExtra(EXTRA_GURU, guru)
            }
        }
    }
}