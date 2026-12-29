LUMEN - BENEATH THE SILENCE
Compilation and execution instructions

1. Prerequisites
- A graphical desktop and JDK 17 or later (java, javac and jar available).
- No database, account, password or external data file is required.
- Game resources are included in src/main/resources.
- Internet is needed only for an initial Maven/plugin download if that option is used.

2. Compile and run on macOS or Linux
Open a terminal in the project directory and run exactly:
  ./build.sh
  java -jar target/lumen-1.0.0.jar
The first command compiles Java and packages resources; the second starts the game.

3. Maven alternative
From the project directory:
  ./mvnw test
  ./mvnw package
  ./mvnw exec:java
mvnw needs curl, tar and shasum. It installs Apache Maven 3.9.9 locally in .tools and checks its SHA-512 checksum.
With an installed Maven, the equivalent commands are:
  mvn test
  mvn package
  mvn exec:java

4. Windows
From the project directory, run:
  run.bat
It builds the JAR if absent, then launches it. If source files have changed, remove
only the generated target directory before running it, or rebuild with Maven:
  mvn package
  java -jar target/lumen-1.0.0.jar
JDK 17+ must be on PATH. The POSIX mvnw script is for macOS/Linux; Windows may use
an installed Maven.

5. IntelliJ IDEA
Open this folder or pom.xml; select JDK 17+; allow Maven import to finish.
Choose the shared Lumen configuration and press Run. Its definition is in
.run/Lumen.run.xml. No extra IDE plugin is required to play.

6. macOS convenience launch
Double-click Play.command with JDK 17+ installed.
To package an app with its own Java runtime:
  ./package-mac.sh
Then open dist/Lumen.app. Packaging requires macOS iconutil and JDK jpackage.
If dist/Lumen.app exists, move the old app before rebuilding; it is not overwritten.

7. Controls
Arrows/WASD: move, select entries, or move the SOUL during defense.
E/Enter/Z/Space: interact/confirm/reveal dialogue/advance a finished page.
I: open/close the bag in exploration. X: cancel a battle submenu.
Esc: pause, close the bag, or cancel a battle submenu as appropriate.
Shift: slower SOUL movement. M: sound toggle. C on title: continue.
R while paused: restart. T while paused: title. Enter while paused: resume.
Take a passage by walking through its opening, or press E when nearby.

8. Progress and saves
Save manually by interacting with a star. Stars restore health.
Script/JAR save: saves/lumen.properties relative to the working directory.
Mac app save: ~/Library/Application Support/Lumen/lumen.properties
Custom path example (replace /full/path/save.properties with your desired location):
  java -Dlumen.save=/full/path/save.properties -jar target/lumen-1.0.0.jar
Continue resumes exploration from the checkpoint. Unfinished combat is not saved.
A malformed/unreadable save does not prevent a new journey.

9. Verification
From the project directory:
  ./test.sh
This compiles the game, runs the headless rule/animation/combat checks, and renders
19 scenarios, 13 rooms, four mirror directions and five scrolling views into target/previews.
  ./mvnw test
also runs the game-rule test entry point.

10. Documentation
rapport.pdf: one A4 report with analysis, design, user manual and project review.
docs/uml/: editable PlantUML sources and PNG/SVG renders (16 diagrams).
rapport.tex: editable LaTeX report with embedded vector UML; uses docs/screenshots/.
docs/report/content.json: structured text outline.
docs/report/report.md: reading copy of the same source.
tools/build-report.sh: PDF rebuild with an existing LaTeX installation (pdflatex).
CREDITS.md: artwork and tool attribution. README.md: repository overview.
There is no database; install_bd.sql is not applicable.

LaTeX and PlantUML are documentation tools, not gameplay dependencies.
See docs/uml/README.md for diagram/report regeneration.
