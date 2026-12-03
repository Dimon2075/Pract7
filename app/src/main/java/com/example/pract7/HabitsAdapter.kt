package com.example.pract7
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pract7.R
import com.example.pract7.databinding.ItemHabitBinding
import com.example.pract7.HabitUiModel

class HabitsAdapter(
    private val onToggleDone: (Long, Boolean) -> Unit,
    private val onOpenHistory: (Long) -> Unit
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
            val ctx = binding.root.context
            binding.tvHabitName.text = item.name

            val goalLabel = if (item.goalType == "DAILY") {
                ctx.getString(R.string.goal_daily)
            } else {
                ctx.getString(R.string.goal_weekly)
            }
            val streakLabel = ctx.getString(R.string.streak_format, item.streak)
            binding.tvHabitMeta.text = "$goalLabel • $streakLabel"

            binding.cbDoneToday.setOnCheckedChangeListener(null)
            binding.cbDoneToday.isChecked = item.isDoneToday
            binding.cbDoneToday.setOnCheckedChangeListener { _, isChecked ->
                onToggleDone(item.id, isChecked)
            }

            binding.btnHistory.setOnClickListener {
                onOpenHistory(item.id)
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
