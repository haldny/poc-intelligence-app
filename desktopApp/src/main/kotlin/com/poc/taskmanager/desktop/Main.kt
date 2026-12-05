package com.poc.taskmanager.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.poc.taskmanager.di.initKoin
import com.poc.taskmanager.ui.App

fun main() {
    initKoin()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Task Manager",
            state = rememberWindowState(width = 420.dp, height = 640.dp),
        ) {
            App()
        }
    }
}
