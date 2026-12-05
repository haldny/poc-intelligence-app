package com.poc.taskmanager.ios

import androidx.compose.ui.window.ComposeUIViewController
import com.poc.taskmanager.di.ensureKoin
import com.poc.taskmanager.ui.App
import platform.UIKit.UIViewController

fun mainViewController(): UIViewController {
    ensureKoin()
    return ComposeUIViewController { App() }
}
