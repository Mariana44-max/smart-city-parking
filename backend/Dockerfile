# --- Stage 1: build the jar with Maven ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

# Cache dependencies first (faster rebuilds)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Build the project (skip tests for faster image build)
COPY src ./src
RUN mvn -B -q -DskipTests package

# --- Stage 2: lean runtime ---
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Run as non-root user
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /workspace/target/parking-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
