@echo off
setlocal
title Student Management System

echo ===================================================================
echo   Student Management System - Academic Administration Portal
echo ===================================================================
echo.

set MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 8.4\bin
set DATA_DIR=%~dp0database\mysql-data
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot

:: 1. Ensure MySQL Server is active on port 3306
netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul 2>nul
if %ERRORLEVEL% neq 0 (
    if exist "%MYSQL_BIN%\mysqld.exe" (
        echo [INFO] Starting MySQL Server 8.4 in background...

        if not exist "%DATA_DIR%\mysql" (
            echo [INFO] Initializing database data directory...
            "%MYSQL_BIN%\mysqld.exe" --initialize-insecure --datadir="%DATA_DIR%"
        )

        start "MySQL Daemon" /min "%MYSQL_BIN%\mysqld.exe" --datadir="%DATA_DIR%" --port=3306 --console
        echo [INFO] Waiting for database engine to start...
        timeout /t 3 /nobreak >nul

        echo [INFO] Creating student_management database and importing sample records...
        "%MYSQL_BIN%\mysql.exe" -u root -e "CREATE DATABASE IF NOT EXISTS student_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" >nul 2>nul
        "%MYSQL_BIN%\mysql.exe" -u root student_management < "%~dp0database\student_management.sql" >nul 2>nul
        echo [INFO] Database ready!
    )
)

:: 2. Try running with Maven if installed on PATH
where mvn >nul 2>nul
if %ERRORLEVEL% equ 0 (
    echo [INFO] Launching via Maven...
    mvn compile exec:java
    goto end
)

:: 3. Run with Eclipse Adoptium JDK 21 (bundled lib dependencies)
if exist "%JAVA_HOME%\bin\java.exe" (
    echo [INFO] Compiling and running with JDK 21...
    if not exist "bin" mkdir bin
    "%JAVA_HOME%\bin\javac.exe" -encoding UTF-8 -cp "lib/*" -d bin src\main\java\*.java src\main\java\config\*.java src\main\java\model\*.java src\main\java\dao\*.java src\main\java\ui\*.java src\main\java\utils\*.java
    "%JAVA_HOME%\bin\java.exe" -cp "bin;lib/*;src/main/resources;." Main
    goto end
)

:: 4. Fallback to standard Java on PATH
where java >nul 2>nul
if %ERRORLEVEL% equ 0 (
    echo [INFO] Launching with system Java...
    java -cp "bin;lib/*;src/main/resources;." Main
    goto end
)

echo [NOTICE] Java runtime was not found. Please install Java JDK 11+ or launch via your IDE.
echo Refer to README.md for instructions.

:end
echo.
pause
