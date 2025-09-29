#!/bin/bash

echo "Lost & Found Tracker - Unix/Linux Shell Runner"
echo "=============================================="

# Check Java installation
echo "Checking Java installation..."
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    echo "Please install Java 17 or higher"
    exit 1
fi

java -version

# Check Maven installation
echo ""
echo "Checking Maven installation..."
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven 3.6 or higher"
    exit 1
fi

mvn -version

# Build the application
echo ""
echo "Building the application..."
mvn clean package -q

if [ $? -ne 0 ]; then
    echo "ERROR: Build failed"
    exit 1
fi

# Run the application
echo ""
echo "Starting Lost & Found Tracker..."
java -jar target/lostfound-tracker-1.0.jar

if [ $? -ne 0 ]; then
    echo "ERROR: Application failed to start"
    echo "Please check:"
    echo "1. MySQL server is running"
    echo "2. Database is properly configured"
    echo "3. All SQL scripts have been executed"
    exit 1
fi