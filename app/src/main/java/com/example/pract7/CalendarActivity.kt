package com.example.pract7
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pract7.R
import com.example.pract7.databinding.ActivityCalendarBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class CalendarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalendarBinding
    private val viewModel: CalendarViewModel by viewModels()
    private var habitId: Long = -1L
    private var selectedEpochDay: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalendarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        habitId = intent.getLongExtra(EXTRA_HABIT_ID, -1L)
        if (habitId == -1L) {
            finish()
            return
        }

        selectedEpochDay = millisToEpochDay(binding.calendarView.date)
        binding.rvDates.layoutManager = LinearLayoutManager(this)

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance().apply {
                set(year, month, dayOfMonth, 12, 0, 0)
            }
            selectedEpochDay = millisToEpochDay(cal.timeInMillis)
            viewModel.toggleDate(habitId, selectedEpochDay)
        }

        viewModel.loadHabit(habitId)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (state.habitName.isNotEmpty()) {
                        binding.tvCalendarTitle.text = state.habitName
                    }
                    binding.tvStreakInfo.text = getString(R.string.streak_format, state.streak)

                    val isSelectedDone = selectedEpochDay in state.completedEpochDays
                    binding.tvSelectedDateStatus.text = if (isSelectedDone) {
                        "Выбранный день: выполнено (нажмите дату для отмены)"
                    } else {
                        "Выбранный день: не выполнено (нажмите дату для отметки)"
                    }

                    val sortedDates = state.completedEpochDays.sortedDescending()
                    binding.rvDates.adapter = DatesAdapter(sortedDates)
                }
            }
        }
    }

    private fun millisToEpochDay(millis: Long): Long {
        val offset = TimeZone.getDefault().getOffset(millis)
        return (millis + offset) / 86_400_000L
    }

    private class DatesAdapter(
        private val epochDays: List<Long>
    ) : RecyclerView.Adapter<DatesAdapter.DateViewHolder>() {

        private val formatter = SimpleDateFormat("dd MMMM yyyy", Locale("ru"))

        class DateViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
            val tv = TextView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setPadding(16, 16, 16, 16)
                textSize = 15f
            }
            return DateViewHolder(tv)
        }

        override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
            val millis = epochDays[position] * 86_400_000L
            val dateStr = formatter.format(Date(millis))
            holder.textView.text = "✓ $dateStr"
        }

        override fun getItemCount(): Int = epochDays.size
    }

    companion object {
        private const val EXTRA_HABIT_ID = "extra_habit_id"

        fun newIntent(context: Context, habitId: Long): Intent =
            Intent(context, CalendarActivity::class.java).putExtra(EXTRA_HABIT_ID, habitId)
    }
}
