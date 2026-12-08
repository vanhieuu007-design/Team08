@echo off
REM Biên dịch và chạy Chess_Team8 (cần JDK 17+ trong PATH)
chcp 65001 >nul
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 ( echo Compile failed & pause & exit /b 1 )
xcopy /e /i /q /y resources out >nul
java -cp out main.Main
