package com.poc.taskmanager.capability

import com.poc.taskmanager.domain.Task
import kotlinx.coroutines.flow.Flow

/**
 * Marker for the agent-facing entry points of the application.
 *
 * Each capability is a contract that a native AI agent (Gemini via AppFunctions,
 * Siri/Apple Intelligence via App Intents) — or the UI itself — can discover and invoke.
 */
interface AgentCapability

interface CreateTaskCapability : AgentCapability {
    suspend fun execute(title: String): Task
}

interface ListTasksCapability : AgentCapability {
    suspend fun execute(): List<Task>
    fun observe(): Flow<List<Task>>
}

interface CompleteTaskCapability : AgentCapability {
    suspend fun execute(taskId: String): Task
}

interface SetTaskCompletedCapability : AgentCapability {
    suspend fun execute(taskId: String, completed: Boolean): Task
}

interface DeleteTaskCapability : AgentCapability {
    suspend fun execute(taskId: String)
}

interface SearchTasksCapability : AgentCapability {
    suspend fun execute(query: String): List<Task>
}
