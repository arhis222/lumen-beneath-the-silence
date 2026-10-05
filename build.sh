#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p target/classes
find src/main/java -name '*.java' > target/sources.txt
javac --release 17 -encoding UTF-8 -d target/classes @target/sources.txt
cp -R src/main/resources/. target/classes/
jar --create --file target/lumen-1.0.0.jar --main-class fr.gl2.lumen.Main -C target/classes .
echo 'Lumen is ready: target/lumen-1.0.0.jar'
