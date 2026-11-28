@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -cp "lib\*" -d out @sources.txt
del sources.txt
if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)
start "" javaw -cp "out;lib\*" com.srs.Main
