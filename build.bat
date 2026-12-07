@echo off
REM Builds SchedulingSimulator.jar from the src folder (needs a JDK, version 8 or newer).
REM Double-click this file, or run it from a Command Prompt in this folder.

if exist build rmdir /s /q build
mkdir build

dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d build @sources.txt
if errorlevel 1 (
    echo.
    echo Compilation FAILED.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt

echo Main-Class: gui.MainApp> manifest.txt
jar cfm SchedulingSimulator.jar manifest.txt -C build .
del manifest.txt

echo.
echo Done. Run the program with:  java -jar SchedulingSimulator.jar
pause
