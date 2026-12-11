# syntax=docker/dockerfile:1

# Build the Spring Boot executable in a Java 8 environment.
FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# Run the application with a small Java 8 runtime image.
FROM eclipse-temurin:8-jre-jammy
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar

RUN useradd --create-home --system smartinvest
USER smartinvest

EXPOSE 8085
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget -q -O /dev/null "http://localhost:${PORT:-8085}/actuator/health" || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
