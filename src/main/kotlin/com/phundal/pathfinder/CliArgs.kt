package com.phundal.pathfinder

import java.nio.file.Path
import java.nio.file.Paths

data class CliArgs(
    val repo: Path,
    val branch: String,
    val head: String,
    val output: Path
) {
    companion object {
        private const val USAGE =
            "Usage: pathfinder --repo=<path-to-repo> --branch=<branch-name> --head=<compare-against-branch> --output=<output-json-path>"

        fun parse(args: Array<String>): CliArgs {
            val values = mutableMapOf<String, String>()
            for (arg in args) {
                val withoutPrefix = arg.removePrefix("--")
                if (withoutPrefix == arg) {
                    throw UsageException("Unrecognized argument '$arg'.\n$USAGE")
                }
                val eq = withoutPrefix.indexOf('=')
                if (eq < 0) {
                    throw UsageException("Argument '$arg' must be in the form --key=value.\n$USAGE")
                }
                val key = withoutPrefix.substring(0, eq)
                val value = withoutPrefix.substring(eq + 1)
                values[key] = value
            }

            val required = listOf("repo", "branch", "head", "output")
            val missing = required.filter { it !in values || values[it].isNullOrBlank() }
            if (missing.isNotEmpty()) {
                throw UsageException("Missing required argument(s): ${missing.joinToString(", ") { "--$it" }}.\n$USAGE")
            }

            return CliArgs(
                repo = Paths.get(values.getValue("repo")).toAbsolutePath().normalize(),
                branch = values.getValue("branch"),
                head = values.getValue("head"),
                output = Paths.get(values.getValue("output")).toAbsolutePath().normalize()
            )
        }
    }
}
