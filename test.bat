@echo off
REM Biên dịch và chạy bộ test luật cờ (perft + tình huống đặc biệt)
chcp 65001 >nul
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java test\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 ( echo Compile failed & pause & exit /b 1 )
java -Dstdout.encoding=UTF-8 -cp out tests.ChessRulesTest
if errorlevel 1 ( pause & exit /b 1 )
java -Dstdout.encoding=UTF-8 -cp out tests.ModeIntegrationTest
if errorlevel 1 ( pause & exit /b 1 )
java -Dstdout.encoding=UTF-8 -cp out tests.PlayerStatsTest
pause
