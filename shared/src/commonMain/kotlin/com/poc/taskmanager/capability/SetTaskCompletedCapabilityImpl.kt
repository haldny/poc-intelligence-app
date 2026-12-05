package com.poc.taskmanager.capability

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.usecase.SetTaskCompletedUseCase
import org.koin.core.annotation.Single

@Single(binds = [SetTaskCompletedCapability::class])
class SetTaskCompletedCapabilityImpl(
    private val setTaskCompleted: SetTaskCompletedUseCase
) : SetTaskCompletedCapability {
    override suspend fun execute(taskId: String, completed: Boolean): Task =
        setTaskCompleted(taskId, completed)
}
