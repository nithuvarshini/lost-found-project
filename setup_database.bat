@echo off
echo Lost & Found Tracker - Database Setup
echo ====================================

echo This script will set up the MySQL database for Lost & Found Tracker
echo.
echo Prerequisites:
echo - MySQL 8.0 or higher installed
echo - MySQL service running
echo - Root password set to 'ROOT' (or update config.properties)
echo.

set /p continue="Continue with database setup? (y/n): "
if /i not "%continue%"=="y" (
    echo Setup cancelled.
    pause
    exit /b 0
)

echo.
echo Setting up database schema...
mysql -u root -pROOT < sql\schema.sql
if %errorlevel% neq 0 (
    echo ERROR: Failed to create schema
    echo Please check:
    echo 1. MySQL server is running
    echo 2. Root password is correct
    echo 3. MySQL is in your PATH
    pause
    exit /b 1
)

echo.
echo Creating stored procedures...
mysql -u root -pROOT < sql\procedures.sql
if %errorlevel% neq 0 (
    echo ERROR: Failed to create procedures
    pause
    exit /b 1
)

echo.
echo Creating triggers...
mysql -u root -pROOT < sql\triggers.sql
if %errorlevel% neq 0 (
    echo ERROR: Failed to create triggers
    pause
    exit /b 1
)

echo.
echo Creating views...
mysql -u root -pROOT < sql\views.sql
if %errorlevel% neq 0 (
    echo ERROR: Failed to create views
    pause
    exit /b 1
)

echo.
echo Loading sample data...
mysql -u root -pROOT < sql\sample_data.sql
if %errorlevel% neq 0 (
    echo ERROR: Failed to load sample data
    pause
    exit /b 1
)

echo.
echo ====================================
echo Database setup completed successfully!
echo ====================================
echo.
echo You can now run the application using:
echo   run.bat
echo.
echo Default login credentials:
echo   Admin: admin@lostfound.com / admin123
echo   User:  john@example.com / password123
echo.
pause