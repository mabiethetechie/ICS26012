@echo off
REM Compiles the program and runs the algorithm tests (expected vs actual output).

if exist build rmdir /s /q build
if exist test-build rmdir /s /q test-build
mkdir build
mkdir test-build

dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d build @sources.txt
del sources.txt
if errorlevel 1 goto failed

javac -encoding UTF-8 -cp build -d test-build test\AlgorithmTests.java
if errorlevel 1 goto failed

java -cp build;test-build AlgorithmTests
pause
exit /b 0

:failed
echo Compilation FAILED.
pause
exit /b 1
