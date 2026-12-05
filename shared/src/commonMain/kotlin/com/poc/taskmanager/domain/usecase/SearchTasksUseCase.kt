package com.poc.taskmanager.domain.usecase

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.TaskRepository
import org.koin.core.annotation.Single

@Single
class SearchTasksUseCase(private val repository: TaskRepository) {

    suspend operator fun invoke(query: String): List<Task> =
        if (query.isBlank()) repository.getTasks() else repository.searchTasks(query.trim())
}
