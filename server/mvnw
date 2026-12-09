#!/bin/sh
# Maven Wrapper bootstrapper: downloads and runs Maven when it is not installed.
set -e
MAVEN_VERSION=3.9.9
MAVEN_DIR="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/apache-maven-$MAVEN_VERSION"
MAVEN_HOME="$MAVEN_DIR/apache-maven-$MAVEN_VERSION"
if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  mkdir -p "$MAVEN_DIR"
  ARCHIVE="$MAVEN_DIR/maven.tar.gz"
  if [ ! -f "$ARCHIVE" ]; then
    curl -fsSL "https://archive.apache.org/dist/maven/maven-3/$MAVEN_VERSION/binaries/apache-maven-$MAVEN_VERSION-bin.tar.gz" -o "$ARCHIVE"
  fi
  tar -xzf "$ARCHIVE" -C "$MAVEN_DIR"
fi
exec "$MAVEN_HOME/bin/mvn" "$@"
