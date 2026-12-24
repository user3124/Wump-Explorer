#!/bin/bash
set -e

mkdir -p ../output
mvn -f ../pom.xml clean package -DskipTests
cp ../target/wump-explorer-1.0.0.jar ../output/app.jar