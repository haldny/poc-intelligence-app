package com.poc.taskmanager.ui

import com.poc.taskmanager.domain.Task

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
)
