package com.poc.taskmanager.domain.usecase

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.TaskRepository
import org.koin.core.annotation.Single

@Single
class SetTaskCompletedUseCase(private val repository: TaskRepository) {

    suspend operator fun invoke(id: String, completed: Boolean): Task =
        repository.setCompleted(id, completed) ?: throw NoSuchElementException("Task not found: $id")
}
