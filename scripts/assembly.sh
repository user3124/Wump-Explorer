#!/bin/bash
set -e

CP_SEP=":"
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    CP_SEP=";"
fi

mkdir -p ../output
H2_JAR=$(ls ../lib/h2-*.jar | head -n 1)

kotlinc ../src -cp "../lib/kotlinx-cli-jvm-0.3.6.jar${CP_SEP}$H2_JAR" -include-runtime -d ../output/app.jar

printf "Class-Path: ../lib/kotlinx-cli-jvm-0.3.6.jar ../lib/$(basename $H2_JAR)\n" > ../output/manifest.tmp
jar ufm ../output/app.jar ../output/manifest.tmp
rm -f ../output/manifest.tmp