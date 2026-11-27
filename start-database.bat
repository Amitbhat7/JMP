@echo off
setlocal
title MySQL Server 8.4 - Student Management System

echo ===================================================================
echo   Starting Local MySQL Server 8.4 (Port 3306)
echo ===================================================================
echo.

set MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 8.4\bin
set DATA_DIR=%~dp0database\mysql-data

if not exist "%MYSQL_BIN%\mysqld.exe" (
    echo [ERROR] MySQL Server 8.4 was not found at:
    echo "%MYSQL_BIN%\mysqld.exe"
    echo.
    echo If MySQL is installed in another directory, please update this script.
    pause
    exit /b
)

:: 1. Check if data directory is initialized
if not exist "%DATA_DIR%\mysql" (
    echo [INFO] Initializing fresh MySQL data directory in:
    echo "%DATA_DIR%"
    "%MYSQL_BIN%\mysqld.exe" --initialize-insecure --datadir="%DATA_DIR%"
)

:: 2. Check if MySQL is already running on port 3306
netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul 2>nul
if %ERRORLEVEL% equ 0 (
    echo [INFO] MySQL is already running on port 3306!
    goto import_db
)

:: 3. Start mysqld daemon in a minimized background process
echo [INFO] Launching MySQL Server daemon on port 3306...
start "MySQL 8.4 Daemon" /min "%MYSQL_BIN%\mysqld.exe" --datadir="%DATA_DIR%" --port=3306 --console

:: 4. Wait for MySQL to start listening on port 3306
echo [INFO] Waiting for database engine to accept connections...
:wait_loop
timeout /t 2 /nobreak >nul
netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ... waiting for port 3306 ...
    goto wait_loop
)

:import_db
echo [INFO] MySQL Server is active on port 3306.
echo [INFO] Ensuring database 'student_management' exists...
"%MYSQL_BIN%\mysql.exe" -u root -e "CREATE DATABASE IF NOT EXISTS student_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

echo [INFO] Verifying and seeding student records from student_management.sql...
"%MYSQL_BIN%\mysql.exe" -u root student_management < "%~dp0database\student_management.sql"

echo.
echo ===================================================================
echo   SUCCESS! MySQL Database is Ready and Connected!
echo   Database: student_management
echo   Host: localhost  ^|  Port: 3306  ^|  User: root  ^|  Password: (blank)
echo ===================================================================
echo.
echo You can now run the Java application (run.bat or through your IDE).
echo (Keep this window open or minimized while using the application)
echo.
pause
