#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
exec node --max-old-space-size=12288 bench.mjs "$@"
