package com.phundal.pathfinder

import java.nio.file.Path
import java.util.concurrent.TimeUnit

object GitDiff {

    fun assertIsGitRepo(repo: Path) {
        val result = run(repo, "rev-parse", "--is-inside-work-tree")
        if (result.exitCode != 0 || result.stdout.trim() != "true") {
            throw InvalidRepoException("'$repo' is not a git repository.\n${result.stderr.trim()}")
        }
    }

    fun assertRefExists(repo: Path, ref: String) {
        val result = run(repo, "rev-parse", "--verify", "$ref^{commit}")
        if (result.exitCode != 0) {
            throw GitCommandException("Ref '$ref' does not exist in repository '$repo'.\n${result.stderr.trim()}")
        }
    }

    fun changedFiles(repo: Path, head: String, branch: String): List<String> {
        val result = run(repo, "diff", "--name-only", "$head...$branch")
        if (result.exitCode != 0) {
            throw GitCommandException("git diff failed for '$head...$branch' in '$repo'.\n${result.stderr.trim()}")
        }
        return result.stdout.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
    }

    private data class ProcessResult(val exitCode: Int, val stdout: String, val stderr: String)

    private fun run(repo: Path, vararg gitArgs: String): ProcessResult {
        val command = listOf("git", "-C", repo.toString()) + gitArgs
        val process = ProcessBuilder(command)
            .redirectErrorStream(false)
            .start()

        // Drain stdout/stderr concurrently so a large diff can't deadlock on a full pipe buffer.
        val stdout = StringBuilder()
        val stderr = StringBuilder()
        val stdoutReader = Thread { stdout.append(process.inputStream.bufferedReader().readText()) }
        val stderrReader = Thread { stderr.append(process.errorStream.bufferedReader().readText()) }
        stdoutReader.start()
        stderrReader.start()

        val finished = process.waitFor(60, TimeUnit.SECONDS)
        stdoutReader.join()
        stderrReader.join()
        if (!finished) {
            process.destroyForcibly()
            throw GitCommandException("git ${gitArgs.joinToString(" ")} timed out in '$repo'.")
        }
        return ProcessResult(process.exitValue(), stdout.toString(), stderr.toString())
    }
}
