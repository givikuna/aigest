#!/usr/bin/env bash
set -euo pipefail

java_bin="$(command -v java)"

nu --no-config-file ./scripts/groovy-fmt.nu --javaexecutable "$java_bin" src

if ! git diff --exit-code -- src; then
    echo "::error::Groovy files were reformatted. Run 'groovy-fmt' inside devenv and commit the result."
    exit 1
fi
