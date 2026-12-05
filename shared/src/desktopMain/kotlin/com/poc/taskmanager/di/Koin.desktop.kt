package com.poc.taskmanager.di

import com.poc.taskmanager.data.InMemoryTaskRepository
import com.poc.taskmanager.domain.TaskRepository
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<TaskRepository> { InMemoryTaskRepository() }
}
