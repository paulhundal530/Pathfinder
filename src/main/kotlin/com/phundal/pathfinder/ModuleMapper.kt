package com.phundal.pathfinder

import java.nio.file.Path

object ModuleMapper {

    /**
     * Maps a changed file (path relative to the repo root) to the module whose project
     * directory is its deepest ancestor. The root project's directory is always an
     * ancestor of every file, so files outside any subproject naturally map to it.
     */
    fun mapFileToModule(repo: Path, relativeFilePath: String, graph: ModuleGraph): String {
        val absoluteFile = repo.resolve(relativeFilePath).normalize()
        return graph.entries
            .filter { (_, info) -> absoluteFile.startsWith(info.dir) }
            .maxByOrNull { (_, info) -> info.dir.nameCount }
            ?.key
            ?: throw GradleConnectionFailure(
                "Changed file '$relativeFilePath' does not fall under any known project directory in '$repo'."
            )
    }

    fun mapChangedFilesToModules(repo: Path, changedFiles: List<String>, graph: ModuleGraph): Set<String> =
        changedFiles.map { mapFileToModule(repo, it, graph) }.toSet()
}
