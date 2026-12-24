#!/bin/bash
set -e

H2_JAR=$(ls ../lib/h2-*.jar | head -n 1)
DB_PATH="../output/wump"

mkdir -p ../output

java -cp "$H2_JAR" org.h2.tools.RunScript \
    -url "jdbc:h2:file:$DB_PATH" \
    -user sa \
    -script ./init.sql