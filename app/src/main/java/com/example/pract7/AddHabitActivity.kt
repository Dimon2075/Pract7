package com.example.pract7
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.pract7.R
import com.example.pract7.databinding.ActivityAddHabitBinding
import kotlinx.coroutines.launch

class AddHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddHabitBinding
    private val viewModel: AddHabitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvCharCounter.text = getString(R.string.counter_format, 0)

        // TextWatcher 1: счётчик символов (лимит 30)
        binding.etHabitName.doAfterTextChanged { text ->
            val count = text?.length ?: 0
            binding.tvCharCounter.text = getString(R.string.counter_format, count)
        }

        // TextWatcher 2: проверка уникальности и валидности названия при вводе
        binding.etHabitName.doAfterTextChanged { text ->
            viewModel.onNameChanged(text?.toString().orEmpty())
        }

        binding.btnSaveHabit.setOnClickListener {
            val name = binding.etHabitName.text?.toString().orEmpty()
            val goal = if (binding.rbDaily.isChecked) "DAILY" else "WEEKLY"
            viewModel.saveHabit(name, goal)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.btnSaveHabit.isEnabled = state.isValid

                    binding.tilHabitName.error = when {
                        state.isTooLong -> getString(R.string.error_max_length)
                        state.isDuplicate -> getString(R.string.error_duplicate_name)
                        else -> null
                    }

                    if (state.isSaved) {
                        val resultIntent = Intent().putExtra(
                            EXTRA_CREATED_NAME,
                            binding.etHabitName.text?.toString()?.trim()
                        )
                        setResult(RESULT_OK, resultIntent)
                        finish()
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_CREATED_NAME = "extra_created_name"
    }
}
