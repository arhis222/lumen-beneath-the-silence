#!/bin/sh
set -eu
cd "$(dirname "$0")"
if ! command -v java >/dev/null 2>&1; then
  echo 'Java 17 or later is required.'; read -r answer; exit 1
fi
if [ ! -f target/lumen-1.0.0.jar ]; then ./build.sh; fi
exec java -jar target/lumen-1.0.0.jar
