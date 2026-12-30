package com.phundal.pathfinder

import java.nio.file.Paths
import kotlin.test.Test
import kotlin.test.assertEquals

class ImpactAnalysisTest {

    private fun moduleInfo(deps: Set<String>) = ModuleInfo(Paths.get("/repo"), deps)

    @Test
    fun `direct dependent is included`() {
        val graph: ModuleGraph = mapOf(
            ":core" to moduleInfo(emptySet()),
            ":feature-a" to moduleInfo(setOf(":core")),
            ":feature-b" to moduleInfo(emptySet())
        )

        val affected = ImpactAnalysis.computeAffectedModules(setOf(":core"), graph)

        assertEquals(setOf(":core", ":feature-a"), affected)
    }

    @Test
    fun `transitive dependents are included`() {
        val graph: ModuleGraph = mapOf(
            ":core" to moduleInfo(emptySet()),
            ":mid" to moduleInfo(setOf(":core")),
            ":top" to moduleInfo(setOf(":mid")),
            ":unrelated" to moduleInfo(emptySet())
        )

        val affected = ImpactAnalysis.computeAffectedModules(setOf(":core"), graph)

        assertEquals(setOf(":core", ":mid", ":top"), affected)
    }

    @Test
    fun `module with no dependents only affects itself`() {
        val graph: ModuleGraph = mapOf(
            ":core" to moduleInfo(emptySet()),
            ":feature-b" to moduleInfo(emptySet())
        )

        val affected = ImpactAnalysis.computeAffectedModules(setOf(":feature-b"), graph)

        assertEquals(setOf(":feature-b"), affected)
    }
}
