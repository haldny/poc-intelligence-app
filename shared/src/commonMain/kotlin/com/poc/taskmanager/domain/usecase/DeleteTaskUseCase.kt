package com.poc.taskmanager.domain.usecase

import com.poc.taskmanager.domain.TaskRepository
import org.koin.core.annotation.Single

@Single
class DeleteTaskUseCase(private val repository: TaskRepository) {

    suspend operator fun invoke(id: String) {
        repository.deleteTask(id)
    }
}
