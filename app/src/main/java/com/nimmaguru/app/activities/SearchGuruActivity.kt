package com.nimmaguru.app.activities

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.nimmaguru.app.adapters.GuruAdapter
import com.nimmaguru.app.databinding.ActivitySearchGuruBinding
import com.nimmaguru.app.models.DummyGuruProvider
import com.nimmaguru.app.models.Guru

/**
 * Search and browse mentors (dummy data until Firestore is connected).
 */
class SearchGuruActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchGuruBinding
    private val allGurus: List<Guru> = DummyGuruProvider.gurus

    private val adapter = GuruAdapter { guru ->
        startActivity(GuruDetailsActivity.createIntent(this, guru))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchGuruBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Search Guru"
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.rvGurus.layoutManager = LinearLayoutManager(this)
        binding.rvGurus.adapter = adapter
        binding.rvGurus.setHasFixedSize(true)

        adapter.submitList(allGurus)
        updateEmptyState(allGurus.isEmpty())

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                applyFilter(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilter(newText)
                return true
            }
        })
    }

    private fun applyFilter(raw: String?) {
        val q = raw?.trim()?.lowercase().orEmpty()
        val filtered = if (q.isEmpty()) {
            allGurus
        } else {
            allGurus.filter { guru ->
                guru.name.lowercase().contains(q) ||
                    guru.village.lowercase().contains(q) ||
                    guru.availability.lowercase().contains(q) ||
                    guru.skills.any { it.lowercase().contains(q) }
            }
        }
        adapter.submitList(filtered)
        updateEmptyState(filtered.isEmpty())
    }

    private fun updateEmptyState(empty: Boolean) {
        binding.tvEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        binding.rvGurus.visibility = if (empty) View.GONE else View.VISIBLE
    }
}
