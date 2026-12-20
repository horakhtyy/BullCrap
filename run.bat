@echo off
setlocal
cd /d "%~dp0"
set JAVAFX_LIB=%~dp0javafx-sdk-26.0.2\lib

javac --module-path "%JAVAFX_LIB%" --add-modules javafx.controls -encoding UTF-8 *.java
if errorlevel 1 exit /b 1

java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls Main gui
