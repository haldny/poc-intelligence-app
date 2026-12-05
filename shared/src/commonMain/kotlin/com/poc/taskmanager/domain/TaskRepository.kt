package com.poc.taskmanager.domain

import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    suspend fun createTask(task: Task)
    suspend fun getTasks(): List<Task>
    fun observeTasks(): Flow<List<Task>>
    suspend fun setCompleted(id: String, completed: Boolean): Task?
    suspend fun completeTask(id: String): Task? = setCompleted(id, true)
    suspend fun deleteTask(id: String)
    suspend fun searchTasks(query: String): List<Task>
}
