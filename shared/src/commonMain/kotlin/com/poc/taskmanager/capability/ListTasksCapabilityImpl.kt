package com.poc.taskmanager.capability

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.usecase.ListTasksUseCase
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single(binds = [ListTasksCapability::class])
class ListTasksCapabilityImpl(
    private val listTasks: ListTasksUseCase
) : ListTasksCapability {
    override suspend fun execute(): List<Task> = listTasks()

    override fun observe(): Flow<List<Task>> = listTasks.observe()
}
