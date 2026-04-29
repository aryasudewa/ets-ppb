package com.example.etsppb.data.repository

import com.example.etsppb.data.dao.TaskDao
import com.example.etsppb.data.model.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    fun getAllTasksSortedByDeadline(): Flow<List<Task>> = taskDao.getAllTasksSortedByDeadline()

    fun getAllTasksSortedByStatusThenDeadline(): Flow<List<Task>> = taskDao.getAllTasksSortedByStatusThenDeadline()

    fun getActiveTasks(): Flow<List<Task>> = taskDao.getActiveTasks()

    fun getCompletedTasks(): Flow<List<Task>> = taskDao.getCompletedTasks()

    suspend fun insertTask(task: Task): Long = taskDao.insert(task)

    suspend fun updateTask(task: Task) = taskDao.update(task)

    suspend fun deleteTask(task: Task) = taskDao.delete(task)
}
