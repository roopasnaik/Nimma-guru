package com.nimmaguru.app.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.nimmaguru.app.databinding.ItemDashboardTileBinding

/**
 * Material 3 dashboard grid tiles with gradient backgrounds.
 */
data class DashboardTileUi(
    val id: Int,
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    @ColorRes val colorStart: Int,
    @ColorRes val colorEnd: Int
)

class DashboardTileAdapter(
    private val onTileClick: (DashboardTileUi) -> Unit
) : ListAdapter<DashboardTileUi, DashboardTileAdapter.TileViewHolder>(
    object : DiffUtil.ItemCallback<DashboardTileUi>() {
        override fun areItemsTheSame(oldItem: DashboardTileUi, newItem: DashboardTileUi): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: DashboardTileUi, newItem: DashboardTileUi): Boolean =
            oldItem == newItem
    }
) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TileViewHolder {
        val binding = ItemDashboardTileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TileViewHolder(binding, onTileClick)
    }

    override fun onBindViewHolder(holder: TileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TileViewHolder(
        private val binding: ItemDashboardTileBinding,
        private val onTileClick: (DashboardTileUi) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DashboardTileUi) {
            val ctx = binding.root.context
            val cornerPx = ctx.resources.getDimension(com.nimmaguru.app.R.dimen.dashboard_card_corner)

            val gradient = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    ContextCompat.getColor(ctx, item.colorStart),
                    ContextCompat.getColor(ctx, item.colorEnd)
                )
            ).apply {
                cornerRadius = cornerPx
            }

            (binding.root as MaterialCardView).apply {
                background = gradient
                strokeWidth = 0
                radius = cornerPx
            }
            binding.ivTileIcon.setImageResource(item.iconRes)
            binding.tvTileTitle.text = item.title
            binding.tvTileSubtitle.text = item.subtitle

            binding.root.setOnClickListener { onTileClick(item) }

            binding.root.animate().cancel()
            binding.root.scaleX = 0.97f
            binding.root.scaleY = 0.97f
            binding.root.alpha = 0.92f
            binding.root.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(220L)
                .setStartDelay((absoluteAdapterPosition.coerceAtLeast(0) * 45L).coerceAtMost(180L))
                .start()
        }
    }
}
