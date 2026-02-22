# syntax=docker/dockerfile:1
#
# Spring Boot (Maven) multi-stage build.
# Note: pom.xml targets Java 22.

FROM eclipse-temurin:22-jdk AS build

WORKDIR /workspace

# Install Maven (no mvnw in this repo).
RUN apt-get update \
  && apt-get install -y --no-install-recommends maven ca-certificates \
  && rm -rf /var/lib/apt/lists/*

# Cache dependencies first for faster rebuilds.
COPY pom.xml ./
COPY .mvn/ .mvn/
RUN mvn -B -DskipTests dependency:go-offline

# Build the app.
COPY src/ src/
RUN mvn -B -DskipTests package \
  && set -eux; JAR="$(ls -1 target/*.jar | head -n 1)"; cp "$JAR" /workspace/app.jar


FROM eclipse-temurin:22-jre

WORKDIR /app

# Used by the HEALTHCHECK.
RUN apt-get update \
  && apt-get install -y --no-install-recommends curl ca-certificates \
  && rm -rf /var/lib/apt/lists/*

# Run as non-root.
RUN useradd --system --create-home --uid 10001 appuser
USER 10001

COPY --from=build /workspace/app.jar /app/app.jar

EXPOSE 8080

# Spring can be configured via env vars like:
# - SPRING_DATASOURCE_URL
# - SPRING_DATASOURCE_USERNAME
# - SPRING_DATASOURCE_PASSWORD
ENV JAVA_OPTS=""

HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD curl -fsS http://localhost:8080/actuator/health >/dev/null || exit 1

ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -jar /app/app.jar"]
