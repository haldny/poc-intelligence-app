package com.poc.taskmanager.ui

import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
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
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.fail

class TaskAppSnapshotTest {

    @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
    @Test
    fun emptyStateSnapshot() {
        stopKoin()
        ensureKoin()
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            runComposeUiTest {
                setContent { App() }
                assertSnapshot("app-empty-state", onRoot().captureToImage().toAwtImage())
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
    @Test
    fun populatedListSnapshot() {
        stopKoin()
        ensureKoin()
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            runComposeUiTest {
                setContent { App() }
                onNodeWithTag("newTaskField").performTextInput("Comprar leite")
                onNodeWithTag("addButton").performClick()
                assertSnapshot("app-populated-list", onRoot().captureToImage().toAwtImage())
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun assertSnapshot(name: String, actual: BufferedImage) {
        val record = System.getenv("SNAPSHOT_RECORD") == "true"
        val goldenFile = snapshotFile(name)

        if (record) {
            writeSnapshot(goldenFile, actual)
            return
        }

        if (!goldenFile.exists()) {
            writeSnapshot(goldenFile, actual)
            fail(
                "Golden '$name' não existia — foi gravado em ${goldenFile.absolutePath}. " +
                    "Commit ele e rode de novo (ou use SNAPSHOT_RECORD=true para regravar)."
            )
        }

        val golden = ImageIO.read(goldenFile)
        val diff = pixelDiff(actual, golden)
        if (diff == 0) return
        fail(
            "Snapshot '$name' difere do golden em $diff pixels. " +
                "Se a mudança for intencional, regrave com SNAPSHOT_RECORD=true."
        )
    }

    private fun writeSnapshot(file: File, image: BufferedImage) {
        file.parentFile?.mkdirs()
        ImageIO.write(image, "png", file)
        println("Snapshot gravado: ${file.absolutePath}")
    }

    private fun snapshotFile(name: String): File =
        File("src/desktopTest/resources/snapshots/$name.png")

    private fun pixelDiff(a: BufferedImage, b: BufferedImage): Int {
        if (a.width != b.width || a.height != b.height) return Int.MAX_VALUE
        var diff = 0
        for (y in 0 until a.height) {
            for (x in 0 until a.width) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) diff++
            }
        }
        return diff
    }
}
