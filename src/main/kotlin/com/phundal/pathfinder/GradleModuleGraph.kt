package com.phundal.pathfinder

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.gradle.tooling.GradleConnector
import org.gradle.tooling.model.GradleProject
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

data class ModuleInfo(val dir: Path, val dependencies: Set<String>)

typealias ModuleGraph = Map<String, ModuleInfo>

object GradleModuleGraph {

    private const val INIT_SCRIPT_RESOURCE = "/pathfinder-init.gradle"

    fun assertIsGradleProject(repo: Path) {
        val hasSettings = Files.exists(repo.resolve("settings.gradle")) ||
            Files.exists(repo.resolve("settings.gradle.kts"))
        if (!hasSettings) {
            throw NotAGradleProjectException("'$repo' does not look like a Gradle project (no settings.gradle[.kts] found).")
        }
    }

    fun extract(repo: Path): ModuleGraph {
        val initScriptTemplate = GradleModuleGraph::class.java.getResourceAsStream(INIT_SCRIPT_RESOURCE)
            ?.bufferedReader()?.readText()
            ?: throw GradleConnectionFailure("Could not load bundled resource $INIT_SCRIPT_RESOURCE")

        val outputFile = Files.createTempFile("pathfinder-graph", ".json")
        val initScriptFile = Files.createTempFile("pathfinder-init", ".gradle")
        try {
            val escapedOutputPath = outputFile.toAbsolutePath().toString()
                .replace("\\", "\\\\")
                .replace("'", "\\'")
            val initScript = initScriptTemplate.replace("__OUTPUT_FILE__", escapedOutputPath)
            Files.writeString(initScriptFile, initScript)

            val connector = GradleConnector.newConnector().forProjectDirectory(repo.toFile())
            val connection = connector.connect()
            try {
                connection.model(GradleProject::class.java)
                    .withArguments("--init-script", initScriptFile.toAbsolutePath().toString())
                    .get()
            } catch (e: Exception) {
                throw GradleConnectionFailure("Failed to inspect Gradle project at '$repo': ${e.message}", e)
            } finally {
                connection.close()
            }

            return parseGraph(outputFile)
        } finally {
            Files.deleteIfExists(outputFile)
            Files.deleteIfExists(initScriptFile)
        }
    }

    private fun parseGraph(outputFile: Path): ModuleGraph {
        val text = Files.readString(outputFile)
        val root = Json.parseToJsonElement(text).jsonObject
        return root.entries.associate { (modulePath, info) ->
            val obj = info.jsonObject
            val dir = File(obj.getValue("dir").jsonPrimitive.content).toPath()
            val deps = obj.getValue("deps").jsonArray.map { it.jsonPrimitive.content }.toSet()
            modulePath to ModuleInfo(dir, deps)
        }
    }
}
