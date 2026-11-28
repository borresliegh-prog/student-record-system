@echo off
setlocal
if not exist out mkdir out
if not exist out-test mkdir out-test
dir /s /b src\*.java > sources.txt
javac -cp "lib\*" -d out @sources.txt
del sources.txt
if errorlevel 1 exit /b 1

dir /s /b test\*.java > tests.txt
javac -cp "out;lib\*" -d out-test @tests.txt
del tests.txt
if errorlevel 1 exit /b 1

java -jar lib\junit-platform-console-standalone-1.11.4.jar execute --class-path "out;out-test;lib\sqlite-jdbc-3.47.1.0.jar;lib\slf4j-api-2.0.16.jar;lib\slf4j-nop-2.0.16.jar" --scan-class-path
