# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

## [0.1.0] - 2026-12-29

### Added

- Initial release of the Pathfinder CLI:
  `./pathfinder --repo=<path> --branch=<branch> --head=<compare-against-branch> --output=<output-json-path>`.
- Three-dot (merge-base) git diff between `--branch` and `--head`, shelling
  out to the system `git` binary.
- Mapping of changed files to their owning Gradle module by deepest-matching
  project directory.
- Extraction of the real, authoritative Gradle project-dependency graph via
  the Gradle Tooling API, using an injected init script that reads
  `org.gradle.api.artifacts.ProjectDependency.getPath()` for every
  configuration on every project.
- Reverse-graph BFS to compute the full set of transitively affected
  modules: every directly-changed module plus every module that depends on
  one, directly or transitively.
- JSON output containing `branch`, `head`, `timestamp`, `affectedModules`,
  and `affectedModuleCount`.
- Fail-fast error handling for a missing/invalid `--repo`, a repo that
  isn't a git repository, a repo that isn't a Gradle project, missing
  `--branch`/`--head` refs, and Gradle Tooling API connection failures.
- A self-bootstrapping `./pathfinder` wrapper script (builds via
  `./gradlew installDist` on first run).
- `fixtures/sample-project`, a small 3-module Gradle project
  (`:core`, `:feature-a` depending on `:core`, `:feature-b` independent)
  checked into the repo for manual testing, plus
  `fixtures/init-sample-repo.sh` to spin up a disposable git sandbox around
  it.
- Unit tests for the module-mapping and reverse-dependency BFS logic.
