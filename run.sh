#!/usr/bin/env bash
# Compile and run the console game from the terminal.
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home 2>/dev/null || true)}"
if [[ -z "${JAVA_HOME:-}" ]]; then
  echo "Java not found. Install a JDK from https://adoptium.net/"
  exit 1
fi

mkdir -p bin
"$JAVA_HOME/bin/javac" -d bin src/forsale/*.java
exec "$JAVA_HOME/bin/java" -cp bin forsale.ForSaleGame
