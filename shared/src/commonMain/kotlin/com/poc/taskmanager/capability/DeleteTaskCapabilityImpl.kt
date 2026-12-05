package com.poc.taskmanager.capability

import com.poc.taskmanager.domain.usecase.DeleteTaskUseCase
import org.koin.core.annotation.Single

@Single(binds = [DeleteTaskCapability::class])
class DeleteTaskCapabilityImpl(
    private val deleteTask: DeleteTaskUseCase
) : DeleteTaskCapability {
    override suspend fun execute(taskId: String) {
        deleteTask(taskId)
    }
}
