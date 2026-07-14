#!/bin/sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
for file in \
  AGENTS.md \
  harness.config.json \
  docs/workflow/plan-guide.md \
  docs/workflow/generate-guide.md \
  docs/workflow/evaluate-guide.md \
  docs/templates/ongoing.md \
  docs/templates/design.md \
  docs/templates/log.md
do
  [ -f "$ROOT/$file" ] || { echo "Missing required file: $file" >&2; exit 1; }
done

if grep -R -E '\{\{[A-Z_]+\}\}' "$ROOT" --include='*.md' --include='*.json' >/dev/null 2>&1; then
  echo "Unresolved initialization placeholders remain. Run init-harness.sh first." >&2
  exit 1
fi

echo "Harness validation passed."

