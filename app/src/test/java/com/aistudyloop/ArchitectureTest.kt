package com.aistudyloop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Keeps the layers of ARCHITECTURE.md apart: fails when a file imports from a layer it must not know. */
class ArchitectureTest {
    private val root = File("src/main/java/com/aistudyloop")

    private fun violations(folder: String, vararg forbidden: String, except: Set<String> = emptySet()): List<String> {
        val files = File(root, folder).walk().filter { it.extension == "kt" && it.name !in except }.toList()
        assertTrue("No sources in $folder", files.isNotEmpty())
        return files.flatMap { file ->
            file.readLines().filter { line -> forbidden.any { line.startsWith("import $it") } }.map { "${file.name}: $it" }
        }
    }

    private fun app(vararg layers: String) = layers.map { "com.aistudyloop.$it" }.toTypedArray()
    private val frameworks = arrayOf("android.", "androidx.", "retrofit2.", "okhttp3.", "com.google.")

    @Test fun domainKnowsNoOtherLayerOrFramework() =
        assertEquals(emptyList<String>(), violations("domain", *frameworks, *app("application", "data", "di", "reminder", "ui")))

    @Test fun applicationKnowsOnlyTheDomain() =
        assertEquals(emptyList<String>(), violations("application", *frameworks, *app("data", "di", "reminder", "ui")))

    @Test fun dataDoesNotKnowTheUi() =
        assertEquals(emptyList<String>(), violations("data", *app("di", "reminder", "ui")))

    @Test fun uiDoesNotKnowInfrastructure() =
        assertEquals(emptyList<String>(), violations("ui", *app("data", "di", "reminder")))

    @Test fun screensDoNotCallUseCases() =
        assertEquals(emptyList<String>(), violations("ui", *app("application"), except = setOf("StudyViewModel.kt")))

    @Test fun sharedComponentsDoNotKnowScreens() =
        assertEquals(emptyList<String>(), violations("ui/components", *app("ui.common", "ui.plan", "ui.progress", "ui.quiz", "ui.review", "ui.roadmap", "ui.today")))
}
