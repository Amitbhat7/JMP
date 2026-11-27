@echo off
setlocal
title Build Student Management System

echo ===================================================================
echo   Building Student Management System
echo ===================================================================
echo.

set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot

where mvn >nul 2>nul
if %ERRORLEVEL% equ 0 (
    echo [INFO] Running 'mvn clean package'...
    mvn clean package
    echo [INFO] Standalone Fat JAR created in target\student-management-system.jar
    goto end
)

if exist "%JAVA_HOME%\bin\javac.exe" (
    echo [INFO] Building with JDK 21 compiler...
    if not exist "bin" mkdir bin
    if not exist "target" mkdir target
    "%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -cp "lib/*" -d bin src\main\java\*.java src\main\java\config\*.java src\main\java\model\*.java src\main\java\dao\*.java src\main\java\ui\*.java src\main\java\utils\*.java
    "%JAVA_HOME%\bin\jar.exe" cfe target\student-management-system.jar Main -C bin . -C src\main\resources .
    echo.
    echo [SUCCESS] Standalone JAR created at: target\student-management-system.jar
    goto end
)

echo [ERROR] Neither Maven nor Adoptium JDK was found to build the project.
echo Please refer to README.md.

:end
echo.
pause
