@echo off
echo Lost & Found Tracker - Windows Batch Runner
echo ==========================================

echo Checking Java installation...
java -version
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

echo.
echo Checking Maven installation...
mvn -version
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven 3.6 or higher
    pause
    exit /b 1
)

echo.
echo Building the application...
mvn clean package -q
if %errorlevel% neq 0 (
    echo ERROR: Build failed
    pause
    exit /b 1
)

echo.
echo Starting Lost & Found Tracker...
java -jar target\lostfound-tracker-1.0.jar

if %errorlevel% neq 0 (
    echo ERROR: Application failed to start
    echo Please check:
    echo 1. MySQL server is running
    echo 2. Database is properly configured
    echo 3. All SQL scripts have been executed
    pause
    exit /b 1
)

pause