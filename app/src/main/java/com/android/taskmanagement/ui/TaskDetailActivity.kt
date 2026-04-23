package com.android.taskmanagement.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.android.taskmanagement.data.Task
import com.android.taskmanagement.data.TaskDatabase
import com.android.taskmanagement.data.TaskRepository
import com.android.taskmanagement.databinding.ActivityAddTaskBinding

class TaskDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding

    private val viewModel: TaskViewModel by viewModels {
        val database = TaskDatabase.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao())
        TaskViewModelFactory(repository)
    }

    private var taskId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // adjusting padding for system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.ll) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // setting up the toolbar with a back button
        setSupportActionBar(binding.layoutToolbar.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // checking if we are here to edit an existing task or add a new one
        taskId = intent.getIntExtra("TASK_ID", -1)
        if (taskId != -1) {
            supportActionBar?.title = "Edit Task"
            binding.etTitle.setText(intent.getStringExtra("TASK_TITLE"))
            binding.etDescription.setText(intent.getStringExtra("TASK_DESC"))
            binding.btnSave.text = "Update Task"
        } else {
            supportActionBar?.title = "Add Task"
        }

        setupTextWatchers()

        // handle save button click
        binding.btnSave.setOnClickListener {
            saveTask()
        }
    }

    private fun setupTextWatchers() {
        binding.etTitle.doOnTextChanged { text, _, _, _ ->
            if (!text.isNullOrEmpty()) {
                binding.tilTitle.error = null
            }
        }
        binding.etDescription.doOnTextChanged { text, _, _, _ ->
            if (!text.isNullOrEmpty()) {
                binding.tilDescription.error = null
            }
        }
    }

    // handle the toolbar back arrow
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun saveTask() {
        val title = binding.etTitle.text.toString().trim()
        val desc = binding.etDescription.text.toString().trim()

        // basic validation to make sure fields aren't empty
        if (title.isEmpty()) {
            binding.tilTitle.error = "Title is required"
            return
        }
        if (desc.isEmpty()) {
            binding.tilDescription.error = "Description is required"
            return
        }

        // decide whether to insert or update
        if (taskId == -1) {
            val newTask = Task(title = title, description = desc)
            viewModel.insert(newTask)
            Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show()
        } else {
            val updatedTask = Task(id = taskId, title = title, description = desc)
            viewModel.update(updatedTask)
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show()
        }
        
        // go back to main screen after saving
        finish()
    }
}
