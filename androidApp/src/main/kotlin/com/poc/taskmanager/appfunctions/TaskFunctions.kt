package com.poc.taskmanager.appfunctions

import androidx.appfunctions.AppFunction
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import androidx.appfunctions.ExperimentalAppFunctionsApi
import com.poc.taskmanager.capability.CompleteTaskCapability
import com.poc.taskmanager.capability.CreateTaskCapability
import com.poc.taskmanager.capability.DeleteTaskCapability
import com.poc.taskmanager.capability.ListTasksCapability
import com.poc.taskmanager.capability.SearchTasksCapability
import com.poc.taskmanager.domain.Task
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

@AppFunctionSerializable(isDescribedByKDoc = true)
data class TaskDto(
    /** Unique identifier of the task. */
    val id: String,
    /** The task title. */
    val title: String,
    /** Whether the task is completed. */
    val completed: Boolean,
)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class TaskListDto(
    /** The list of tasks. */
    val tasks: List<TaskDto>,
)

private fun Task.toDto() = TaskDto(id = id, title = title, completed = completed)

@AppFunctionServiceEntryPoint(
    serviceName = "TaskAppFunctionService",
    appFunctionXmlFileName = "task_app_functions",
)
abstract class TaskFunctions : AppFunctionService(), KoinComponent {

    private val createTask by inject<CreateTaskCapability>()
    private val listTasks by inject<ListTasksCapability>()
    private val completeTask by inject<CompleteTaskCapability>()
    private val deleteTask by inject<DeleteTaskCapability>()
    private val searchTasks by inject<SearchTasksCapability>()

    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun createTask(title: String): TaskDto =
        createTask.execute(title).toDto()

    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun listTasks(): TaskListDto =
        TaskListDto(listTasks.execute().map { it.toDto() })

    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun completeTask(taskId: String): TaskDto =
        completeTask.execute(taskId).toDto()

    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun deleteTask(taskId: String) {
        deleteTask.execute(taskId)
    }

    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun searchTasks(query: String): TaskListDto =
        TaskListDto(searchTasks.execute(query).map { it.toDto() })
}
