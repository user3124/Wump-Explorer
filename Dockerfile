FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY output/app.jar /app/output/app.jar
COPY output/wump.mv.db /app/output/wump.mv.db
COPY lib/ /app/lib/

ENTRYPOINT ["java", "-cp", "/app/output/app.jar:/app/lib/*", "MainKt"]