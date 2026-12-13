#!/bin/zsh
# Script pratique pour lancer l'application avec Java 21 sur macOS
set -e

if [ -d "/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home" ]; then
  export JAVA_HOME="/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home"
  export PATH="$JAVA_HOME/bin:$PATH"
fi

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

if [ -x "./mvnw" ]; then
  ./mvnw javafx:run
elif command -v mvn >/dev/null 2>&1; then
  mvn javafx:run
else
  echo "Maven (ou ./mvnw) est introuvable. Ouvre le projet dans VS Code ou installe Maven."
  exit 1
fi
