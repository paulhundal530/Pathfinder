package com.phundal.pathfinder

import java.nio.file.Paths
import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleMapperTest {

    private val repo = Paths.get("/repo")

    private val graph: ModuleGraph = mapOf(
        ":" to ModuleInfo(repo, emptySet()),
        ":core" to ModuleInfo(repo.resolve("core"), emptySet()),
        ":feature-a" to ModuleInfo(repo.resolve("feature-a"), setOf(":core"))
    )

    @Test
    fun `file under a module maps to that module`() {
        val module = ModuleMapper.mapFileToModule(repo, "core/src/main/kotlin/Core.kt", graph)
        assertEquals(":core", module)
    }

    @Test
    fun `file at repo root maps to the root project`() {
        val module = ModuleMapper.mapFileToModule(repo, "build.gradle.kts", graph)
        assertEquals(":", module)
    }

    @Test
    fun `deepest matching module directory wins`() {
        val module = ModuleMapper.mapFileToModule(repo, "feature-a/src/main/kotlin/FeatureA.kt", graph)
        assertEquals(":feature-a", module)
    }

    @Test
    fun `multiple changed files map to a set of modules`() {
        val modules = ModuleMapper.mapChangedFilesToModules(
            repo,
            listOf("core/src/main/kotlin/Core.kt", "feature-a/src/main/kotlin/FeatureA.kt", "build.gradle.kts"),
            graph
        )
        assertEquals(setOf(":core", ":feature-a", ":"), modules)
    }
}
