package com.phundal.pathfinder

import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path

object OutputWriter {

    private val json = Json { prettyPrint = true }

    fun write(result: PathfinderResult, output: Path) {
        output.parent?.let { Files.createDirectories(it) }
        Files.writeString(output, json.encodeToString(PathfinderResult.serializer(), result))
    }
}
