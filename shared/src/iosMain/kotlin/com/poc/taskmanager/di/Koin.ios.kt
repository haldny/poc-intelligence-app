package com.poc.taskmanager.di

import com.poc.taskmanager.data.RoomTaskRepository
import com.poc.taskmanager.data.db.buildDatabase
import com.poc.taskmanager.domain.TaskRepository
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { buildDatabase() }
    single { get<com.poc.taskmanager.data.db.AppDatabase>().taskDao() }
    single<TaskRepository> { RoomTaskRepository(get()) }
}
