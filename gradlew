#!/bin/sh
# Script minimal untuk memancing gradle build
echo "Membangun APK..."
gradle wrapper --gradle-version 8.7
./gradlew assembleDebug
