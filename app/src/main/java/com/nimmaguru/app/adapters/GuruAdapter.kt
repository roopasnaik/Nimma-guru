package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ItemGuruCardBinding
import com.nimmaguru.app.models.Guru

/**
 * RecyclerView adapter for guru search results.
 */
class GuruAdapter(
    private val onGuruClick: (Guru) -> Unit
) : ListAdapter<Guru, GuruAdapter.GuruViewHolder>(
    object : DiffUtil.ItemCallback<Guru>() {
        override fun areItemsTheSame(oldItem: Guru, newItem: Guru): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Guru, newItem: Guru): Boolean =
            oldItem == newItem
    }
) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuruViewHolder {
        val binding = ItemGuruCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GuruViewHolder(binding, onGuruClick)
    }

    override fun onBindViewHolder(holder: GuruViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class GuruViewHolder(
        private val binding: ItemGuruCardBinding,
        private val onGuruClick: (Guru) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(guru: Guru) {
            binding.tvName.text = guru.name
            binding.tvSkills.text = guru.skillsDisplay()
            binding.tvVillage.text = guru.village
            binding.tvAvailability.text = guru.availability

            Glide.with(binding.ivAvatar.context)
                .load(guru.imageUrl)
                .centerCrop()
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(binding.ivAvatar)

            binding.root.setOnClickListener { onGuruClick(guru) }

            binding.root.animate().cancel()
            binding.root.alpha = 0.88f
            binding.root.translationY = 10f
            binding.root.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(220L)
                .start()
        }
    }
}
