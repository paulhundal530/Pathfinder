# Pathfinder

Pathfinder is a CLI that tells you which Gradle modules are affected by the
changes on a branch — including modules that didn't change directly, but
depend on something that did.

Given two git refs in a Gradle multi-module repository, it:

1. Diffs the two refs (merge-base / three-dot diff) to get the list of
   changed files.
2. Maps each changed file to the Gradle module (subproject) that owns it.
3. Uses the **Gradle Tooling API** as the source of truth to extract the
   real `project(":...")` dependency graph between modules — not a static
   parse of build files.
4. Walks that graph in reverse to find every module that transitively
   depends on a changed module (standard "test impact analysis": if `A`
   changed and `B` depends on `A`, `B` is affected too).
5. Writes the result to a JSON file.

## Usage

```
./pathfinder --repo=<path-to-repo> --branch=<branch-name> --head=<compare-against-branch> --output=<output-json-path>
```

| Flag | Meaning |
|---|---|
| `--repo` | Path to the target Gradle project. Must be a git repo with a `settings.gradle(.kts)`. |
| `--branch` | The branch with the changes you want to analyze (e.g. a feature branch). |
| `--head` | The branch to compare against (e.g. `main`). |
| `--output` | Where to write the resulting JSON file. |

Example:

```
./pathfinder --repo=/path/to/project --branch=feature/my-change --head=main --output=/tmp/affected.json
```

### Output format

```json
{
  "branch": "feature/my-change",
  "head": "main",
  "timestamp": "2026-12-29T20:48:00Z",
  "affectedModules": [":app", ":core:util", ":feature:foo"],
  "affectedModuleCount": 3
}
```

- `affectedModules` is every module that changed directly, plus every
  module that transitively depends on one of them. It's sorted for
  deterministic output.
- A changed file that isn't inside any subproject directory (e.g. a
  root-level `build.gradle.kts`) maps to the root project, `":"`.

## How it works

The diff between `--head` and `--branch` is computed by shelling out to the
system `git` binary (`git diff --name-only head...branch`).

The module dependency graph is extracted by connecting to the target repo
via the Gradle Tooling API and injecting a small init script
(`src/main/resources/pathfinder-init.gradle`) that reads
`org.gradle.api.artifacts.ProjectDependency.getPath()` for every
configuration on every project — the same API Gradle itself uses to resolve
project dependencies, so the result is authoritative regardless of how
build logic is organized. The target repo's own Gradle wrapper is used
automatically (Pathfinder doesn't need to match its Gradle version).

## Building

```
./gradlew installDist
```

The `./pathfinder` script at the repo root builds the project on first run
(via `installDist`) and then just execs the generated binary, so you can
run it directly without any manual build step.

## Testing against a sample project

`fixtures/sample-project` is a tiny, version-controlled 3-module Gradle
project checked into this repo for testing:

- `:core`
- `:feature-a` — depends on `:core`
- `:feature-b` — independent

It has no git history of its own (its files are just tracked like any other
file in this repo). To get a live sandbox to point Pathfinder at:

```
./fixtures/init-sample-repo.sh
```

This copies the skeleton into `fixtures/sample-project-sandbox/` (gitignored)
and sets up git history there: `main` with an initial commit, then
`feature-branch` with a change to `:core` only. Then:

```
./pathfinder --repo=fixtures/sample-project-sandbox --branch=feature-branch --head=main --output=/tmp/result.json
```

should report `:core` and `:feature-a` as affected, and never `:feature-b`.
To reset the sandbox, `rm -rf fixtures/sample-project-sandbox` and rerun the
init script.

## Requirements

- JDK 21+ (the project targets Java via Kotlin/JVM; developed against
  Temurin 21).
- `git` available on `PATH`.
- The target `--repo` must be a Gradle multi-module project with its own
  Gradle wrapper.
