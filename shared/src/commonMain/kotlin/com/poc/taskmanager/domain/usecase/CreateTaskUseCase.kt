package com.poc.taskmanager.domain.usecase

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.TaskRepository
import org.koin.core.annotation.Single

@Single
class CreateTaskUseCase(private val repository: TaskRepository) {

    suspend operator fun invoke(title: String): Task {
        val task = Task(id = randomId(), title = title)
        repository.createTask(task)
        return task
    }
}

private fun randomId(): String {
    val chars = "0123456789abcdef"
    return buildString(32) {
        repeat(32) { append(chars.random()) }
    }
}
