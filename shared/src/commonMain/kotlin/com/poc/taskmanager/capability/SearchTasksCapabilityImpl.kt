package com.poc.taskmanager.capability

import com.poc.taskmanager.domain.Task
import com.poc.taskmanager.domain.usecase.SearchTasksUseCase
import org.koin.core.annotation.Single

@Single(binds = [SearchTasksCapability::class])
class SearchTasksCapabilityImpl(
    private val searchTasks: SearchTasksUseCase
) : SearchTasksCapability {
    override suspend fun execute(query: String): List<Task> = searchTasks(query)
}
