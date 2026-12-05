package com.poc.taskmanager.capability

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.usecase.CreateTaskUseCase
import org.koin.core.annotation.Single

@Single(binds = [CreateTaskCapability::class])
class CreateTaskCapabilityImpl(
    private val createTask: CreateTaskUseCase
) : CreateTaskCapability {
    override suspend fun execute(title: String): Task = createTask(title)
}
