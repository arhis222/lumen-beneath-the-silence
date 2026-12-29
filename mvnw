#!/bin/sh
# Project-local Maven launcher. Does not modify the user's global installation.
set -eu
TASK_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
TASK_MAVEN_VERSION=3.9.9
TASK_TOOLS="$TASK_ROOT/.tools"
TASK_MAVEN="$TASK_TOOLS/apache-maven-$TASK_MAVEN_VERSION"
if [ ! -x "$TASK_MAVEN/bin/mvn" ]; then
  mkdir -p "$TASK_TOOLS"
  TASK_ARCHIVE="$TASK_TOOLS/apache-maven-$TASK_MAVEN_VERSION-bin.tar.gz"
  TASK_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$TASK_MAVEN_VERSION/apache-maven-$TASK_MAVEN_VERSION-bin.tar.gz"
  curl -fsSL "$TASK_URL" -o "$TASK_ARCHIVE"
  TASK_EXPECTED=a555254d6b53d267965a3404ecb14e53c3827c09c3b94b5678835887ab404556bfaf78dcfe03ba76fa2508649dca8531c74bca4d5846513522404d48e8c4ac8b
  TASK_ACTUAL=$(shasum -a 512 "$TASK_ARCHIVE" | awk '{print $1}')
  if [ "$TASK_EXPECTED" != "$TASK_ACTUAL" ]; then echo 'Maven checksum verification failed.' >&2; exit 1; fi
  tar -xzf "$TASK_ARCHIVE" -C "$TASK_TOOLS"
fi
exec "$TASK_MAVEN/bin/mvn" -Dmaven.repo.local="$TASK_TOOLS/repository" -f "$TASK_ROOT/pom.xml" "$@"
