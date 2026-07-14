#!/bin/sh
set -eu

PROJECT_NAME=""
DEFAULT_BRANCH="dev"
BUILD_COMMAND=""
TEST_COMMAND=""
COMPILE_COMMAND=""

while [ "$#" -gt 0 ]; do
  case "$1" in
    --project-name) PROJECT_NAME="$2"; shift 2 ;;
    --default-branch) DEFAULT_BRANCH="$2"; shift 2 ;;
    --build-command) BUILD_COMMAND="$2"; shift 2 ;;
    --test-command) TEST_COMMAND="$2"; shift 2 ;;
    --compile-command) COMPILE_COMMAND="$2"; shift 2 ;;
    *) echo "Unknown option: $1" >&2; exit 2 ;;
  esac
done

[ -n "$PROJECT_NAME" ] && [ -n "$BUILD_COMMAND" ] && [ -n "$TEST_COMMAND" ] && [ -n "$COMPILE_COMMAND" ] || {
  echo "Required: --project-name, --build-command, --test-command, --compile-command" >&2
  exit 2
}

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
grep -q '{{PROJECT_NAME}}' "$ROOT/harness.config.json" || {
  echo "Harness is already initialized." >&2
  exit 1
}

export PROJECT_NAME DEFAULT_BRANCH BUILD_COMMAND TEST_COMMAND COMPILE_COMMAND
find "$ROOT" -type f \( -name '*.md' -o -name '*.json' \) -exec perl -pi -e '
  s/\{\{PROJECT_NAME\}\}/$ENV{PROJECT_NAME}/g;
  s/\{\{DEFAULT_BRANCH\}\}/$ENV{DEFAULT_BRANCH}/g;
  s/\{\{BUILD_COMMAND\}\}/$ENV{BUILD_COMMAND}/g;
  s/\{\{TEST_COMMAND\}\}/$ENV{TEST_COMMAND}/g;
  s/\{\{COMPILE_COMMAND\}\}/$ENV{COMPILE_COMMAND}/g;
' {} +

echo "Harness initialized for $PROJECT_NAME."

