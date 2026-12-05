package com.poc.taskmanager

import com.poc.taskmanager.capability.CompleteTaskCapabilityImpl
import com.poc.taskmanager.capability.CreateTaskCapabilityImpl
import com.poc.taskmanager.capability.DeleteTaskCapabilityImpl
import com.poc.taskmanager.capability.ListTasksCapabilityImpl
import com.poc.taskmanager.capability.SearchTasksCapabilityImpl
import com.poc.taskmanager.capability.SetTaskCompletedCapabilityImpl
import com.poc.taskmanager.data.InMemoryTaskRepository
import com.poc.taskmanager.domain.TaskRepository
import com.poc.taskmanager.domain.usecase.CompleteTaskUseCase
import com.poc.taskmanager.domain.usecase.CreateTaskUseCase
import com.poc.taskmanager.domain.usecase.DeleteTaskUseCase
import com.poc.taskmanager.domain.usecase.ListTasksUseCase
import com.poc.taskmanager.domain.usecase.SearchTasksUseCase
import com.poc.taskmanager.domain.usecase.SetTaskCompletedUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class TestGraph(repo: TaskRepository) {
    val createTask = CreateTaskCapabilityImpl(CreateTaskUseCase(repo))
    val listTasks = ListTasksCapabilityImpl(ListTasksUseCase(repo))
    val completeTask = CompleteTaskCapabilityImpl(CompleteTaskUseCase(repo))
    val setTaskCompleted = SetTaskCompletedCapabilityImpl(SetTaskCompletedUseCase(repo))
    val deleteTask = DeleteTaskCapabilityImpl(DeleteTaskUseCase(repo))
    val searchTasks = SearchTasksCapabilityImpl(SearchTasksUseCase(repo))
}

class AgentCapabilityTest {

    @Test
    fun createAndListThroughCapabilities() = runTest {
        val graph = TestGraph(InMemoryTaskRepository())

        val created = graph.createTask.execute("Comprar leite")
        assertEquals("Comprar leite", created.title)

        graph.createTask.execute("Estudar AppFunctions")

        val tasks = graph.listTasks.execute()
        assertEquals(2, tasks.size)
        assertEquals(listOf("Comprar leite", "Estudar AppFunctions"), tasks.map { it.title })
    }

    @Test
    fun completeTaskMarksItDone() = runTest {
        val graph = TestGraph(InMemoryTaskRepository())
        val task = graph.createTask.execute("Comprar leite")

        val completed = graph.completeTask.execute(task.id)
        assertTrue(completed.completed)
        assertEquals(task.id, completed.id)

        val tasks = graph.listTasks.execute()
        assertEquals(1, tasks.size)
        assertTrue(tasks.first().completed)
    }

    @Test
    fun setCompletedTogglesBackAndForth() = runTest {
        val graph = TestGraph(InMemoryTaskRepository())
        val task = graph.createTask.execute("Comprar leite")

        val done = graph.setTaskCompleted.execute(task.id, true)
        assertTrue(done.completed)

        val reopened = graph.setTaskCompleted.execute(task.id, false)
        assertEquals(false, reopened.completed)

        assertEquals(false, graph.listTasks.execute().first().completed)
    }

    @Test
    fun deleteTaskRemovesIt() = runTest {
        val graph = TestGraph(InMemoryTaskRepository())
        val task = graph.createTask.execute("Comprar leite")

        graph.deleteTask.execute(task.id)

        assertTrue(graph.listTasks.execute().isEmpty())
    }

    @Test
    fun searchTasksMatchesTitle() = runTest {
        val graph = TestGraph(InMemoryTaskRepository())
        graph.createTask.execute("Comprar leite")
        graph.createTask.execute("Estudar AppFunctions")

        val results = graph.searchTasks.execute("estudar")
        assertEquals(1, results.size)
        assertEquals("Estudar AppFunctions", results.first().title)
    }
}
