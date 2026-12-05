package com.poc.taskmanager.domain.usecase

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single
class ListTasksUseCase(private val repository: TaskRepository) {

    suspend operator fun invoke(): List<Task> = repository.getTasks()

    fun observe(): Flow<List<Task>> = repository.observeTasks()
}
