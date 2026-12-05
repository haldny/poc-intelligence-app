package com.poc.taskmanager.di

import com.poc.taskmanager.data.RoomTaskRepository
import com.poc.taskmanager.data.db.AppDatabase
import com.poc.taskmanager.data.db.buildDatabase
import com.poc.taskmanager.domain.TaskRepository
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<AppDatabase> { buildDatabase(get()) }
    single { get<AppDatabase>().taskDao() }
    single<TaskRepository> { RoomTaskRepository(get()) }
}
