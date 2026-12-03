package com.example.pract7
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

import com.example.pract7.databinding.ItemHabitBinding


class HabitsAdapter(
    private val onToggleDone: (Long, Boolean) -> Unit,
    private val onOpenHistory: (Long) -> Unit,
    private val onDeleteClick: (HabitUiModel) -> Unit
) : ListAdapter<HabitUiModel, HabitsAdapter.HabitViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HabitViewHolder(
        private val binding: ItemHabitBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HabitUiModel) {
            binding.tvHabitName.text = item.name
            val goalLabel = if (item.goalType == "DAILY") {
                "Раз в день"
            } else {
                "Раз в неделю"
            }
            val streakLabel = "Серия: ${item.streak} дн."
            binding.tvHabitMeta.text = "$goalLabel • $streakLabel"

            binding.cbDoneToday.setOnCheckedChangeListener(null)
            binding.cbDoneToday.isChecked = item.isDoneToday
            binding.cbDoneToday.setOnCheckedChangeListener { _, isChecked ->
                onToggleDone(item.id, isChecked)
            }

            binding.btnHistory.setOnClickListener {
                onOpenHistory(item.id)
            }

            binding.btnDelete.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<HabitUiModel>() {
        override fun areItemsTheSame(oldItem: HabitUiModel, newItem: HabitUiModel): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: HabitUiModel, newItem: HabitUiModel): Boolean =
            oldItem == newItem
    }
}
