
# Stage 1: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration first to improve dependency caching
COPY pom.xml .

RUN mvn dependency:go-offline -B

# Copy application source code
COPY src ./src

# Build the executable Spring Boot JAR
RUN mvn clean package -DskipTests -B

# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

# Create a non-root user
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# Copy the executable JAR from the build stage
COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar

USER appuser

# HabitLoop Recommendation service port
EXPOSE 9086

ENTRYPOINT ["java", "-jar", "app.jar"]
