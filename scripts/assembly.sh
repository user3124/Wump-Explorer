#!/bin/bash
set -e

mkdir -p ../output
kotlinc ../src -cp ../lib/kotlinx-cli-jvm-0.3.6.jar -include-runtime -d ../output/app.jar

printf "Class-Path: ../lib/kotlinx-cli-jvm-0.3.6.jar\n" > ../output/manifest.tmp
jar ufm ../output/app.jar ../output/manifest.tmp
rm -f ../output/manifest.tmp
