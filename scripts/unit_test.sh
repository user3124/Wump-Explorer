#!/bin/bash
set -e

CP_SEP=":"
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    CP_SEP=";"
fi

mkdir -p ../output/test-classes

H2_JAR=$(ls ../lib/h2-*.jar | head -n 1)
LIBS="../lib/kotlinx-cli-jvm-0.3.6.jar${CP_SEP}../lib/junit-platform-console-standalone-1.12.2.jar${CP_SEP}../lib/kotlin-stdlib.jar${CP_SEP}$H2_JAR"

kotlinc ../src ../tests -cp "$LIBS" -include-runtime -d ../output/test-classes

java -jar ../lib/junit-platform-console-standalone-1.12.2.jar \
    execute \
    --class-path "../output/test-classes${CP_SEP}../lib/kotlinx-cli-jvm-0.3.6.jar${CP_SEP}../lib/kotlin-stdlib.jar${CP_SEP}$H2_JAR" \
    --scan-class-path \
    --details=summary