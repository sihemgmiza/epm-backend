#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper script for UNIX
# ----------------------------------------------------------------------------

set -e

# Resolve the directory of this script
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_JAR="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_PROPERTIES="$SCRIPT_DIR/.mvn/wrapper/maven-wrapper.properties"

# Default Maven version
MAVEN_VERSION="3.9.6"
MAVEN_HOME="$HOME/.m2/wrapper/dists/apache-maven-$MAVEN_VERSION"

# Read distribution URL from properties
if [ -f "$WRAPPER_PROPERTIES" ]; then
    DIST_URL=$(grep "^distributionUrl=" "$WRAPPER_PROPERTIES" | cut -d'=' -f2-)
fi

if [ -z "$DIST_URL" ]; then
    DIST_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"
fi

# Check if Maven is already downloaded
if [ ! -d "$MAVEN_HOME" ]; then
    echo "Downloading Maven $MAVEN_VERSION..."
    mkdir -p "$MAVEN_HOME"
    TEMP_FILE=$(mktemp)
    curl -fsSL "$DIST_URL" -o "$TEMP_FILE"
    unzip -q "$TEMP_FILE" -d "$HOME/.m2/wrapper/dists/"
    rm "$TEMP_FILE"
    echo "Maven downloaded to $MAVEN_HOME"
fi

# Find the Maven binary
MAVEN_BIN="$MAVEN_HOME/bin/mvn"

if [ ! -f "$MAVEN_BIN" ]; then
    # Try to find it in subdirectory
    MAVEN_BIN=$(find "$HOME/.m2/wrapper/dists" -name "mvn" -path "*/bin/*" 2>/dev/null | head -1)
fi

if [ ! -f "$MAVEN_BIN" ]; then
    echo "Error: Maven binary not found" >&2
    exit 1
fi

# Execute Maven
exec "$MAVEN_BIN" "$@"
