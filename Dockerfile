FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY output/app.jar /app/output/app.jar
COPY output/wump.mv.db /app/output/wump.mv.db

ENTRYPOINT ["java", "-jar", "/app/output/app.jar"]