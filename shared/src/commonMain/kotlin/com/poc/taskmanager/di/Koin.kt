package com.poc.taskmanager.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.module.Module as KoinModule
import org.koin.dsl.KoinAppDeclaration
import org.koin.ksp.generated.startKoin
import org.koin.mp.KoinPlatform

@Module
@ComponentScan("com.poc.taskmanager")
class AppModule

@KoinApplication(modules = [AppModule::class])
class KoinApp

expect fun platformModule(): KoinModule

fun initKoin(config: KoinAppDeclaration? = null) =
    KoinApp().startKoin {
        config?.invoke(this)
        modules(platformModule())
    }

fun ensureKoin() {
    if (KoinPlatform.getKoinOrNull() == null) {
        initKoin()
    }
}
