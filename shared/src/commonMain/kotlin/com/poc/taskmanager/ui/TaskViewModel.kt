package com.poc.taskmanager.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poc.taskmanager.capability.CreateTaskCapability
import com.poc.taskmanager.capability.DeleteTaskCapability
import com.poc.taskmanager.capability.ListTasksCapability
import com.poc.taskmanager.capability.SearchTasksCapability
import com.poc.taskmanager.capability.SetTaskCompletedCapability
import com.poc.taskmanager.domain.Task
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class TaskViewModel(
    private val listTasks: ListTasksCapability,
    private val searchTasks: SearchTasksCapability,
    private val createTask: CreateTaskCapability,
    private val setTaskCompleted: SetTaskCompletedCapability,
    private val deleteTask: DeleteTaskCapability,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)

    private val _effects = MutableSharedFlow<TaskEffect>(
        replay = 0,
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effects: SharedFlow<TaskEffect> = _effects.asSharedFlow()

    private val tasksFlow: Flow<List<Task>> = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            listTasks.observe()
        } else {
            flow { emit(searchTasks.execute(query)) }
        }
    }.catch { emit(emptyList()) }

    val uiState: StateFlow<TaskUiState> =
        combine(tasksFlow, _searchQuery, _isRefreshing) { tasks, query, refreshing ->
            TaskUiState(tasks = tasks, searchQuery = query, isRefreshing = refreshing)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskUiState()
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            delay(300)
            _isRefreshing.value = false
        }
    }

    fun createTask(title: String) {
        viewModelScope.launch {
            createTask.execute(title)
            _effects.emit(TaskEffect.TaskCreated)
        }
    }

    fun setCompleted(id: String, completed: Boolean) {
        viewModelScope.launch {
            setTaskCompleted.execute(id, completed)
            _effects.emit(TaskEffect.TaskCompleted(completed))
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            deleteTask.execute(id)
            _effects.emit(TaskEffect.TaskDeleted)
        }
    }
}
