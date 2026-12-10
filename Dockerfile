# syntax=docker/dockerfile:1

# ---- build ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -B -ntp -DskipTests package

# ---- runtime ----
FROM eclipse-temurin:21-jre
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build --chown=1000:1000 /workspace/target/weekly-budget-*-exec.jar /app/app.jar
USER 1000:1000
EXPOSE 8080
ENV TZ=America/Sao_Paulo \
    SERVER_ADDRESS=0.0.0.0 \
    SERVER_PORT=8080 \
    WEEKLY_BUDGET_DATA_DIR=/data \
    HOME=/tmp
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
