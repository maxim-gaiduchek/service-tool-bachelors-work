#!/bin/sh
# ESLint and Prettier --check of the frontend files changed since a base commit (the whole frontend has old lint errors,
# so only changed files are checked). Run from frontend/ after npm ci:
#   sh ../ci/frontend-lint.sh <base-sha>
# No base (first deploy, lost tag) -> nothing to compare with, the check is skipped with a warning.

set -eu

BASE=${1:-}
if [ -z "$BASE" ] || ! git cat-file -e "$BASE^{commit}" 2>/dev/null; then
    echo "WARNING: no base commit, lint of changed files skipped" >&2
    exit 0
fi

# Paths relative to frontend/, deleted files excluded.
changed=$(git diff --name-only --diff-filter=ACMR --relative "$BASE" HEAD -- .)

status=0
eslint_files=$(echo "$changed" | grep -E '\.(ts|tsx|js|jsx|cjs|mjs)$' || true)
prettier_files=$(echo "$changed" | grep -E '\.(ts|tsx|js|jsx|cjs|mjs|json|scss|css|html|md|ya?ml)$' || true)

if [ -n "$eslint_files" ]; then
    echo "ESLint:"; echo "$eslint_files"
    # shellcheck disable=SC2086
    npx eslint $eslint_files || status=1
else
    echo "ESLint: no changed files"
fi

if [ -n "$prettier_files" ]; then
    echo "Prettier:"; echo "$prettier_files"
    # shellcheck disable=SC2086
    npx prettier --check $prettier_files || status=1
else
    echo "Prettier: no changed files"
fi

exit $status
