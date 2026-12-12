#!/usr/bin/env bash
set -euo pipefail

java_bin="$(command -v java)"

nu --no-config-file ./scripts/groovy-fmt.nu --javaexecutable "$java_bin"

if [[ -n "$(git status --porcelain)" ]]; then
    echo "::group::Diff produced by formatter"
    git --no-pager diff
    echo "::endgroup::"
    echo "::error::Groovy files were reformatted. Run 'groovy-fmt' in devenv and commit the result."
    exit 1
fi
