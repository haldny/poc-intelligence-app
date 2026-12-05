package com.poc.taskmanager.data

import com.poc.taskmanager.data.db.TaskDao
import com.poc.taskmanager.data.db.TaskEntity
import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTaskRepository(private val taskDao: TaskDao) : TaskRepository {

    override suspend fun createTask(task: Task) {
        taskDao.insert(TaskEntity(id = task.id, title = task.title, completed = task.completed))
    }

    override suspend fun getTasks(): List<Task> =
        taskDao.getAll().map { it.toDomain() }

    override fun observeTasks(): Flow<List<Task>> =
        taskDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun setCompleted(id: String, completed: Boolean): Task? {
        val existing = taskDao.getById(id) ?: return null
        taskDao.setCompleted(id, completed)
        return existing.copy(completed = completed).toDomain()
    }

    override suspend fun deleteTask(id: String) {
        taskDao.deleteById(id)
    }

    override suspend fun searchTasks(query: String): List<Task> =
        taskDao.search("%$query%").map { it.toDomain() }

    private fun TaskEntity.toDomain() = Task(id = id, title = title, completed = completed)
}
