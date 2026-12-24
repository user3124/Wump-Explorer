#!/bin/bash
CP_SEP=":"
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    CP_SEP=";"
fi

H2_JAR=$(ls ../lib/h2-*.jar | head -n 1)

java -cp "../output/app.jar${CP_SEP}../lib/kotlinx-cli-jvm-0.3.6.jar${CP_SEP}$H2_JAR" MainKt "$@"