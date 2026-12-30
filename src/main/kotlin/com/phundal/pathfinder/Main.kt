package com.phundal.pathfinder

import java.nio.file.Files
import java.time.Instant
import kotlin.system.exitProcess

fun main(rawArgs: Array<String>) {
    try {
        val args = CliArgs.parse(rawArgs)

        if (!Files.isDirectory(args.repo)) {
            throw InvalidRepoException("Repository path '${args.repo}' does not exist or is not a directory.")
        }
        GitDiff.assertIsGitRepo(args.repo)
        GradleModuleGraph.assertIsGradleProject(args.repo)
        GitDiff.assertRefExists(args.repo, args.branch)
        GitDiff.assertRefExists(args.repo, args.head)

        val changedFiles = GitDiff.changedFiles(args.repo, args.head, args.branch)
        val graph = GradleModuleGraph.extract(args.repo)
        val changedModules = ModuleMapper.mapChangedFilesToModules(args.repo, changedFiles, graph)
        val affectedModules = ImpactAnalysis.computeAffectedModules(changedModules, graph)

        val result = PathfinderResult(
            branch = args.branch,
            head = args.head,
            timestamp = Instant.now().toString(),
            affectedModules = affectedModules.sorted(),
            affectedModuleCount = affectedModules.size
        )
        OutputWriter.write(result, args.output)

        println("Wrote ${result.affectedModuleCount} affected module(s) to ${args.output}")
    } catch (e: PathfinderException) {
        System.err.println("pathfinder: ${e.message}")
        exitProcess(1)
    }
}
