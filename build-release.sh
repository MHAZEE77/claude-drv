#!/bin/bash

# Exit immediately if a command exits with a non-zero status
set -e

# Define some colors for better readability in logs
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to print messages in green color
function echo_green() {
    echo -e "${GREEN}$1${NC}"
}

# Function to print messages in red color
function echo_red() {
    echo -e "${RED}$1${NC}"
}


# Start the build process
echo_green "Starting the build process..."
chmod +x gradlew

# Clean the project
echo_green "Cleaning the project..."
./gradlew clean

# Iterate through flavors and build signed APKs
    ./gradlew assembleRelease

# Notify completion of the build process
echo_green "Build process completed successfully."