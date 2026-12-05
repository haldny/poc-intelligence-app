package com.poc.taskmanager.ui

sealed interface TaskEffect {
    data object TaskCreated : TaskEffect
    data class TaskCompleted(val completed: Boolean) : TaskEffect
    data object TaskDeleted : TaskEffect
}
