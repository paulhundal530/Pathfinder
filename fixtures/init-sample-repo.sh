#!/usr/bin/env bash
# fixtures/sample-project is a tracked, git-free Gradle project skeleton
# (:core, :feature-a -> depends on :core, :feature-b -> independent).
#
# This script copies that skeleton into fixtures/sample-project-sandbox
# (gitignored) and sets up git history there: `main` with an initial
# commit, then `feature-branch` with a change to :core only. A correct
# run of pathfinder against the sandbox should report :core and
# :feature-a as affected, and never :feature-b.
#
# The sandbox is kept separate from the tracked skeleton because git
# treats a directory containing its own .git as an embedded repository
# (a submodule-like gitlink) rather than tracking its files individually
# -- initializing git in place would silently drop the skeleton from this
# repo's history.
set -euo pipefail

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SKELETON="$DIR/sample-project"
SANDBOX="$DIR/sample-project-sandbox"

if [[ -d "$SANDBOX" ]]; then
  echo "fixtures/sample-project-sandbox already exists. To start over, run:"
  echo "  rm -rf '$SANDBOX' && '$0'"
  exit 1
fi

cp -r "$SKELETON" "$SANDBOX"

cd "$SANDBOX"
git init -q -b main
git add -A
git commit -q -m "initial commit"
git checkout -q -b feature-branch
echo "class Core2" >> core/src/main/kotlin/Core.kt
git add -A
git commit -q -m "change core"

echo "Ready. Try:"
echo "  ./pathfinder --repo=$SANDBOX --branch=feature-branch --head=main --output=/tmp/pathfinder-sample.json"
