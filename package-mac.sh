#!/bin/sh
set -eu
cd "$(dirname "$0")"
./build.sh
mkdir -p target/package-input target/icon-classes
cp target/lumen-1.0.0.jar target/package-input/
javac -d target/icon-classes tools/BuildIcon.java
java -Djava.awt.headless=true -cp target/icon-classes BuildIcon target/Lumen.iconset
iconutil -c icns target/Lumen.iconset -o target/Lumen.icns
if [ -d dist/Lumen.app ]; then
  echo 'dist/Lumen.app already exists. Rename the existing package and try again.' >&2
  exit 1
fi
jpackage --type app-image --name Lumen --input target/package-input --main-jar lumen-1.0.0.jar \
  --main-class fr.gl2.lumen.Main --dest dist --icon target/Lumen.icns \
  --app-version 1.0.0 --vendor 'Lumen fan demo' --mac-package-identifier fr.gl2.lumen \
  --java-options '-Dlumen.app=true' --add-modules java.desktop,java.logging,java.xml
echo 'Mac application ready: dist/Lumen.app'
