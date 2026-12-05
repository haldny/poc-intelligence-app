package com.poc.taskmanager.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.poc.taskmanager.di.ensureKoin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.stopKoin
import kotlin.test.Test

class TaskAppUiTest {

    @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
    @Test
    fun createTaskShowsInList() {
        stopKoin()
        ensureKoin()
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            runComposeUiTest {
                setContent { App() }

                onNodeWithTag("newTaskField").performTextInput("Comprar leite")
                onNodeWithTag("addButton").performClick()

                onNodeWithText("Comprar leite").assertIsDisplayed()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
    @Test
    fun deleteTaskRemovesFromList() {
        stopKoin()
        ensureKoin()
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            runComposeUiTest {
                setContent { App() }

                onNodeWithTag("newTaskField").performTextInput("Comprar leite")
                onNodeWithTag("addButton").performClick()
                onNodeWithText("Comprar leite").assertIsDisplayed()

                onNodeWithText("Excluir").performClick()
                onNodeWithText("Comprar leite").assertDoesNotExist()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }
}
