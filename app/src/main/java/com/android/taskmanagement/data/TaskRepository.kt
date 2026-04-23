package com.android.taskmanagement.data

import androidx.lifecycle.LiveData

class TaskRepository(private val taskDao: TaskDao) {

    // getting all tasks from database
    val allTasks: LiveData<List<Task>> = taskDao.getAllTasks()

    // add a new task
    suspend fun insert(task: Task) {
        taskDao.insertTask(task)
    }

    // update existing task
    suspend fun update(task: Task) {
        taskDao.updateTask(task)
    }

    // remove a task
    suspend fun delete(task: Task) {
        taskDao.deleteTask(task)
    }

    // filter tasks based on search query
    fun searchTasks(query: String): LiveData<List<Task>> {
        return taskDao.searchTasks("%$query%")
    }
}
