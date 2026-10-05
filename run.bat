@echo off
cd /d "%~dp0"
if not exist target\lumen-1.0.0.jar (
  if not exist target\classes mkdir target\classes
  dir /s /b src\main\java\*.java > target\sources.txt
  javac --release 17 -encoding UTF-8 -d target\classes @target\sources.txt
  if errorlevel 1 exit /b 1
  xcopy /e /i /y src\main\resources target\classes >nul
  jar --create --file target\lumen-1.0.0.jar --main-class fr.gl2.lumen.Main -C target\classes .
)
java -jar target\lumen-1.0.0.jar
