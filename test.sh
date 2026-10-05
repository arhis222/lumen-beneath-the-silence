#!/bin/sh
set -eu
cd "$(dirname "$0")"
./build.sh
mkdir -p target/test-classes
find src/test/java -name '*.java' > target/test-sources.txt
javac --release 17 -encoding UTF-8 -cp target/classes -d target/test-classes @target/test-sources.txt
java -Djava.awt.headless=true -cp target/classes:target/test-classes fr.gl2.lumen.ModelChecks
java -Djava.awt.headless=true -cp target/classes:target/test-classes fr.gl2.lumen.RenderPreviews
