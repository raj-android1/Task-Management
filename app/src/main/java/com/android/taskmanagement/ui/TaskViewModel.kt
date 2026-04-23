package com.android.taskmanagement.ui

import androidx.lifecycle.*
import com.android.taskmanagement.data.Task
import com.android.taskmanagement.data.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    // holds current search query
    private val _searchQuery = MutableLiveData("")
    
    // handles switching between full list and search results
    val allTasks: LiveData<List<Task>> = _searchQuery.switchMap { query ->
        if (query.isNullOrEmpty()) {
            repository.allTasks
        } else {
            repository.searchTasks(query)
        }
    }

    // update search query
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // add task in background
    fun insert(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(task)
    }

    // update existing task
    fun update(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        repository.update(task)
    }

    // delete task
    fun delete(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(task)
    }
}

// factory class to create ViewModel with repository
class TaskViewModelFactory(private val repository: TaskRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
