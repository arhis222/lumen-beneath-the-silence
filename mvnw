#!/bin/sh
# Project-local Maven launcher. Does not modify the user's global installation.
set -eu
TASK_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
TASK_MAVEN_VERSION=3.10.0
TASK_TOOLS="$TASK_ROOT/.tools"
TASK_MAVEN="$TASK_TOOLS/apache-maven-$TASK_MAVEN_VERSION"
if [ ! -x "$TASK_MAVEN/bin/mvn" ]; then
  mkdir -p "$TASK_TOOLS"
  TASK_ARCHIVE="$TASK_TOOLS/apache-maven-$TASK_MAVEN_VERSION-bin.tar.gz"
  TASK_URL="https://dlcdn.apache.org/maven/maven-3/$TASK_MAVEN_VERSION/binaries/apache-maven-$TASK_MAVEN_VERSION-bin.tar.gz"
  curl -fsSL "$TASK_URL" -o "$TASK_ARCHIVE"
  curl -fsSL "https://downloads.apache.org/maven/maven-3/$TASK_MAVEN_VERSION/binaries/apache-maven-$TASK_MAVEN_VERSION-bin.tar.gz.sha512" -o "$TASK_ARCHIVE.sha512"
  TASK_EXPECTED=$(awk '{print $1}' "$TASK_ARCHIVE.sha512")
  TASK_ACTUAL=$(shasum -a 512 "$TASK_ARCHIVE" | awk '{print $1}')
  if [ "$TASK_EXPECTED" != "$TASK_ACTUAL" ]; then echo 'Maven checksum verification failed.' >&2; exit 1; fi
  tar -xzf "$TASK_ARCHIVE" -C "$TASK_TOOLS"
fi
exec "$TASK_MAVEN/bin/mvn" -Dmaven.repo.local="$TASK_TOOLS/repository" -f "$TASK_ROOT/pom.xml" "$@"
