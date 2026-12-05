package com.poc.taskmanager.data

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class InMemoryTaskRepository : TaskRepository {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())

    override suspend fun createTask(task: Task) {
        _tasks.update { it + task }
    }

    override suspend fun getTasks(): List<Task> = _tasks.value

    override fun observeTasks(): Flow<List<Task>> = _tasks

    override suspend fun setCompleted(id: String, completed: Boolean): Task? {
        val existing = _tasks.value.firstOrNull { it.id == id } ?: return null
        val updated = existing.copy(completed = completed)
        _tasks.update { list -> list.map { if (it.id == id) updated else it } }
        return updated
    }

    override suspend fun deleteTask(id: String) {
        _tasks.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun searchTasks(query: String): List<Task> =
        _tasks.value.filter { it.title.contains(query, ignoreCase = true) }
}
