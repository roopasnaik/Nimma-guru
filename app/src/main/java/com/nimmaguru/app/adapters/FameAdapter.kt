package com.nimmaguru.app.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ItemFameBinding
import com.nimmaguru.app.models.FameEntry
import com.nimmaguru.app.models.FameTier

class FameAdapter : ListAdapter<FameEntry, FameAdapter.FameVH>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FameVH {
        val binding = ItemFameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FameVH(binding)
    }

    override fun onBindViewHolder(holder: FameVH, position: Int) {
        holder.bind(getItem(position))
    }

    class FameVH(private val binding: ItemFameBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: FameEntry) {
            binding.tvRank.text = entry.rank.toString()
            binding.tvName.text = entry.name
            binding.tvSubtitle.text = entry.subtitle
            binding.tvPoints.text = binding.root.context.getString(R.string.fame_points_format, entry.points)
            binding.chipBadge.text = entry.badgeLabel

            val color = ContextCompat.getColor(
                binding.root.context,
                when (entry.tier) {
                    FameTier.GOLD -> R.color.ng_tertiary
                    FameTier.SILVER -> R.color.ng_secondary
                    FameTier.BRONZE -> R.color.ng_primary
                    FameTier.STANDARD -> R.color.ng_text_secondary
                }
            )
            binding.cardFame.strokeColor = color
            binding.cardFame.strokeWidth =
                binding.root.resources.getDimensionPixelSize(R.dimen.fame_stroke_width)
        }
    }

    private companion object Diff : DiffUtil.ItemCallback<FameEntry>() {
        override fun areItemsTheSame(oldItem: FameEntry, newItem: FameEntry): Boolean =
            oldItem.rank == newItem.rank && oldItem.name == newItem.name

        override fun areContentsTheSame(oldItem: FameEntry, newItem: FameEntry): Boolean = oldItem == newItem
    }
}
