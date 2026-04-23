package com.android.taskmanagement.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface TaskDao {
    // fetch all tasks from the db, ordered by newest first
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getAllTasks(): LiveData<List<Task>>

    // insert a new task, replace if duplicate
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    // update current task data
    @Update
    suspend fun updateTask(task: Task)

    // remove a task
    @Delete
    suspend fun deleteTask(task: Task)

    // filter tasks by title or description
    @Query("SELECT * FROM tasks WHERE title LIKE :searchQuery OR description LIKE :searchQuery ORDER BY id DESC")
    fun searchTasks(searchQuery: String): LiveData<List<Task>>
}
