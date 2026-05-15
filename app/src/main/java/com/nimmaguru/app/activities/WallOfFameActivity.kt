package com.nimmaguru.app.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimmaguru.app.adapters.FameAdapter
import com.nimmaguru.app.databinding.ActivityWallOfFameBinding
import com.nimmaguru.app.models.FameEntry
import com.nimmaguru.app.models.FameTier

/**
 * Celebrates top mentors and learners. Uses local sample data until a backend leaderboard exists.
 */
class WallOfFameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWallOfFameBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWallOfFameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val adapter = FameAdapter()
        binding.rvFame.layoutManager = LinearLayoutManager(this)
        binding.rvFame.adapter = adapter
        binding.rvFame.setHasFixedSize(true)
        (binding.rvFame.itemAnimator as? DefaultItemAnimator)?.apply {
            supportsChangeAnimations = false
            addDuration = 420
            moveDuration = 320
        }

        adapter.submitList(buildDummyLeaderboard())
    }

    private fun buildDummyLeaderboard(): List<FameEntry> {
        return listOf(
            FameEntry(1, "Ananya Rao", "Mentor · Mathematics", 482, "Scholar Star", FameTier.GOLD),
            FameEntry(2, "Vikram Patil", "Student · Science track", 455, "Rising mind", FameTier.SILVER),
            FameEntry(3, "Kavya Desai", "Mentor · Kannada", 431, "Community hero", FameTier.SILVER),
            FameEntry(4, "Rahul K.", "Student · Computer basics", 398, "Consistent learner", FameTier.BRONZE),
            FameEntry(5, "Meera Joseph", "Mentor · English", 372, "Kind coach", FameTier.BRONZE),
            FameEntry(6, "Sanjay N.", "Student · Agriculture", 340, "Field explorer", FameTier.STANDARD),
            FameEntry(7, "Pooja S.", "Mentor · General mentorship", 318, "Listener badge", FameTier.STANDARD)
        )
    }

    companion object {
        fun createIntent(context: Context): Intent = Intent(context, WallOfFameActivity::class.java)
    }
}
