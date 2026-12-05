package com.poc.taskmanager.ios

import com.poc.taskmanager.capability.CompleteTaskCapability
import com.poc.taskmanager.capability.CreateTaskCapability
import com.poc.taskmanager.capability.DeleteTaskCapability
import com.poc.taskmanager.capability.ListTasksCapability
import com.poc.taskmanager.capability.SearchTasksCapability
import com.poc.taskmanager.di.ensureKoin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Swift-friendly bridge over the shared agent capabilities.
 *
 * Exposes completion-handler functions (instead of `suspend`) so the App Intents
 * can call the same capabilities used by the Compose UI and by Android AppFunctions.
 */
object TaskManagerBridge : KoinComponent {

    private val createTask by inject<CreateTaskCapability>()
    private val listTasks by inject<ListTasksCapability>()
    private val completeTask by inject<CompleteTaskCapability>()
    private val deleteTask by inject<DeleteTaskCapability>()
    private val searchTasks by inject<SearchTasksCapability>()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        ensureKoin()
    }

    fun createTask(title: String, completion: (Boolean) -> Unit) {
        scope.launch {
            val success = runCatching { createTask.execute(title) }.isSuccess
            completion(success)
        }
    }

    fun listTaskTitles(completion: (List<String>) -> Unit) {
        scope.launch {
            val titles = runCatching {
                listTasks.execute().map { it.title }
            }.getOrDefault(emptyList())
            completion(titles)
        }
    }

    fun completeTask(taskId: String, completion: (Boolean) -> Unit) {
        scope.launch {
            val success = runCatching { completeTask.execute(taskId) }.isSuccess
            completion(success)
        }
    }

    fun completeTaskByName(title: String, completion: (Boolean) -> Unit) {
        scope.launch {
            val success = runCatching {
                val task = listTasks.execute()
                    .firstOrNull { it.title.equals(title, ignoreCase = true) }
                    ?: return@runCatching false
                completeTask.execute(task.id)
                true
            }.getOrDefault(false)
            completion(success)
        }
    }

    fun deleteTask(taskId: String, completion: (Boolean) -> Unit) {
        scope.launch {
            val success = runCatching { deleteTask.execute(taskId) }.isSuccess
            completion(success)
        }
    }

    fun deleteTaskByName(title: String, completion: (Boolean) -> Unit) {
        scope.launch {
            val success = runCatching {
                val task = listTasks.execute()
                    .firstOrNull { it.title.equals(title, ignoreCase = true) }
                    ?: return@runCatching false
                deleteTask.execute(task.id)
                true
            }.getOrDefault(false)
            completion(success)
        }
    }

    fun searchTaskTitles(query: String, completion: (List<String>) -> Unit) {
        scope.launch {
            val titles = runCatching {
                searchTasks.execute(query).map { it.title }
            }.getOrDefault(emptyList())
            completion(titles)
        }
    }

    fun listTasks(completion: (List<TaskSummary>) -> Unit) {
        scope.launch {
            val result = runCatching {
                listTasks.execute().map { TaskSummary(it.id, it.title) }
            }.getOrDefault(emptyList())
            completion(result)
        }
    }

    fun taskById(id: String, completion: (TaskSummary?) -> Unit) {
        scope.launch {
            val result = runCatching {
                listTasks.execute()
                    .firstOrNull { it.id == id }
                    ?.let { TaskSummary(it.id, it.title) }
            }.getOrNull()
            completion(result)
        }
    }
}

data class TaskSummary(val id: String, val title: String)
