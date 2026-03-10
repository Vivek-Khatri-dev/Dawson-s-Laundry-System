@echo off
title Dawson's Laundry System
color 0A

echo ================================================
echo         Dawson's Laundry System
echo ================================================
echo.

:: Check Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed.
    echo Please install Java from: https://www.java.com/download
    echo Then run this file again.
    echo.
    pause
    exit /b
)

:: Move to the folder where run.bat is located
cd /d "%~dp0"

:: Clean old compiled files
if exist "out" rmdir /s /q out
mkdir out

:: Compile all java files one by one (handles spaces in folder names)
echo Compiling...
set ERRORS=0
for /r src %%f in (*.java) do (
    javac -sourcepath src -d out "%%f" 2>>compile_errors.txt
    if errorlevel 1 set ERRORS=1
)

if %ERRORS%==1 (
    echo ERROR: Compilation failed. Details:
    type compile_errors.txt
    del compile_errors.txt >nul 2>&1
    pause
    exit /b
)

if exist compile_errors.txt del compile_errors.txt >nul 2>&1
echo Compilation successful.
echo.

:: Run
echo ================================================
echo           Starting Dawson's Laundry...
echo ================================================
echo.

java -cp out main.Main

echo.
pause
