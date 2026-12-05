package com.poc.taskmanager.domain.usecase

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.TaskRepository
import org.koin.core.annotation.Single

@Single
class CompleteTaskUseCase(private val repository: TaskRepository) {

    suspend operator fun invoke(id: String): Task =
        repository.completeTask(id) ?: throw NoSuchElementException("Task not found: $id")
}
