package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.nimmaguru.app.R
import com.nimmaguru.app.adapters.DashboardTileAdapter
import com.nimmaguru.app.adapters.DashboardTileUi
import com.nimmaguru.app.databinding.ActivityDashboardBinding

/**
 * Home dashboard: greeting banner, 2-column grid of feature tiles, floating bottom navigation.
 */
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        bindHeader()
        setupRecycler()
        setupBottomNav()
    }

    private fun bindHeader() {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        val display = user.displayName?.trim().orEmpty()
        val emailLocal = user.email?.substringBefore("@").orEmpty()
        binding.tvUserName.text = when {
            display.isNotEmpty() -> display
            emailLocal.isNotEmpty() -> emailLocal.replaceFirstChar { "${it.uppercaseChar()}" }

            else -> getString(R.string.student)
        }

        val photo = user.photoUrl
        if (photo != null) {
            Glide.with(this)
                .load(photo)
                .circleCrop()
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(binding.ivProfileAvatar)
        } else {
            binding.ivProfileAvatar.setImageResource(R.drawable.ic_profile)
        }

        binding.ivProfileAvatar.setOnClickListener {
            startActivity(ProfileActivity.createIntent(this))
        }
    }

    private fun setupRecycler() {
        val tiles = listOf(
            DashboardTileUi(
                id = ID_SEARCH_GURU,
                title = "Search Guru",
                subtitle = "Find mentors near you",
                iconRes = android.R.drawable.ic_menu_search,
                colorStart = R.color.ng_primary,
                colorEnd = R.color.ng_tertiary
            ),
            DashboardTileUi(
                id = ID_SESSIONS,
                title = "Sessions",
                subtitle = "Your mentoring sessions",
                iconRes = R.drawable.ic_sessions,
                colorStart = R.color.ng_tertiary,
                colorEnd = R.color.ng_secondary
            ),
            DashboardTileUi(
                id = ID_CALENDAR,
                title = "Calendar",
                subtitle = "Plan upcoming learning",
                iconRes = R.drawable.ic_calendar,
                colorStart = R.color.ng_secondary,
                colorEnd = R.color.ng_primary
            ),
            DashboardTileUi(
                id = ID_PROFILE,
                title = "Profile",
                subtitle = "Account & preferences",
                iconRes = R.drawable.ic_profile,
                colorStart = R.color.ng_primary,
                colorEnd = R.color.ng_secondary
            ),
            DashboardTileUi(
                id = ID_WALL_OF_FAME,
                title = "Wall of Fame",
                subtitle = "Celebrate top mentors",
                iconRes = R.drawable.ic_fame,
                colorStart = R.color.ng_secondary,
                colorEnd = R.color.ng_tertiary
            )
        )

        val adapter = DashboardTileAdapter { tile ->
            when (tile.id) {
                ID_SEARCH_GURU -> startActivity(Intent(this, SearchGuruActivity::class.java))
                ID_SESSIONS -> {
                    binding.bottomNav.selectedItemId = R.id.thankYouNotesFragment
                    startActivity(SessionActivity.createIntent(this))
                }

                ID_CALENDAR -> {
                    binding.bottomNav.selectedItemId = R.id.sessionCalendarFragment
                    startActivity(CalendarActivity.createIntent(this))
                }

                ID_PROFILE -> {
                    binding.bottomNav.selectedItemId = R.id.profileFragment
                    startActivity(ProfileActivity.createIntent(this))
                }

                ID_WALL_OF_FAME -> startActivity(WallOfFameActivity.createIntent(this))
            }
        }

        binding.rvDashboard.layoutManager = GridLayoutManager(this, SPAN_COUNT)
        binding.rvDashboard.adapter = adapter
        binding.rvDashboard.setHasFixedSize(true)
        (binding.rvDashboard.itemAnimator as? DefaultItemAnimator)?.supportsChangeAnimations = false
        adapter.submitList(tiles)
    }

    private fun setupBottomNav() {
        binding.bottomNav.selectedItemId = R.id.dashboardFragment
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.dashboardFragment -> {
                    binding.rvDashboard.smoothScrollToPosition(0)
                    true
                }

                R.id.thankYouNotesFragment -> {
                    startActivity(SessionActivity.createIntent(this))
                    true
                }

                R.id.sessionCalendarFragment -> {
                    startActivity(CalendarActivity.createIntent(this))
                    true
                }

                R.id.profileFragment -> {
                    startActivity(ProfileActivity.createIntent(this))
                    true
                }

                else -> false
            }
        }
    }

    companion object {
        private const val SPAN_COUNT = 2
        private const val ID_SEARCH_GURU = 1
        private const val ID_SESSIONS = 2
        private const val ID_CALENDAR = 3
        private const val ID_PROFILE = 4
        private const val ID_WALL_OF_FAME = 5
    }
}
