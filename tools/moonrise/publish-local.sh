#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -ne 1 ]; then
    echo "usage: publish-local.sh <path to the Moonrise fork checkout>"
    exit 1
fi

fork_dir="$(cd "$1" && pwd)"
init_script="$(cd "$(dirname "$0")" && pwd)/maven-local.init.gradle"

if [ -z "${JAVA_HOME:-}" ] && [ -x /usr/libexec/java_home ]; then
    JAVA_HOME="$(/usr/libexec/java_home -v 21)"
    export JAVA_HOME
fi

cd "$fork_dir"
./gradlew --no-daemon --init-script "$init_script" publishLinenMoonrisePublicationToMavenLocal
find "$HOME/.m2/repository/ca/spottedleaf/moonrise/moonrise-fabric" -name '*.jar' -newer "$init_script" -print
