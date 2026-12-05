package com.poc.taskmanager.capability

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.usecase.CompleteTaskUseCase
import org.koin.core.annotation.Single

@Single(binds = [CompleteTaskCapability::class])
class CompleteTaskCapabilityImpl(
    private val completeTask: CompleteTaskUseCase
) : CompleteTaskCapability {
    override suspend fun execute(taskId: String): Task = completeTask(taskId)
}
