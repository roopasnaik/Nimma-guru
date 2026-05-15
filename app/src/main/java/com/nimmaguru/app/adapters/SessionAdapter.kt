package com.nimmaguru.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nimmaguru.app.databinding.ItemSessionBinding
import com.nimmaguru.app.models.Session
import java.util.Locale

class SessionAdapter(
    private val showCancel: Boolean,
    private val onCancel: (Session) -> Unit
) : ListAdapter<Session, SessionAdapter.SessionVH>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionVH {
        val binding = ItemSessionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SessionVH(binding, showCancel, onCancel)
    }

    override fun onBindViewHolder(holder: SessionVH, position: Int) {
        holder.bind(getItem(position))
    }

    class SessionVH(
        private val binding: ItemSessionBinding,
        private val showCancel: Boolean,
        private val onCancel: (Session) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(session: Session) {
            binding.tvGuruName.text = session.guruName
            binding.tvSubject.text = session.subject
            binding.tvDate.text = session.dateIso
            binding.tvTime.text = session.time
            binding.tvNotes.text = session.notes.ifBlank { "—" }
            binding.chipStatus.text = formatStatus(session.status)

            binding.btnCancel.visibility = if (showCancel && !session.isCancelled) View.VISIBLE else View.GONE
            binding.btnCancel.setOnClickListener { onCancel(session) }

            binding.cardSession.alpha = if (session.isCancelled) 0.72f else 1f
        }

        private fun formatStatus(raw: String): String = when (raw.uppercase(Locale.US)) {
            "BOOKED" -> "Booked"
            "CANCELLED" -> "Cancelled"
            "COMPLETED" -> "Completed"
            else -> raw.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
            }
        }
    }

    private companion object Diff : DiffUtil.ItemCallback<Session>() {
        override fun areItemsTheSame(oldItem: Session, newItem: Session): Boolean =
            oldItem.documentId == newItem.documentId

        override fun areContentsTheSame(oldItem: Session, newItem: Session): Boolean = oldItem == newItem
    }
}
